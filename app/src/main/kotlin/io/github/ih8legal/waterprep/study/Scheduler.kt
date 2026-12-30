package io.github.ih8legal.waterprep.study

import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

enum class Grade(val value: Int) {
    Missed(1),

    /** Right, but only after seeing the choices. */
    Unsure(2),

    /** Right, and recalled before seeing the choices. */
    Knew(3),
}

/**
 * What the app remembers about one item. Days are epoch days.
 * [stability] is the number of days until the chance of remembering it falls to 90%.
 */
@Serializable
data class Memory(
    val stability: Double,
    val difficulty: Double,
    val first: Long,
    val last: Long,
    val due: Long,
    val reviews: Int = 1,
    val misses: Int = 0,
)

/** Spaced repetition: the open FSRS-5 formulas with their published default weights, plus limits that come from the test date. */
object Scheduler {
    private val w =
        doubleArrayOf(
            0.40255, 1.18385, 3.173, 15.69105, 7.1949, 0.5345, 1.4604, 0.0046, 1.54575, 0.1192, 1.01925,
            1.9395, 0.11, 0.29605, 2.2698, 0.2315, 2.9898, 0.51655, 0.6621,
        )
    private const val DECAY = -0.5
    private const val FACTOR = 19.0 / 81.0
    private const val LONGEST = 180

    /** New items a day when no test date is set. */
    const val NEW_WITHOUT_DATE = 15
    private const val MOST_NEW = 60
    private const val FEWEST_NEW = 5

    /** The last days before the test are for review only. */
    private const val REVIEW_ONLY_DAYS = 5

    fun recall(memory: Memory, day: Long): Double =
        (1 + FACTOR * (day - memory.last).coerceAtLeast(0) / memory.stability).pow(DECAY)

    fun review(before: Memory?, grade: Grade, today: Long, testDay: Long?): Memory {
        val g = grade.value
        if (before == null) {
            val stability = w[g - 1]
            return Memory(stability, firstDifficulty(g), today, today, dueAfter(stability, grade, today, testDay), misses = missed(grade))
        }
        val r = recall(before, today)
        val s = before.stability
        val d = before.difficulty
        val stability =
            when {
                before.last >= today -> s * exp(w[17] * (g - 3 + w[18]))
                grade == Grade.Missed -> min(s, w[11] * d.pow(-w[12]) * ((s + 1).pow(w[13]) - 1) * exp(w[14] * (1 - r)))
                else -> {
                    val hard = if (grade == Grade.Unsure) w[15] else 1.0
                    s * (1 + exp(w[8]) * (11 - d) * s.pow(-w[9]) * (exp(w[10] * (1 - r)) - 1) * hard)
                }
            }.coerceIn(0.1, 36500.0)
        val moved = d - w[6] * (g - 3) * (10 - d) / 9
        val difficulty = (w[7] * firstDifficulty(4) + (1 - w[7]) * moved).coerceIn(1.0, 10.0)
        return before.copy(
            stability = stability,
            difficulty = difficulty,
            last = today,
            due = dueAfter(stability, grade, today, testDay),
            reviews = before.reviews + 1,
            misses = before.misses + missed(grade),
        )
    }

    /**
     * Never past half of the time that is left, so everything comes back at least once more before the test.
     * A missed item always comes back the next day.
     */
    private fun dueAfter(stability: Double, grade: Grade, today: Long, testDay: Long?): Long {
        if (grade == Grade.Missed) return today + 1
        var days = stability.roundToInt().coerceIn(1, LONGEST)
        if (testDay != null && testDay > today) days = min(days, ((testDay - today) / 2).toInt().coerceAtLeast(1))
        return today + days
    }

    /** Enough a day to have seen everything a few days before the test. */
    fun newPerDay(unseen: Int, today: Long, testDay: Long?): Int {
        if (testDay == null || testDay < today) return NEW_WITHOUT_DATE
        val days = (testDay - today - REVIEW_ONLY_DAYS).coerceAtLeast(1)
        return ceil(unseen / days.toDouble()).toInt().coerceIn(FEWEST_NEW, MOST_NEW)
    }

    private fun firstDifficulty(g: Int) = (w[4] - exp(w[5] * (g - 1)) + 1).coerceIn(1.0, 10.0)

    private fun missed(grade: Grade) = if (grade == Grade.Missed) 1 else 0
}
