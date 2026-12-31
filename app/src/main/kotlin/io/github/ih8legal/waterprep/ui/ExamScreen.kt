package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.Choice

private const val USUAL_PASS = 70

@Composable
fun ExamScreen(model: StudyModel) {
    val exam = model.saved.exam ?: return
    var ending by rememberSaveable { mutableStateOf(false) }
    val question = exam.questions[exam.at]
    val open = exam.questions.size - exam.answered
    val last = exam.at == exam.questions.lastIndex
    Page(
        "${exam.at + 1} of ${exam.questions.size}",
        model::back,
        top = exam.at,
        actions = {
            FormulasButton()
            TextButton({ ending = true }) { Text("End") }
        },
        bottom = {
            Row(Modifier.widthIn(max = 640.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton({ model.goInExam(exam.at - 1) }, Modifier.weight(1f).heightIn(min = 52.dp), enabled = exam.at > 0) { Text("Previous") }
                Button({ if (last) ending = true else model.goInExam(exam.at + 1) }, Modifier.weight(1f).heightIn(min = 52.dp)) {
                    Text(if (last) "Finish" else if (question.picked == null) "Skip" else "Next")
                }
            }
        },
    ) {
        LinearProgressIndicator({ exam.answered / exam.questions.size.toFloat() }, Modifier.fillMaxWidth())
        Text(question.text, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 4.dp))
        question.choices.forEachIndexed { i, c -> ChoiceCard(Choice(c.text, c.why, c.right), question.picked == i, revealed = false) { model.answerExam(i) } }
    }
    if (ending) {
        AlertDialog(
            onDismissRequest = { ending = false },
            title = { Text("End the exam?") },
            text = { Text(if (open == 0) "You answered everything." else "$open not answered. They count as wrong. To take a break instead, just go back: the exam is kept.") },
            confirmButton = {
                TextButton({
                    ending = false
                    model.finishExam()
                }, enabled = exam.answered > 0) { Text("See my score") }
            },
            dismissButton = {
                Row {
                    TextButton({
                        ending = false
                        model.dropExam()
                    }) { Text("Throw it away") }
                    TextButton({ ending = false }) { Text("Go on") }
                }
            },
        )
    }
}

@Composable
fun ExamResultScreen(model: StudyModel) {
    val exam = model.finished ?: return
    val percent = exam.score * 100 / exam.questions.size
    Page("Your score", model::back, bottom = { BigButton("Back to start", model::back) }) {
        Panel(color = if (percent >= USUAL_PASS) rightContainer() else MaterialTheme.colorScheme.errorContainer) {
            val color = if (percent >= USUAL_PASS) onRightContainer() else MaterialTheme.colorScheme.onErrorContainer
            Text("$percent%", style = MaterialTheme.typography.displayMedium, color = color)
            Text("$USUAL_PASS% is the usual passing score.", color = color)
        }
        Panel {
            Area.entries.sortedBy { area -> share(exam.questions.filter { it.area == area }.map { it.right }) }.forEach { area ->
                val all = exam.questions.filter { it.area == area }
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(area.title)
                    Text("${all.count { it.right }} of ${all.size}")
                }
            }
            Text("Your weakest area is first.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val missed = exam.questions.filter { !it.right }
        if (missed.isNotEmpty()) {
            Text("What you missed", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("The ones you answered wrong are in your reviews from tomorrow.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        missed.forEach { q ->
            Panel {
                val right = q.choices.first { it.right }
                Text(q.text, style = MaterialTheme.typography.titleSmall)
                Text(q.picked?.let { "You picked: ${q.choices[it].text}. ${q.choices[it].why}" } ?: "Not answered", color = MaterialTheme.colorScheme.error)
                Text("Answer: ${right.text}. ${right.why}")
            }
        }
    }
}

private fun share(right: List<Boolean>) = right.count { it } / right.size.toDouble()
