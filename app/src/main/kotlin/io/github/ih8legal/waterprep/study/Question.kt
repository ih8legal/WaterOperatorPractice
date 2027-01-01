package io.github.ih8legal.waterprep.study

import kotlinx.serialization.Serializable

/** The parts that the exam outlines are divided into. Distribution and treatment share the last one of the first four. */
enum class Area(val title: String, val file: String) {
    Components("System components", "components"),
    Equipment("Equipment and repair", "equipment"),
    Quality("Water quality", "quality"),
    Safety("Safety and admin", "safety"),
    Process("Treatment process", "process"),
    Laboratory("Laboratory", "laboratory"),
    Machinery("Plant equipment", "machinery"),
    SourceWater("Source water", "source"),
    Hazards("Backflow and hazards", "hazards"),
    Preventers("Backflow preventers", "preventers"),
    Testing("Testing assemblies", "testing"),
    Program("Rules and program", "program"),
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
    /** Null for general knowledge that no free source was found for. */
    val reference: Reference?,
    /** The exams that ask this, each with the lowest level that does. */
    val levels: Map<Kind, Int>,
    /** The state whose own rule this is. It is only asked there. */
    val onlyIn: String? = null,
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
        val head = lines[0].drop(2).split(" | ").also { require(it.size in 2..3) { block } }
        val (topic, source) = head
        val tags = head.getOrElse(2) { "D1" }.split(" ")
        val states = tags.filter { it == WASHINGTON }
        val choices =
            lines.drop(2).map { line ->
                val parts = line.drop(2).split(" ~ ")
                require(parts.size == 2 && line[0] in "=-") { "Not a choice: $line" }
                Choice(parts[0], parts[1], right = line[0] == '=')
            }
        require(choices.count { it.right } == 1) { "Needs one right answer:\n$block" }
        return Question(idOf(lines[1]), area, topic, lines[1], choices, Sources.reference(source), Kind.levels(tags - states), states.firstOrNull() ?: Sources.stateOf(source))
    }

    /** From the wording, so questions can be moved or added without losing anyone's progress. */
    private fun idOf(stem: String) = "q" + Integer.toHexString(stem.hashCode())
}
