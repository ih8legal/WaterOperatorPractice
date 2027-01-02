package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.Screen
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Uses
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

private const val DAY_MS = 86_400_000L

@Composable
fun HomeScreen(model: StudyModel) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val saved = model.saved
    Page("Water operator practice", onBack = null) {
        TestDate(model) { picking = true }
        TestPlace(model)
        TestCert(model)
        Today(model)
        ReminderPanel(model)
        ChoicesPanel(model)

        Text("What you'd remember today", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Panel {
            model.cert.areas.forEach { area ->
                val part = model.remembered(area)
                Column(
                    Modifier.fillMaxWidth().clickable(onClickLabel = "Practice ${area.title}") { model.startArea(area) }.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(area.title)
                        Text("${(part * 100).roundToInt()}%")
                    }
                    LinearProgressIndicator({ part }, Modifier.fillMaxWidth())
                }
            }
            Text("Tap an area to practice it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text("More practice", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Panel {
            val exam = saved.exam
            val last = saved.results.lastOrNull { it.cert == model.cert }
            val size = model.cert.outline(model.place).size
            Line(
                if (exam != null && exam.cert != model.cert) "Mock exam, ${exam.cert.name(model.place)}" else "Mock exam",
                when {
                    exam != null -> "${exam.answered} of ${exam.questions.size} answered. Tap to go on."
                    last != null -> "$size questions. Last score: ${last.score * 100 / last.total}%"
                    !model.cert.splitIsPublished -> "$size questions. The real split isn't published"
                    model.place?.uses == Uses.Own -> "$size questions, split like the national exam"
                    else -> "$size questions, split like the real one"
                },
                model::openExam,
            )
            HorizontalDivider()
            if (model.cert.hasMath) {
                Line("Math", "10 problems with the formula sheet at hand", model::startMath)
                HorizontalDivider()
            }
            Line("My cards", if (saved.cards.isEmpty()) "Add questions that you missed elsewhere" else "${saved.cards.size} in your reviews") { model.open(Screen.Cards) }
            HorizontalDivider()
            Line("Flagged questions", if (saved.flagged.isEmpty()) "Ones that you think are wrong" else "${saved.flagged.size} to check") { model.open(Screen.Flagged) }
            HorizontalDivider()
            Line("Links", "Official outline, formula sheet and practice sites") { model.open(Screen.Links) }
            HorizontalDivider()
            Line("About", "Where the questions come from") { model.open(Screen.About) }
        }
    }
    if (picking) PickDate(model) { picking = false }
}

@Composable
private fun TestDate(model: StudyModel, onPick: () -> Unit) {
    val day = model.saved.testDay
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            val left = day?.minus(model.today)
            Text(
                when {
                    left == null -> "No test date yet"
                    left < 0 -> "Your test date has passed"
                    left == 0L -> "Your test is today"
                    left == 1L -> "Your test is tomorrow"
                    else -> "$left days to your test"
                },
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                if (day == null) "Set one, and reviews are timed for it." else LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onPick) { Text(if (day == null) "Set date" else "Change") }
    }
}

@Composable
private fun TestPlace(model: StudyModel) {
    val place = model.place
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(place?.name ?: "No place chosen", style = MaterialTheme.typography.titleMedium)
            Text(place?.summary ?: "Using the national exam's outline", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton({ model.open(Screen.Places) }) { Text(if (place == null) "Set place" else "Details") }
    }
}

@Composable
private fun TestCert(model: StudyModel) {
    val cert = model.cert
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(cert.fullName(model.place), style = MaterialTheme.typography.titleMedium)
            Text(cert.about, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton({ model.open(Screen.Certs) }) { Text("Change exam") }
    }
}

@Composable
private fun Today(model: StudyModel) {
    val plan = model.plan
    val colors = MaterialTheme.colorScheme
    Panel(color = colors.primaryContainer) {
        if (plan.size > 0) {
            Text("${plan.size} for today", style = MaterialTheme.typography.headlineMedium, color = colors.onPrimaryContainer)
            Text("${plan.due.size} to review, ${plan.fresh.size} new", color = colors.onPrimaryContainer)
            Button(model::startDaily, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Start") }
        } else {
            Text("Done for today", style = MaterialTheme.typography.headlineMedium, color = colors.onPrimaryContainer)
            Text("Coming back tomorrow works better than going on now.", color = colors.onPrimaryContainer)
            Button(model::startExtra, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Practice 15 weak ones anyway") }
        }
    }
}

@Composable
private fun ChoicesPanel(model: StudyModel) {
    val on = model.saved.choicesOnly
    Panel(Modifier.toggleable(on, role = Role.Switch, onValueChange = model::setChoicesOnly)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Multiple choice only", style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (on) "Choices show right away, for math too" else "You answer from memory before seeing choices",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(on, onCheckedChange = null)
        }
    }
}

@Composable
fun Line(title: String, detail: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickDate(model: StudyModel, onClose: () -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = (model.saved.testDay ?: (model.today + 30)) * DAY_MS)
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { model.setTestDay(Math.floorDiv(it, DAY_MS)) }
                onClose()
            }) { Text("Set") }
        },
        dismissButton = {
            TextButton(onClick = {
                if (model.saved.testDay != null) model.setTestDay(null)
                onClose()
            }) { Text(if (model.saved.testDay != null) "Remove date" else "Cancel") }
        },
    ) { DatePicker(state) }
}
