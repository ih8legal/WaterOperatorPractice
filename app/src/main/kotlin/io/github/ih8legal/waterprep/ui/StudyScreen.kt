package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.Showing
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Grade
import io.github.ih8legal.waterprep.study.Place
import io.github.ih8legal.waterprep.study.Problem
import io.github.ih8legal.waterprep.study.Question

@Composable
fun StudyScreen(model: StudyModel) {
    when (val now = model.showing) {
        null ->
            Page("Finished", model::back, bottom = { BigButton("Back to start", model::back) }) {
                Text("You got all ${model.progress.first} right in the end.", style = MaterialTheme.typography.headlineSmall)
                Text("Each one comes back just before you're likely to forget it. The ones you missed come back tomorrow.")
            }
        is Showing.Ask -> Ask(model, now)
        is Showing.Work -> Work(model, now)
        is Showing.Card -> Turn(model, now)
    }
}

@Composable
private fun Progress(model: StudyModel, topic: String) {
    val (done, all) = model.progress
    LinearProgressIndicator({ if (all == 0) 0f else done / all.toFloat() }, Modifier.fillMaxWidth())
    Text(topic, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
}

private fun title(model: StudyModel) = "${model.progress.second - model.progress.first} left"

@Composable
private fun Ask(model: StudyModel, now: Showing.Ask) {
    val revealed = now.picked != null
    Page(
        title(model),
        model::back,
        top = now.item.id to now.knew,
        actions = {
            if (revealed) {
                TextButton({ model.toggleFlag(now.item.id) }) { Text(if (now.item.id in model.saved.flagged) "Flagged" else "Flag as wrong") }
            }
        },
        bottom = {
            when {
                revealed -> BigButton("Next", model::next)
                now.knew == null ->
                    Row(Modifier.widthIn(max = 640.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton({ model.recalled(false) }, Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Not sure") }
                        Button({ model.recalled(true) }, Modifier.weight(1f).heightIn(min = 52.dp)) { Text("I have an answer") }
                    }
                else -> DontKnow(model::dontKnow)
            }
        },
    ) {
        Progress(model, now.item.topic + (Place.of(now.item.onlyIn)?.let { " · ${it.name} only" } ?: ""))
        Text(now.item.stem, style = MaterialTheme.typography.headlineSmall)
        if (now.knew == null) {
            Text("Say your answer to yourself before you see the choices.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            now.choices.forEachIndexed { i, choice -> ChoiceCard(choice, now.picked == i, revealed) { model.pick(i) } }
        }
        if (revealed) LookUp(now.item)
    }
}

/** Kept away from the choices, so that it doesn't look like a fifth one. */
@Composable
private fun DontKnow(onClick: () -> Unit) {
    OutlinedButton(onClick, Modifier.widthIn(max = 640.dp).fillMaxWidth().heightIn(min = 52.dp)) { Text("I don't know") }
}

@Composable
private fun LookUp(question: Question) {
    val open = opener()
    val reference = question.reference
    val url = reference?.source?.url
    Text(
        if (reference == null) "General trade knowledge, not yet checked against a source" else "Look it up in: ${reference.text}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (url != null) TextButton({ open(if (reference.page == null) url else "$url#page=${reference.page}") }) { Text("Open source") }
}

@Composable
private fun Work(model: StudyModel, now: Showing.Work) {
    var typed by rememberSaveable(now.problem.text, now.item.id) { mutableStateOf("") }
    val solved = now.solved
    val ready = Problem.read(typed) != null
    Page(
        title(model),
        model::back,
        top = now.problem.text to solved,
        actions = { FormulasButton() },
        bottom = {
            if (solved) {
                BigButton("Next", model::next)
            } else {
                if (now.choices == null) BigButton("Check", { model.solve(typed) }, enabled = ready)
                DontKnow { model.solve(null) }
            }
        },
    ) {
        val problem = now.problem
        Progress(model, now.item.title)
        Text(problem.text, style = MaterialTheme.typography.headlineSmall)
        now.choices?.forEachIndexed { i, choice -> ChoiceCard(choice, now.picked == i, solved) { model.pickSolution(i) } }
        if (!solved && now.choices == null) {
            OutlinedTextField(
                typed,
                { typed = it },
                Modifier.fillMaxWidth(),
                label = { Text("Your answer") },
                suffix = { Text(problem.unit) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (ready) model.solve(typed) }),
            )
        }
        if (solved) {
            val value = now.value
            if (value != null) {
                if (now.right) {
                    Panel(color = rightContainer()) { Text("Right: ${Problem.show(problem.answer)} ${problem.unit}", color = onRightContainer(), style = MaterialTheme.typography.titleMedium) }
                } else {
                    Panel(color = MaterialTheme.colorScheme.errorContainer) {
                        Text("You had ${Problem.show(value)} ${problem.unit}", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.titleMedium)
                        problem.slip(value)?.let { Text(it, color = MaterialTheme.colorScheme.onErrorContainer) }
                    }
                }
            }
            Panel {
                Text(problem.formula, style = MaterialTheme.typography.titleMedium)
                if (!now.item.onSheet) Text("This isn't on the exam's formula sheet, so learn it.", style = MaterialTheme.typography.bodySmall)
                problem.steps.forEachIndexed { i, step -> Text("${i + 1}. $step") }
            }
        }
    }
}

@Composable
private fun Turn(model: StudyModel, now: Showing.Card) {
    Page(
        title(model),
        model::back,
        top = now,
        bottom = {
            if (!now.turned) {
                BigButton("Show answer", model::turnCard)
            } else {
                Row(Modifier.widthIn(max = 640.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ model.gradeCard(Grade.Missed) }, Modifier.weight(1f)) { Text("Missed") }
                    OutlinedButton({ model.gradeCard(Grade.Unsure) }, Modifier.weight(1f)) { Text("Unsure") }
                    Button({ model.gradeCard(Grade.Knew) }, Modifier.weight(1f)) { Text("Knew it") }
                }
            }
        },
    ) {
        Progress(model, now.item.topic)
        Text(now.item.front, style = MaterialTheme.typography.headlineSmall)
        if (now.turned) Panel { Text(now.item.back, style = MaterialTheme.typography.bodyLarge) }
    }
}
