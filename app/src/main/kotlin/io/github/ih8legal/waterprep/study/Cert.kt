package io.github.ih8legal.waterprep.study

const val WASHINGTON = "WA"

/** A family of exams. Question files name it by its [letter]. */
enum class Kind(val letter: Char) {
    Distribution('D'),
    Treatment('T'),
    Small('S'),
    Specialist('C'),
    Tester('B'),
    ;

    companion object {
        /** Reads tags such as "D1" or "C". Those without a number count as level 1. */
        fun levels(tags: List<String>): Map<Kind, Int> = tags.associate { tag -> entries.first { it.letter == tag[0] } to (tag.drop(1).ifEmpty { "1" }.toInt()) }
    }
}

/** How many of an exam's questions each area gets, and about how many of those are math. */
class Outline(val label: String, val questions: Map<Area, Int>, val math: Map<Area, Int> = emptyMap()) {
    val size get() = questions.values.sum()

    companion object {
        private fun distribution(label: String, questions: List<Int>, math: List<Int>) = of(label, listOf(Area.Components, Area.Equipment, Area.Quality, Area.Safety), questions, math)

        private fun treatment(questions: List<Int>, math: List<Int>) =
            of("2025", listOf(Area.Process, Area.Laboratory, Area.Machinery, Area.SourceWater, Area.Safety), questions, math)

        private fun of(label: String, areas: List<Area>, questions: List<Int>, math: List<Int>) = Outline(label, areas.zip(questions).toMap(), areas.zip(math).toMap())

        val Edition2025 = distribution("2025", listOf(35, 30, 15, 20), listOf(6, 3, 0, 0))

        /** The outline only gives the total of 8 math questions, so their areas are a guess. */
        val Edition2017 = distribution("2017", listOf(25, 24, 27, 24), listOf(5, 3, 0, 0))
        val Distribution2 = distribution("2025", listOf(32, 28, 20, 20), listOf(6, 3, 1, 1))
        val Distribution3 = distribution("2025", listOf(23, 25, 25, 27), listOf(4, 3, 4, 1))
        val Distribution4 = distribution("2025", listOf(23, 21, 30, 26), listOf(4, 8, 3, 1))
        val Treatment1 = treatment(listOf(31, 16, 26, 15, 12), listOf(7, 0, 2, 1, 0))
        val Treatment2 = treatment(listOf(32, 16, 24, 15, 13), listOf(5, 1, 4, 0, 0))
        val Treatment3 = treatment(listOf(33, 16, 23, 15, 13), listOf(6, 1, 3, 0, 2))
        val Treatment4 = treatment(listOf(35, 17, 20, 14, 14), listOf(6, 2, 5, 1, 1))

        /** Its six parts, put into the app's four. The outline gives no number for math, so that is a guess. */
        val SmallSystem = distribution("small system", listOf(11, 13, 10, 16), listOf(3, 1, 1, 0))

        /** Neither split is published, so these are guesses. They are shorter than the real exams. */
        val Specialist = Outline("guessed", mapOf(Area.Hazards to 13, Area.Preventers to 15, Area.Testing to 10, Area.Program to 22))
        val Tester = Outline("guessed", mapOf(Area.Hazards to 15, Area.Preventers to 18, Area.Testing to 25, Area.Program to 2))
    }
}

/** An exam to study for. [title] is its national name and [washington] what Washington calls the certificate. */
enum class Cert(val kind: Kind, val level: Int, val title: String, val washington: String, val about: String, private val newest: Outline) {
    WDM1(Kind.Distribution, 1, "Distribution Class I", "WDM 1", "Pipes, pumps, tanks and repairs", Outline.Edition2025),
    WDM2(Kind.Distribution, 2, "Distribution Class II", "WDM 2", "Pipes, pumps, tanks and repairs", Outline.Distribution2),
    WDM3(Kind.Distribution, 3, "Distribution Class III", "WDM 3", "Pipes, pumps, tanks and repairs", Outline.Distribution3),
    WDM4(Kind.Distribution, 4, "Distribution Class IV", "WDM 4", "Pipes, pumps, tanks and repairs", Outline.Distribution4),
    WTPO1(Kind.Treatment, 1, "Treatment Class I", "WTPO 1", "Filters, chemicals and lab tests", Outline.Treatment1),
    WTPO2(Kind.Treatment, 2, "Treatment Class II", "WTPO 2", "Filters, chemicals and lab tests", Outline.Treatment2),
    WTPO3(Kind.Treatment, 3, "Treatment Class III", "WTPO 3", "Filters, chemicals and lab tests", Outline.Treatment3),
    WTPO4(Kind.Treatment, 4, "Treatment Class IV", "WTPO 4", "Filters, chemicals and lab tests", Outline.Treatment4),
    WDS(Kind.Small, 1, "Very Small System", "WDS", "For the smallest systems", Outline.SmallSystem),
    CCS(Kind.Specialist, 1, "Cross-Connection Specialist", "CCS", "Runs a cross-connection control program", Outline.Specialist),
    BAT(Kind.Tester, 1, "Backflow Assembly Tester", "BAT", "The written part. The hands-on part needs practice with real assemblies", Outline.Tester),
    ;

    val areas: List<Area> get() = newest.questions.keys.toList()
    val hasMath get() = newest.math.isNotEmpty()

    /** Washington writes the specialist exam itself, so the state's own rules are on it. */
    val national get() = this != CCS
    val splitIsPublished get() = newest.label != "guessed"

    /** Older editions are only known for the first distribution class. */
    fun outline(place: Place?) = if (this == WDM1 && place != null) place.outline else newest

    fun name(place: Place?) = if (place?.code == WASHINGTON) washington else title

    fun fullName(place: Place?) = if (place?.code == WASHINGTON) "$washington, $title" else title

    private fun levelOf(levels: Map<Kind, Int>): Int? = levels[kind] ?: if (kind == Kind.Small) levels[Kind.Distribution]?.takeIf { it == 1 } else null

    /** What is asked only in one state is on that state's own exam, but not on a national one. */
    fun asks(question: Question) = question.area in areas && asks(question.levels)

    private fun asks(levels: Map<Kind, Int>) = levelOf(levels)?.let { it <= level } == true

    /** Whether this is written for about this level, and isn't only a basic that every lower level has too. */
    fun isOwn(levels: Map<Kind, Int>) =
        when {
            kind == Kind.Small -> Kind.Small in levels
            level == 1 -> true
            else -> (levels[kind] ?: 0) >= maxOf(2, level - 1)
        }

    companion object {
        fun of(name: String?) = entries.find { it.name == name } ?: WDM1
    }
}
