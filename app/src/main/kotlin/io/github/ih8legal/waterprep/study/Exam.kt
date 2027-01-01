package io.github.ih8legal.waterprep.study

import kotlin.math.roundToInt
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
data class Exam(val questions: List<ExamQuestion>, val at: Int = 0, val cert: Cert = Cert.WDM1) {
    val answered get() = questions.count { it.picked != null }
    val score get() = questions.count { it.right }

    fun pick(choice: Int) = copy(questions = questions.mapIndexed { i, q -> if (i == at) q.copy(picked = choice) else q })

    fun go(to: Int) = copy(at = to.coerceIn(questions.indices))

    companion object {
        /** About how many come from the exam's own level. The rest are basics that it also asks. */
        private const val OWN = 0.6

        /** Split like the [outline]. One state's own rules aren't on a national exam. */
        fun create(questions: List<Question>, math: List<MathItem>, cert: Cert = Cert.WDM1, outline: Outline = cert.outline(null), random: Random = Random.Default): Exam {
            val asked = questions.filter { cert.asks(it) && (it.onlyIn == null || !cert.national) }
            val picked =
                outline.questions.flatMap { (area, count) ->
                    val sums = math.filter { it.areaFor(cert) == area }.shuffled(random).take(outline.math[area] ?: 0)
                    val left = count - sums.size
                    val (own, basic) = asked.filter { it.area == area }.shuffled(random).partition { cert.isOwn(it.levels) }
                    val first = own.take((left * OWN).roundToInt())
                    val rest = (basic + own.drop(first.size)).shuffled(random).take(left - first.size)
                    sums.map { of(it, area, random) } + (first + rest).map { of(it, random) }
                }
            return Exam(picked.shuffled(random), cert = cert)
        }

        private fun of(item: MathItem, area: Area, random: Random): ExamQuestion {
            val problem = item.problem(random)
            return ExamQuestion(item.id, area, item.topic, problem.text, choices(problem.asChoices(), random))
        }

        private fun of(q: Question, random: Random) = ExamQuestion(q.id, q.area, q.topic, q.stem, choices(q.choices, random))

        private fun choices(from: List<Choice>, random: Random) = from.shuffled(random).map { ExamChoice(it.text, it.why, it.right) }
    }
}

@Serializable
data class ExamResult(val day: Long, val score: Int, val total: Int, val byArea: Map<Area, Int>, val cert: Cert = Cert.WDM1)
