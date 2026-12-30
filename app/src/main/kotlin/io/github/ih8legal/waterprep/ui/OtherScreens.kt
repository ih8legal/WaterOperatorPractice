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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.OwnCard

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
    var area by rememberSaveable { mutableStateOf(card?.area ?: Area.Components) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (card == null) "New card" else "Edit card") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(front, { front = it }, Modifier.fillMaxWidth(), label = { Text("Question") })
                OutlinedTextField(back, { back = it }, Modifier.fillMaxWidth(), label = { Text("Answer") })
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Area.entries.forEach { FilterChip(area == it, { area = it }, { Text(it.title) }) }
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
                Text("Look it up in: ${q.source}", style = MaterialTheme.typography.bodySmall)
                TextButton({ model.toggleFlag(q.id) }) { Text("Remove flag") }
            }
        }
    }
}

private val links =
    listOf(
        Triple("Exam outline and formula sheet", "Washington Department of Health, the official ones", "https://doh.wa.gov/community-and-environment/drinking-water/regulation-and-compliance/waterworks-operator-certification/exam-resources"),
        Triple("WaterNuggets", "Practice tests and lessons", "https://waternuggets.com/"),
        Triple("OpenExamPrep", "Free Distribution Class I questions", "https://open-exam-prep.com/practice/abc-water-distribution-class-1"),
        Triple("In-training questions", "Washington's answers about the in-training certification", "https://doh.wa.gov/community-and-environment/drinking-water/regulation-and-compliance/waterworks-operator-certification/operator-training/frequently-asked-questions"),
    )

@Composable
fun LinksScreen(model: StudyModel) {
    val browser = LocalUriHandler.current
    Page("Links", model::back) {
        Panel {
            links.forEachIndexed { i, (title, detail, url) ->
                if (i > 0) HorizontalDivider()
                Line(title, detail) {
                    try {
                        browser.openUri(url)
                    } catch (_: IllegalArgumentException) {
                        // There is no browser on this phone.
                    }
                }
            }
        }
        Text(
            "The questions in this app were written for it from the public exam outline. They are not real exam questions, and the app isn't connected to WPI, the Department of Health or these sites.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
