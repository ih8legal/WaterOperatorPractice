package io.github.ih8legal.waterprep.study

import kotlin.random.Random
import kotlinx.serialization.Serializable

@Serializable
data class ExamChoice(val text: String, val why: String, val right: Boolean)

@Serializable
data class ExamQuestion(val id: String, val area: Area, val topic: String, val text: String, val choices: List<ExamChoice>, val picked: Int? = null) {
    val right get() = picked != null && choices[picked].right
}

/** A mock exam that is under way. It is saved after each answer, so it can be finished later. */
@Serializable
data class Exam(val questions: List<ExamQuestion>, val at: Int = 0) {
    val answered get() = questions.count { it.picked != null }
    val score get() = questions.count { it.right }

    fun pick(choice: Int) = copy(questions = questions.mapIndexed { i, q -> if (i == at) q.copy(picked = choice) else q })

    fun go(to: Int) = copy(at = to.coerceIn(questions.indices))

    companion object {
        /** 100 questions, split like the [outline]. One state's own rules aren't on the national exam. */
        fun create(questions: List<Question>, math: List<MathItem>, outline: Outline = Outline.Edition2025, random: Random = Random.Default): Exam {
            val picked =
                Area.entries.flatMap { area ->
                    val sums = math.filter { it.area == area }.shuffled(random).take(outline.math[area] ?: 0)
                    val rest = questions.filter { it.area == area && it.onlyIn == null }.shuffled(random).take(outline.questions.getValue(area) - sums.size)
                    sums.map { of(it, random) } + rest.map { of(it, random) }
                }
            return Exam(picked.shuffled(random))
        }

        private fun of(item: MathItem, random: Random): ExamQuestion {
            val problem = item.problem(random)
            return ExamQuestion(item.id, item.area, item.topic, problem.text, choices(problem.asChoices(), random))
        }

        private fun of(q: Question, random: Random) = ExamQuestion(q.id, q.area, q.topic, q.stem, choices(q.choices, random))

        private fun choices(from: List<Choice>, random: Random) = from.shuffled(random).map { ExamChoice(it.text, it.why, it.right) }
    }
}

@Serializable
data class ExamResult(val day: Long, val score: Int, val total: Int, val byArea: Map<Area, Int>)
