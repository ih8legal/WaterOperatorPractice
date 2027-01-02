package io.github.ih8legal.waterprep

import io.github.ih8legal.waterprep.data.Library
import io.github.ih8legal.waterprep.data.Saved
import io.github.ih8legal.waterprep.data.Store
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.OwnCard
import io.github.ih8legal.waterprep.study.Cert
import io.github.ih8legal.waterprep.study.Exam
import io.github.ih8legal.waterprep.study.Grade
import io.github.ih8legal.waterprep.study.Kind
import io.github.ih8legal.waterprep.study.MathProblems
import io.github.ih8legal.waterprep.study.Memory
import io.github.ih8legal.waterprep.study.Outline
import io.github.ih8legal.waterprep.study.Place
import io.github.ih8legal.waterprep.study.Uses
import io.github.ih8legal.waterprep.study.Plan
import io.github.ih8legal.waterprep.study.Problem
import io.github.ih8legal.waterprep.study.Question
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
        assertTrue("${questions.size}", questions.size >= 850)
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
        assertTrue("$longest of ${questions.size}", longest < questions.size * 0.35)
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
        for (cert in Cert.entries) {
            val items = Library.daily(questions, Saved(state = "WA", cert = cert))
            val testDay = 40L
            val memories = HashMap<String, Memory>()
            val random = Random(1)
            var most = 0
            for (day in 0L until testDay) {
                val today = Plan.of(items, memories, day, testDay) { cert.isOwn((it as Question).levels) }
                most = maxOf(most, today.size)
                for (item in today.mixed(random)) {
                    val right = random.nextDouble() < if (item.id in memories) 0.85 else 0.5
                    memories[item.id] = Scheduler.review(memories[item.id], if (right) Grade.Knew else Grade.Missed, item.id, day, testDay)
                }
                assertEquals("done means done", 0, Plan.of(items, memories, day, testDay).size)
            }
            println("DAILY $cert ${items.size} questions, at most $most in a day")
            assertEquals(items.size, memories.size)
            assertTrue("$cert: never too much in a day, but there were $most", most < 110)
            val expected = memories.values.map { Scheduler.recall(it, testDay) }.average()
            assertTrue("$cert: expected recall $expected", expected > 0.85)
        }
    }

    @Test fun `a higher exam starts with its own level`() {
        val items = Library.daily(questions, Saved(cert = Cert.WTPO3))
        val plan = Plan.of(items, emptyMap(), 0, null) { Cert.WTPO3.isOwn((it as Question).levels) }
        assertTrue(plan.fresh.isNotEmpty() && plan.fresh.all { (it as Question).levels.getValue(Kind.Treatment) >= 2 })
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
        answerOf("m-feed") { _, (q, dose) -> q * 1e6 * 3.785 * dose / 1000 / 453.6 }
        answerOf("m-feed-pure") { _, (q, dose, pure) -> q * 1e6 * 3.785 * dose / 1000 / 453.6 / (pure / 100) }
        answerOf("m-actual-dose") { _, (lb, mg) -> lb * 453.6 * 1000 / (mg * 1e6 * 3.785) }
        answerOf("m-ct") { _, (c, t) -> c * t }
        answerOf("m-ct-baffle") { _, (v, q, factor, c) -> v / q * factor * c }
        answerOf("m-blend") { _, (c1, q1, q2, c2) -> (c1 * q1 + c2 * q2) / (q1 + q2) }
        answerOf("m-dilute") { _, (v, weak, strong) -> v * (weak / strong) }
        answerOf("m-pump-ml") { _, (strength, q, dose) -> q * 1e6 * 3.785 * dose / 1440 / strength }
        answerOf("m-stroke") { _, (most, wanted) -> 100 * wanted / most }
        answerOf("m-motor-hp") { _, (q, h, pump, motor) -> q * 8.34 * h / 33000 * 100 / pump * 100 / motor }
        answerOf("m-wire") { _, (q, h, kw) -> q * 8.34 * h / 33000 * 0.746 / kw * 100 }
        answerOf("m-energy") { _, (hp, hours, cents, days) -> hp * 0.746 * hours * days * cents / 100 }
        answerOf("m-chem-cost") { _, (q, dose, price, days) -> q * dose * 8.34 * days * price }
        answerOf("m-overtime") { _, (people, hours, wage) -> people * hours * wage * 1.5 }
        answerOf("m-filter-rate") { _, (l, w, q) -> q / (l * w) }
        answerOf("m-backwash") { _, n -> n[0] * n[1] * n.last() }
        answerOf("m-rise") { _, (rate) -> rate / 7.48 * 12 }
        answerOf("m-drop") { _, (inches, minutes) -> inches / 12 * 7.48 / minutes }
        answerOf("m-overflow") { _, n -> n[3] * 1e6 / (n[0] * n[1]) }
        answerOf("m-weir") { _, (d, q) -> q * 1e6 / (pi * d) }
        answerOf("m-removal") { _, (before, after) -> 100 - after / before * 100 }
        answerOf("m-average") { _, n -> n.takeLast(5).average() }
        answerOf("m-alkalinity") { _, (acid, normality, sample) -> acid * normality * 50000 / sample }
        answerOf("m-dry-feed") { _, (grams, minutes) -> grams / minutes * 60 * 24 / 453.6 }
        answerOf("m-acre-foot") { _, (acres, depth) -> acres * 43560 * depth * 7.48 / 1e6 }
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

    @Test fun `every problem is worked out by hand here too`() {
        val checked = Regex("answerOf\\(\"(m-[a-z-]+)\"").findAll(File("src/test/kotlin/io/github/ih8legal/waterprep/StudyTest.kt").readText()).map { it.groupValues[1] }.toSet()
        assertEquals(emptySet<String>(), MathProblems.all.map { it.id }.toSet() - checked)
    }

    @Test fun `answers can be typed in different ways`() {
        assertEquals(1250.5, Problem.read("1,250.5 gal")!!, 0.0)
        assertEquals(0.5, Problem.read(".5")!!, 0.0)
        assertNull(Problem.read("."))
        assertNull(Problem.read(""))
    }

    // The mock exam

    @Test fun `the 2017 outline has its own split`() {
        val exam = Exam.create(questions, MathProblems.all, outline = Outline.Edition2017, random = Random(5))
        assertEquals(100, exam.questions.size)
        assertEquals(27, exam.questions.count { it.area == Area.Quality })
        assertEquals(8, exam.questions.count { it.topic == "Math" })
        assertEquals(Outline.Edition2017, Cert.WDM1.outline(Place.of("OR")))
        assertEquals(Outline.Distribution2, Cert.WDM2.outline(Place.of("OR")))
    }

    @Test fun `every exam can be filled and keeps its split`() {
        for (cert in Cert.entries) {
            val outline = cert.outline(null)
            val expected = when (cert.kind) {
                Kind.Distribution, Kind.Treatment -> 100
                Kind.Small -> 50
                Kind.Specialist, Kind.Tester -> 60
            }
            assertEquals(expected, outline.size)
            val daily = Library.daily(questions, Saved(state = "WA", cert = cert)).map { it.id }
            repeat(20) { seed ->
                val exam = Exam.create(questions, MathProblems.all, cert, random = Random(seed))
                assertEquals(cert, exam.cert)
                assertEquals(cert.name, outline.size, exam.questions.map { it.id }.toSet().size)
                outline.questions.forEach { (area, count) -> assertEquals("$cert $area", count, exam.questions.count { it.area == area }) }
                outline.math.forEach { (area, count) -> assertEquals("$cert $area math", count, exam.questions.count { it.area == area && it.topic == "Math" }) }
                exam.questions.filter { it.topic != "Math" }.forEach { assertTrue("$cert: ${it.text}", it.id in daily) }
            }
        }
    }

    @Test fun `higher levels ask what the lower ones do, and more`() {
        fun ids(cert: Cert) = questions.filter { cert.asks(it) }.map { it.id }.toSet()
        for (levels in listOf(listOf(Cert.WDM1, Cert.WDM2, Cert.WDM3, Cert.WDM4), listOf(Cert.WTPO1, Cert.WTPO2, Cert.WTPO3, Cert.WTPO4))) {
            levels.zipWithNext().forEach { (low, high) -> assertTrue("$high", ids(high).containsAll(ids(low)) && ids(high).size >= ids(low).size + 30) }
        }
        assertTrue(ids(Cert.WDS).containsAll(ids(Cert.WDM1)))
        assertTrue(ids(Cert.WTPO1).none { id -> questions.first { it.id == id }.area == Area.Components })
        // Every question belongs to at least one exam.
        assertEquals(emptyList<String>(), questions.filter { q -> Cert.entries.none { it.asks(q) } }.map { it.stem })
        // Most of a higher exam is from that level or the one below.
        val exam = Exam.create(questions, MathProblems.all, Cert.WTPO4, random = Random(1))
        val byId = questions.associateBy { it.id }
        assertTrue(exam.questions.mapNotNull { byId[it.id] }.count { it.levels.getValue(Kind.Treatment) >= 3 } >= 48)
    }

    @Test fun `math is asked in the exams that have it`() {
        for (cert in Cert.entries) {
            val kinds = MathProblems.all.mapNotNull { it.areaFor(cert) }
            assertEquals(cert.name, cert.hasMath, kinds.size >= 10)
            assertTrue(cert.name, cert.areas.containsAll(kinds))
        }
    }

    @Test fun `own cards are reviewed with their exam`() {
        val card = OwnCard("own-1", "Q", "A", Area.Components)
        assertTrue(card in Library.daily(questions, Saved(cards = listOf(card), cert = Cert.WDM3)))
        assertFalse(card in Library.daily(questions, Saved(cards = listOf(card), cert = Cert.CCS)))
    }

    @Test fun `state rules are only asked in that state, and never in the national exam`() {
        val washington = questions.filter { it.onlyIn == "WA" }
        assertEquals(5, washington.count { Cert.WDM1.asks(it) })
        questions.filter { it.stem.contains("Washington") }.forEach { assertEquals(it.stem, "WA", it.onlyIn) }
        val all = Cert.entries.flatMap { Library.daily(questions, Saved(state = "WA", cert = it)) }.toSet()
        assertTrue(all.containsAll(washington))
        assertTrue(Library.daily(questions, Saved(state = "OR")).none { it in washington })
        assertTrue(Library.daily(questions, Saved()).none { it in washington })
        for (cert in Cert.entries.filter { it.national }) {
            assertTrue(cert.name, Library.daily(questions, Saved(state = "OR", cert = cert)).none { it in washington })
            repeat(20) { seed ->
                val ids = Exam.create(questions, MathProblems.all, cert, random = Random(seed)).questions.map { it.id }
                assertTrue(cert.name, washington.none { it.id in ids })
            }
        }
        // The specialist exam is Washington's own, so its rules are asked wherever that exam is studied for.
        assertTrue(Library.daily(questions, Saved(state = "OR", cert = Cert.CCS)).count { it in washington } > 20)
    }

    @Test fun `there is an entry for every state`() {
        assertEquals(51, Place.states.size)
        assertEquals(56, Place.all.map { it.code }.toSet().size)
        for (places in listOf(Place.states, Place.provinces)) assertEquals(places.map { it.name }.sorted(), places.map { it.name })
        assertEquals(mapOf(Uses.Yes to 25, Uses.Own to 22, Uses.Unsure to 4), Place.states.groupingBy { it.uses }.eachCount())
        assertTrue(Place.provinces.all { it.canadian && it.uses == Uses.Yes && "metric" in it.explanation })
        assertTrue(Place.states.none { it.canadian || "metric" in it.explanation })
        assertTrue(Place.all.all { it.url.startsWith("https://") })
        assertEquals(Outline.Edition2017, Place.of("OR")!!.outline)
        assertNull(Place.of(""))
    }

    @Test fun `most questions name a source`() {
        val sourced = questions.count { it.reference != null }
        println("SOURCED $sourced of ${questions.size}, with a page ${questions.count { it.reference?.page != null }}")
        assertTrue(sourced > questions.size * 0.65)
    }

    @Test fun `the mock exam is split like the real one`() {
        val exam = Exam.create(questions, MathProblems.all, random = Random(3))
        assertEquals(100, exam.questions.map { it.id }.toSet().size)
        Outline.Edition2025.questions.forEach { (area, count) -> assertEquals(count, exam.questions.count { it.area == area }) }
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
