package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel

private class Source(val title: String, val covers: String, val url: String)

/** Pages that facts in the questions were really compared with. Add one only after doing that. */
private val checked =
    listOf(
        Source("WPI Need-to-Know Criteria, Class I", "The exam's topics and how many questions each gets", "https://doh.wa.gov/community-and-environment/drinking-water/regulation-and-compliance/waterworks-operator-certification/exam-resources"),
        Source("EPA drinking water regulations", "Limits for chlorine, byproducts, nitrate, lead and copper", "https://www.epa.gov/ground-water-and-drinking-water/national-primary-drinking-water-regulations"),
        Source("40 CFR 141.2", "What a public water system is", "https://www.law.cornell.edu/cfr/text/40/141.2"),
        Source("40 CFR 141.202", "Tier 1 public notice", "https://www.law.cornell.edu/cfr/text/40/141.202"),
        Source("40 CFR 141.858", "Repeat coliform samples", "https://www.law.cornell.edu/cfr/text/40/141.858"),
        Source("OSHA 1926.651", "Trench exits, spoil and inspections", "https://www.osha.gov/laws-regs/regulations/standardnumber/1926/1926.651"),
        Source("OSHA 1910.146", "Confined spaces", "https://www.osha.gov/laws-regs/regulations/standardnumber/1910/1910.146"),
        Source("WAC 296-155-657", "Trench protection in Washington", "https://app.leg.wa.gov/WAC/default.aspx?cite=296-155-657"),
        Source("WAC 246-290-230", "Pressure and main sizes in Washington", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-290-230"),
        Source("WAC 246-290-490", "Cross-connection control in Washington", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-290-490"),
        Source("APWA Uniform Color Code", "Utility marking colors", "https://www.apwa.org/wp-content/uploads/Uniform-Color-Code-1.pdf"),
        Source("Pennsylvania DEP hydrant color table", "Hydrant colors and flow classes", "https://www.dep.state.pa.us/dep/deputate/waterops/redesign/TablesNFormulas/Pages/firehydrantcolor.htm"),
    )

@Composable
fun AboutScreen(model: StudyModel) {
    val browser = LocalUriHandler.current
    Page("About", model::back) {
        Title("Where the questions come from")
        Text(
            "The questions were written for this app with the help of AI. They follow the topics of the public exam outline. " +
                "None are real exam questions, and none were copied from other practice tests or books.",
        )
        Text(
            "Most of them teach general knowledge of the trade, and haven't been reviewed by a certified operator. " +
                "If something looks wrong, flag it and trust your textbook, your instructor or the rule itself.",
        )

        Title("Checked against")
        Text("Limits, distances, colors and rules in the questions were compared with these pages in December 2026. Rules change, so look at the current text.")
        Panel {
            checked.forEachIndexed { i, source ->
                if (i > 0) HorizontalDivider()
                Line(source.title, source.covers) {
                    try {
                        browser.openUri(source.url)
                    } catch (_: IllegalArgumentException) {
                        // There is no browser on this phone.
                    }
                }
            }
        }

        Title("\u201cLook it up in\u201d")
        Text(
            "This line under an answer names a book, standard or rule that covers the topic. It's a place to read more, " +
                "and doesn't mean that the question was taken from there. The AWWA books and standards are sold by AWWA.",
        )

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
