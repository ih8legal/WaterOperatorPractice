package io.github.ih8legal.waterprep.study

import kotlinx.serialization.Serializable

/** The four parts of WPI's Water Distribution Class I outline, with how many of the 100 questions each one gets. */
enum class Area(val title: String, val file: String, val onExam: Int, val mathOnExam: Int) {
    Components("System components", "components", 35, 6),
    Equipment("Equipment and repair", "equipment", 30, 3),
    Quality("Water quality", "quality", 15, 0),
    Safety("Safety and admin", "safety", 20, 0),
}

/** [why] says why this choice is right, or why it is wrong. */
data class Choice(val text: String, val why: String, val right: Boolean = false)

/** Something to study. Its [id] is what progress is saved under. */
sealed interface Item {
    val id: String
    val area: Area
    val topic: String
}

data class Question(
    override val id: String,
    override val area: Area,
    override val topic: String,
    val stem: String,
    val choices: List<Choice>,
    val source: String,
) : Item {
    val answer: Choice get() = choices.first { it.right }
}

/** A card that the user wrote. */
@Serializable
data class OwnCard(override val id: String, val front: String, val back: String, override val area: Area) : Item {
    override val topic get() = "My cards"
}

/** Reads the question files in assets/questions. Their format is described in the README. */
object QuestionFile {
    fun parse(area: Area, text: String): List<Question> =
        text.split(Regex("\\n\\s*\\n")).filter { it.isNotBlank() }.map { block(area, it.trim()) }

    private fun block(area: Area, block: String): Question {
        val lines = block.lines().map { it.trim() }
        require(lines.size == 6 && lines[0].startsWith("? ")) { "Not a question:\n$block" }
        val (topic, source) = lines[0].drop(2).split(" | ").also { require(it.size == 2) { block } }
        val choices =
            lines.drop(2).map { line ->
                val parts = line.drop(2).split(" ~ ")
                require(parts.size == 2 && line[0] in "=-") { "Not a choice: $line" }
                Choice(parts[0], parts[1], right = line[0] == '=')
            }
        require(choices.count { it.right } == 1) { "Needs one right answer:\n$block" }
        return Question(idOf(lines[1]), area, topic, lines[1], choices, requireNotNull(sources[source]) { "Unknown source $source" })
    }

    /** From the wording, so questions can be moved or added without losing anyone's progress. */
    private fun idOf(stem: String) = "q" + Integer.toHexString(stem.hashCode())

    /** Where to look an answer up. */
    private val sources =
        mapOf(
            "WSO" to "AWWA Water System Operations: Water Distribution, Grades 1 & 2",
            "C600" to "ANSI/AWWA C600 (ductile iron main installation)",
            "C651" to "ANSI/AWWA C651 (disinfecting water mains)",
            "C652" to "ANSI/AWWA C652 (disinfecting storage facilities)",
            "C654" to "ANSI/AWWA C654 (disinfecting wells)",
            "NSF61" to "NSF/ANSI/CAN 61",
            "NFPA291" to "NFPA 291 (hydrant flow testing and marking)",
            "APWA" to "APWA uniform color code",
            "811" to "Call 811 and your state's dig law",
            "MUTCD" to "Manual on Uniform Traffic Control Devices, Part 6",
            "SDWA" to "Safe Drinking Water Act and 40 CFR 141",
            "RTCR" to "Revised Total Coliform Rule, 40 CFR 141 subpart Y",
            "LCR" to "Lead and Copper Rule, 40 CFR 141 subpart I",
            "AWIA" to "America's Water Infrastructure Act of 2018, section 2013",
            "WAC230" to "Washington rule WAC 246-290-230",
            "WAC490" to "Washington rule WAC 246-290-490",
            "WISHA" to "Washington rule WAC 296-155-657",
            "OSHA" to "OSHA 29 CFR 1910 and 1926",
            "OSHA-P" to "OSHA 29 CFR 1926 subpart P (excavations)",
            "OSHA-146" to "OSHA 29 CFR 1910.146 (confined spaces)",
            "OSHA-147" to "OSHA 29 CFR 1910.147 (lockout/tagout)",
            "OSHA-HAZ" to "OSHA 29 CFR 1910.1200 (hazard communication)",
        )
}
