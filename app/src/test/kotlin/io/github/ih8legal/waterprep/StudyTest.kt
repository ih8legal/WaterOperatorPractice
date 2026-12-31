package io.github.ih8legal.waterprep

import io.github.ih8legal.waterprep.data.Library
import io.github.ih8legal.waterprep.data.Saved
import io.github.ih8legal.waterprep.data.Store
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.OwnCard
import io.github.ih8legal.waterprep.study.Exam
import io.github.ih8legal.waterprep.study.Grade
import io.github.ih8legal.waterprep.study.MathProblems
import io.github.ih8legal.waterprep.study.Memory
import io.github.ih8legal.waterprep.study.Outline
import io.github.ih8legal.waterprep.study.Place
import io.github.ih8legal.waterprep.study.Plan
import io.github.ih8legal.waterprep.study.Problem
import io.github.ih8legal.waterprep.study.QuestionFile
import io.github.ih8legal.waterprep.study.Scheduler
import io.github.ih8legal.waterprep.study.Session
import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StudyTest {
    @get:Rule val folder = TemporaryFolder()

    private val questions =
        Area.entries.flatMap { QuestionFile.parse(it, File("src/main/assets/questions/${it.file}.txt").readText()) }

    // The question bank

    @Test fun `every question is complete and different`() {
        assertTrue("${questions.size}", questions.size >= 300)
        assertEquals(questions.size, questions.map { it.id }.toSet().size)
        questions.forEach { q ->
            assertEquals(q.stem, 4, q.choices.map { it.text }.toSet().size)
            assertTrue(q.stem, q.choices.all { it.why.isNotBlank() })
            // They are first asked without the choices.
            assertFalse(q.stem, q.stem.contains("following", ignoreCase = true))
        }
    }

    @Test fun `the right answer isn't given away by its length`() {
        val longest = questions.count { q -> q.answer.text.length > q.choices.filter { !it.right }.maxOf { it.text.length } }
        assertTrue("$longest of ${questions.size}", longest < questions.size * 0.45)
    }

    // The schedule

    @Test fun `gaps grow with right answers and shrink after a miss`() {
        var memory = Scheduler.review(null, Grade.Knew, "a", 100, null)
        var gap = memory.due - 100
        repeat(4) {
            val next = Scheduler.review(memory, Grade.Knew, "a", memory.due, null)
            assertTrue(next.due - memory.due > gap)
            gap = next.due - memory.due
            memory = next
        }
        val missed = Scheduler.review(memory, Grade.Missed, "a", memory.due, null)
        assertEquals(memory.due + 1, missed.due)
        assertTrue(missed.stability < memory.stability)
        assertEquals(1, missed.misses)
    }

    @Test fun `an unsure answer comes back sooner than a known one`() {
        val memory = Memory(10.0, 5.0, first = 0, last = 90, due = 100)
        assertTrue(Scheduler.review(memory, Grade.Unsure, "a", 100, null).due < Scheduler.review(memory, Grade.Knew, "a", 100, null).due)
    }

    @Test fun `recall is certain at once and 90 percent after the stability`() {
        val memory = Memory(10.0, 5.0, 0, 0, 10)
        assertEquals(1.0, Scheduler.recall(memory, 0), 1e-9)
        assertEquals(0.9, Scheduler.recall(memory, 10), 1e-9)
    }

    @Test fun `reviews are moved to before the test unless they aren't needed`() {
        val memory = Memory(12.0, 5.0, 0, 88, 100)
        val without = Scheduler.review(memory, Grade.Knew, "a", 100, null)
        assertTrue("${without.due}", without.due > 126)
        val due = listOf("a", "b", "c", "d", "e").map { Scheduler.review(memory, Grade.Knew, it, 100, 130).due }
        assertTrue("$due", due.all { it in 110..124 } && due.toSet().size > 2)
        val strong = Memory(100.0, 3.0, 0, 0, 100)
        assertTrue("known for much longer than that", Scheduler.review(strong, Grade.Knew, "a", 100, 120).due > 150)
        assertTrue("a passed test date is ignored", Scheduler.review(memory, Grade.Knew, "a", 100, 50).due > 126)
    }

    @Test fun `changing the test date moves reviews there and back`() {
        val memory = Memory(30.0, 5.0, 0, 100, 130)
        val sooner = Scheduler.replan(memory, "a", 100, 125)
        assertTrue(sooner.due in 108..120)
        assertEquals(memory, Scheduler.replan(sooner, "a", 100, null))
        val missed = memory.copy(due = 101)
        assertEquals(missed, Scheduler.replan(missed, "a", 100, 125))
    }

    @Test fun `following the plan shows everything before the test`() {
        val items = questions
        val testDay = 40L
        val memories = HashMap<String, Memory>()
        val random = Random(1)
        var most = 0
        for (day in 0L until testDay) {
            val today = Plan.of(items, memories, day, testDay)
            most = maxOf(most, today.size)
            for (item in today.mixed(random)) {
                val right = random.nextDouble() < if (item.id in memories) 0.85 else 0.5
                memories[item.id] = Scheduler.review(memories[item.id], if (right) Grade.Knew else Grade.Missed, item.id, day, testDay)
            }
            assertEquals("done means done", 0, Plan.of(items, memories, day, testDay).size)
        }
        assertEquals(items.size, memories.size)
        assertTrue("never too much in a day, but there were $most", most < 110)
        val expected = memories.values.map { Scheduler.recall(it, testDay) }.average()
        assertTrue("expected recall $expected", expected > 0.85)
    }

    @Test fun `neighbors have different topics when possible`() {
        val mixed = Plan(questions.take(60), emptyList()).mixed(Random(2))
        assertEquals(60, mixed.size)
        assertTrue(mixed.zipWithNext().count { (a, b) -> a.topic == b.topic } <= 5)
    }

    @Test fun `a missed item comes back in the same session until it is right`() {
        val session = Session(questions.take(8))
        val first = session.current
        session.answered(false)
        assertEquals(8, session.left)
        repeat(5) { session.answered(true) }
        assertEquals(first, session.current)
        assertTrue(session.currentIsRepeat)
        session.answered(true)
        repeat(2) { session.answered(true) }
        assertNull(session.current)
        assertEquals(8, session.done)
    }

    // Math

    @Test fun `known problems have the right answers`() {
        // Worked out by hand, to check the formulas independently of the code.
        fun answerOf(id: String, check: (String, List<Double>) -> Double) {
            val item = MathProblems.all.first { it.id == id }
            repeat(50) {
                val problem = item.problem(Random(it))
                val numbers = Regex("\\d[\\d,]*\\.?\\d*").findAll(problem.text).map { n -> n.value.replace(",", "").trimEnd('.').toDouble() }.toList()
                val expected = check(problem.text, numbers)
                assertEquals(problem.text, expected, problem.answer, expected * 0.005)
            }
        }
        val pi = Math.PI
        answerOf("m-tank") { _, (d, h) -> pi * d / 2 * d / 2 * h * 7.48 }
        answerOf("m-box") { _, (l, w, h) -> l * w * h * 7.48 }
        answerOf("m-pipe") { _, (l, d) -> pi * (d / 24) * (d / 24) * l * 7.48 }
        answerOf("m-psi") { _, (h) -> h * 0.433 }
        answerOf("m-head") { _, (p) -> p / 0.433 }
        answerOf("m-flow") { _, (v, d) -> pi * (d / 24) * (d / 24) * v * 448.8 }
        answerOf("m-velocity") { _, (d, q) -> q / 448.8 / (pi * (d / 24) * (d / 24)) }
        answerOf("m-detention") { _, (v, q) -> v / (q * 60) }
        answerOf("m-percapita") { _, (people, total) -> total / people }
        answerOf("m-drawdown") { _, (static, pumping) -> pumping - static }
        answerOf("m-capacity") { _, (q, static, pumping) -> q / (pumping - static) }
        answerOf("m-mgd") { _, (q) -> q * 694.4 }
        answerOf("m-pounds") { _, (gal, dose) -> gal * 8.34 * dose / 1e6 }
        answerOf("m-hypo") { _, (strength, gal, dose) -> gal * 8.34 * dose / 1e6 / (strength / 100) }
        answerOf("m-water-hp") { _, (q, h) -> q * 8.34 * h / 33000 }
        answerOf("m-brake-hp") { _, (q, h, e) -> q * 8.34 * h / 33000 / (e / 100) }
        answerOf("m-trench") { _, (l, w, d) -> l / 3 * (w / 3) * (d / 3) }
        answerOf("m-loss") { _, (made, billed) -> 100 - billed / made * 100 }
        answerOf("m-dose") { _, (demand, residual) -> demand + residual }
        answerOf("m-scale") { _, n -> n[1] * n[2] }
        answerOf("m-reading") { _, (before, after) -> (after - before) * 100 }
        answerOf("m-square") { _, (small, big) -> big * big / small / small }
    }

    @Test fun `every problem has four different choices with one right`() {
        for (item in MathProblems.all) {
            repeat(300) {
                val problem = item.problem(Random(it))
                val choices = problem.asChoices()
                assertEquals(problem.text, 4, choices.map { c -> c.text }.toSet().size)
                assertEquals(1, choices.count { c -> c.right })
                // Working with the rounded numbers in the steps must be good enough.
                assertTrue(problem.accepts(Problem.read(Problem.show(problem.answer))!!))
            }
        }
    }

    @Test fun `answers can be typed in different ways`() {
        assertEquals(1250.5, Problem.read("1,250.5 gal")!!, 0.0)
        assertEquals(0.5, Problem.read(".5")!!, 0.0)
        assertNull(Problem.read("."))
        assertNull(Problem.read(""))
    }

    // The mock exam

    @Test fun `the 2017 outline has its own split`() {
        val exam = Exam.create(questions, MathProblems.all, Outline.Edition2017, Random(5))
        assertEquals(100, exam.questions.size)
        assertEquals(27, exam.questions.count { it.area == Area.Quality })
        assertEquals(8, exam.questions.count { it.topic == "Math" })
        Outline.entries.forEach { assertEquals(100, it.questions.values.sum()) }
    }

    @Test fun `state rules are only asked in that state, and never in the national exam`() {
        val washington = questions.filter { it.onlyIn == "WA" }
        assertEquals(5, washington.size)
        questions.filter { it.stem.contains("Washington") }.forEach { assertEquals(it.stem, "WA", it.onlyIn) }
        assertTrue(Library.daily(questions, Saved(state = "WA")).containsAll(washington))
        assertTrue(Library.daily(questions, Saved(state = "OR")).none { it in washington })
        assertTrue(Library.daily(questions, Saved()).none { it in washington })
        repeat(20) { seed ->
            val ids = Exam.create(questions, MathProblems.all, random = Random(seed)).questions.map { it.id }
            assertTrue(washington.none { it.id in ids })
        }
    }

    @Test fun `there is an entry for every state`() {
        assertEquals(51, Place.all.map { it.code }.toSet().size)
        assertEquals(Place.all.map { it.name }.sorted(), Place.all.map { it.name })
        assertTrue(Place.all.all { it.url.startsWith("https://") })
        assertEquals(Outline.Edition2017, Place.of("OR")!!.outline)
        assertNull(Place.of(""))
    }

    @Test fun `most questions name a source`() {
        val sourced = questions.count { it.reference != null }
        println("SOURCED $sourced of ${questions.size}, with a page ${questions.count { it.reference?.page != null }}")
        assertTrue(sourced > questions.size * 0.85)
    }

    @Test fun `the mock exam is split like the real one`() {
        val exam = Exam.create(questions, MathProblems.all, random = Random(3))
        assertEquals(100, exam.questions.map { it.id }.toSet().size)
        Area.entries.forEach { area -> assertEquals(Outline.Edition2025.questions[area], exam.questions.count { it.area == area }) }
        assertEquals(9, exam.questions.count { it.topic == "Math" })
        val right = exam.pick(exam.questions[0].choices.indexOfFirst { it.right })
        assertEquals(1, right.score)
        assertEquals(1, right.answered)
        assertEquals(0, right.pick(exam.questions[0].choices.indexOfFirst { !it.right }).score)
        assertEquals(99, exam.go(500).at)
    }

    // Saving

    @Test fun `progress survives a restart and a broken file`() {
        val store = Store(folder.root)
        assertEquals(Saved(), store.load())
        val first = Saved(testDay = 5, memories = mapOf("a" to Memory(1.0, 2.0, 3, 4, 5)), cards = listOf(OwnCard("own-1", "Q", "A", Area.Safety)))
        store.save(first)
        val second = first.copy(flagged = setOf("a"), exam = Exam.create(questions, MathProblems.all, random = Random(4)))
        store.save(second)
        assertEquals(second, Store(folder.root).load())
        File(folder.root, "progress.json").writeText("{ broken")
        assertEquals(first, Store(folder.root).load())
        store.save(second)
        File(folder.root, "progress.json").writeText("")
        assertEquals("the broken file didn't replace the spare one", first, Store(folder.root).load())
    }
}
