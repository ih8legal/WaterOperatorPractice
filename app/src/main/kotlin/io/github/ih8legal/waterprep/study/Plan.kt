package io.github.ih8legal.waterprep.study

import kotlin.random.Random

/** What to study today. */
data class Plan(val due: List<Item>, val fresh: List<Item>) {
    val size get() = due.size + fresh.size

    /** Everything in one line, with neighbors from different topics where that's possible. */
    fun mixed(random: Random = Random.Default): List<Item> = mix((due + fresh).shuffled(random))

    companion object {
        /** What's [first] is learned before the rest, in case the time doesn't last for everything. */
        fun of(items: List<Item>, memories: Map<String, Memory>, today: Long, testDay: Long?, first: (Item) -> Boolean = { true }): Plan {
            val due = items.filter { item -> memories[item.id]?.let { it.due <= today } == true }
            val unseen = items.filter { it.id !in memories }
            val startedToday = items.count { memories[it.id]?.first == today }
            // Counted from this morning's number, so that the goal doesn't move while studying.
            val goal = Scheduler.newPerDay(unseen.size + startedToday, today, testDay)
            // The same order every time: a shuffle that depends only on the items.
            val fresh = unseen.sortedWith(compareBy({ !first(it) }, { it.id.reversed().hashCode() })).take((goal - startedToday).coerceAtLeast(0))
            return Plan(due, fresh)
        }

        fun mix(items: List<Item>): List<Item> {
            val left = items.toMutableList()
            val out = ArrayList<Item>(items.size)
            while (left.isNotEmpty()) {
                val next = left.indexOfFirst { it.topic != out.lastOrNull()?.topic }.coerceAtLeast(0)
                out += left.removeAt(next)
            }
            return out
        }
    }
}

/** A run through [items]. Anything missed comes back a little later until it's right. */
class Session(items: List<Item>) {
    private val queue = ArrayDeque(items)
    private val again = HashSet<String>()
    var done = 0
        private set

    val current: Item? get() = queue.firstOrNull()
    val left get() = queue.size
    val currentIsRepeat get() = current?.id in again

    fun answered(right: Boolean) {
        val item = queue.removeFirst()
        if (right) {
            done++
        } else {
            again += item.id
            queue.add(minOf(GAP, queue.size), item)
        }
    }

    /** Takes the current item out without grading it. */
    fun skip() {
        queue.removeFirstOrNull()
    }

    private companion object {
        const val GAP = 5
    }
}
