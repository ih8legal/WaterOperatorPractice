package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Source
import io.github.ih8legal.waterprep.study.Sources

@Composable
fun AboutScreen(model: StudyModel) {
    Page("About", model::back) {
        Title("Where the questions come from")
        Text(
            "The questions were written for this app with the help of AI. They follow the topics of the public exam outlines. " +
                "None are real exam questions, and none were copied from other practice tests or books.",
        )
        val sourced = model.questions.count { it.reference != null }
        Text(
            "$sourced of the ${model.questions.size} questions name a source under the answer, most of them with a page. " +
                "The rest say that they are general trade knowledge. No certified operator has reviewed them yet. " +
                "If something looks wrong, flag it and trust your textbook, your instructor or the rule itself.",
        )

        Title("How the mock exams are split")
        Text(
            "The distribution, treatment and very small system exams follow the outlines that Water Professionals International publishes. " +
                "For the cross-connection specialist and the backflow tester, no split was found. Theirs is a guess, and it's shorter than the real exam.",
        )

        Title("Free manuals")
        Text("Public agencies publish these. Answers were compared with them by January 2027, and they are good books to study from.")
        SourceList(Sources.manuals.values)

        Title("Rules and official pages")
        Text("These were compared too. Rules change, so look at the current text.")
        SourceList(Sources.rules.values)

        Title("Also named")
        Text("These cover a topic, but their full text wasn't read for this app: " + Sources.named.values.joinToString("; ") { it.title } + ".")

        Title("Not official")
        Text(
            "This app isn't made, approved or endorsed by Water Professionals International, AWWA, the Washington State Department of Health " +
                "or any other agency. Their names belong to them and are used only to say what the app is about. " +
                "It can't promise that you'll pass, and it isn't safety training.",
        )

        Title("How it plans your reviews")
        Text("With the open FSRS-5 formulas for spaced repetition, from the Open Spaced Repetition project.")

        Title("Your data")
        Text("The app has no account, ads or tracking, and doesn't connect to the internet. Your progress stays on your phone and in your own Android backup.")
    }
}

@Composable
private fun Title(text: String) = Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))

@Composable
private fun SourceList(sources: Collection<Source>) {
    val open = opener()
    Panel {
        sources.forEachIndexed { i, source ->
            if (i > 0) HorizontalDivider()
            Line(source.title, source.covers) { source.url?.let(open) }
        }
    }
}
