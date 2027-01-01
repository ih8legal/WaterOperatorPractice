package io.github.ih8legal.waterprep.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.FORMULA_SHEET
import io.github.ih8legal.waterprep.study.OwnCard
import io.github.ih8legal.waterprep.study.Place

private const val NEW = "new"

@Composable
fun CardsScreen(model: StudyModel) {
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    Page("My cards", model::back, bottom = { BigButton("Add a card", { editing = NEW }) }) {
        val cards = model.saved.cards
        if (cards.isEmpty()) {
            Text("When you miss something on another site or in a class, write it here in your own words. It joins your daily reviews.")
        }
        cards.forEach { card ->
            Panel {
                Text(card.front, style = MaterialTheme.typography.titleSmall)
                Text(card.back)
                Row {
                    TextButton({ editing = card.id }) { Text("Edit") }
                    TextButton({ model.deleteCard(card.id) }) { Text("Delete") }
                }
            }
        }
    }
    editing?.let { id -> EditCard(model, model.saved.cards.find { it.id == id }) { editing = null } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditCard(model: StudyModel, card: OwnCard?, onClose: () -> Unit) {
    var front by rememberSaveable { mutableStateOf(card?.front ?: "") }
    var back by rememberSaveable { mutableStateOf(card?.back ?: "") }
    var area by rememberSaveable { mutableStateOf(card?.area ?: model.cert.areas.first()) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (card == null) "New card" else "Edit card") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(front, { front = it }, Modifier.fillMaxWidth(), label = { Text("Question") })
                OutlinedTextField(back, { back = it }, Modifier.fillMaxWidth(), label = { Text("Answer") })
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (model.cert.areas + listOfNotNull(card?.area)).distinct().forEach { FilterChip(area == it, { area = it }, { Text(it.title) }) }
                }
            }
        },
        confirmButton = {
            TextButton({
                model.saveCard(card?.id, front, back, area)
                onClose()
            }, enabled = front.isNotBlank() && back.isNotBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onClose) { Text("Cancel") } },
    )
}

@Composable
fun FlaggedScreen(model: StudyModel) {
    val context = LocalContext.current
    val flagged = model.questions.filter { it.id in model.saved.flagged }
    Page(
        "Flagged questions",
        model::back,
        bottom = {
            BigButton("Share the list", {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, model.flaggedText())
                context.startActivity(Intent.createChooser(send, null))
            }, enabled = flagged.isNotEmpty())
        },
    ) {
        if (flagged.isEmpty()) Text("If an answer looks wrong, tap \"Flag as wrong\" after answering. You can then share the list to get it checked.")
        flagged.forEach { q ->
            Panel {
                Text(q.stem, style = MaterialTheme.typography.titleSmall)
                Text("${q.answer.text}. ${q.answer.why}")
                Text(q.reference?.let { "Look it up in: ${it.text}" } ?: "Not yet checked against a source", style = MaterialTheme.typography.bodySmall)
                TextButton({ model.toggleFlag(q.id) }) { Text("Remove flag") }
            }
        }
    }
}

@Composable
fun LinksScreen(model: StudyModel) {
    val open = opener()
    val place = model.place
    val links =
        listOf(
            Triple(if (place == null) "State programs" else "${place.name}'s program", "Who gives the exam, and how to apply", place?.url ?: Place.EVERY_STATE),
            Triple("Official formula sheet", "The one that comes with the exam", FORMULA_SHEET),
            Triple("Exam outlines", "The Need-to-Know criteria, from WPI", "https://gowpi.org/services/2025-need-to-know-criteria"),
            Triple("WaterNuggets", "Practice tests and lessons", "https://waternuggets.com/"),
            Triple("OpenExamPrep", "Free practice questions", "https://open-exam-prep.com/practice/abc-water-distribution-class-1"),
        )
    Page("Links", model::back) {
        Panel {
            links.forEachIndexed { i, (title, detail, url) ->
                if (i > 0) HorizontalDivider()
                Line(title, detail) { open(url) }
            }
        }
        Text("The free manuals that the questions were checked against are listed under About.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
