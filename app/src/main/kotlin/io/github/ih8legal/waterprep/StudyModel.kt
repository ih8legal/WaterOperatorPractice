package io.github.ih8legal.waterprep

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import io.github.ih8legal.waterprep.data.Library
import io.github.ih8legal.waterprep.data.Saved
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.OwnCard
import io.github.ih8legal.waterprep.study.Cert
import io.github.ih8legal.waterprep.study.Choice
import io.github.ih8legal.waterprep.study.Exam
import io.github.ih8legal.waterprep.study.ExamResult
import io.github.ih8legal.waterprep.study.Grade
import io.github.ih8legal.waterprep.study.Item
import io.github.ih8legal.waterprep.study.MathItem
import io.github.ih8legal.waterprep.study.MathProblems
import io.github.ih8legal.waterprep.study.Place
import io.github.ih8legal.waterprep.study.Plan
import io.github.ih8legal.waterprep.study.Problem
import io.github.ih8legal.waterprep.study.Question
import io.github.ih8legal.waterprep.study.Scheduler
import io.github.ih8legal.waterprep.study.Session
import java.time.LocalDate
import java.util.UUID

enum class Screen { Home, Study, Exam, ExamResult, Cards, Flagged, Links, About, Places, Certs }

/** One item on screen, from the question to its explanation. */
sealed interface Showing {
    val item: Item

    data class Ask(override val item: Question, val choices: List<Choice>, val knew: Boolean? = null, val picked: Int? = null) : Showing {
        val right get() = picked?.let(choices::getOrNull)?.right == true
    }

    /** With [choices], one is [picked]. Without them, the answer is [typed]. */
    data class Work(
        override val item: MathItem,
        val problem: Problem,
        val choices: List<Choice>? = null,
        val typed: String? = null,
        val picked: Int? = null,
    ) : Showing {
        val solved get() = typed != null || picked != null
        val value get() = typed?.let(Problem::read)
        val right get() = if (picked != null) choices?.get(picked)?.right == true else value?.let(problem::accepts) == true
    }

    data class Card(override val item: OwnCard, val turned: Boolean = false) : Showing
}

class StudyModel(app: Application) : AndroidViewModel(app) {
    val questions: List<Question> = Library.questions(app)
    private val store = Library.store(app)

    var saved by mutableStateOf(store.load())
        private set
    var today by mutableStateOf(LocalDate.now().toEpochDay())
        private set

    /** The state and then the exam are asked for when the app is first opened. */
    private val stack = mutableStateListOf(Screen.Home).apply { if (saved.state == null) addAll(listOf(Screen.Certs, Screen.Places)) }
    val screen get() = stack.last()

    var showing by mutableStateOf<Showing?>(null)
        private set
    var progress by mutableStateOf(0 to 0)
        private set
    private var session = Session(emptyList())

    val items: List<Item> get() = Library.daily(questions, saved)
    val place: Place? get() = Place.of(saved.state)
    val cert: Cert get() = saved.cert
    val plan: Plan get() = Plan.of(items, saved.memories, today, saved.testDay) { it !is Question || cert.isOwn(it.levels) }

    var remindersAllowed by mutableStateOf(true)
        private set

    /** The app may stay open past midnight, and reminders can be blocked in the phone's settings meanwhile. */
    fun refresh() {
        today = LocalDate.now().toEpochDay()
        remindersAllowed = Reminders.allowed(getApplication())
        // Also after a backup was restored or the app was force stopped, when there's no alarm.
        Reminders.set(getApplication(), saved.reminder)
    }

    /** An exam that is under way keeps its questions. */
    fun setPlace(code: String) = change { copy(state = code) }

    fun setCert(cert: Cert) = change { copy(cert = cert) }

    /** How many questions an exam has here, not counting math. */
    fun sizeOf(cert: Cert) = Library.daily(questions, saved.copy(cert = cert, cards = emptyList())).size

    fun setChoicesOnly(on: Boolean) = change { copy(choicesOnly = on) }

    fun setReminder(minute: Int?) {
        change { copy(reminder = minute) }
        refresh()
    }

    fun open(screen: Screen) {
        stack += screen
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    private fun change(edit: Saved.() -> Saved) {
        saved = saved.edit()
        store.save(saved)
    }

    // Studying

    fun startDaily() = start(plan.mixed())

    /** Ten kinds of problems from this exam, the least practiced and weakest first. */
    fun startMath() = start(MathProblems.all.filter { it.areaFor(cert) != null }.shuffled().sortedBy { item -> saved.memories[item.id]?.let { Scheduler.recall(it, today + 1) } ?: 0.0 }.take(MATH))

    /** More of what's most likely to be forgotten, once today's plan is done. */
    fun startExtra() = start(Plan.mix(items.sortedBy { item -> saved.memories[item.id]?.let { Scheduler.recall(it, today + 1) } ?: 1.0 }.take(EXTRA)))

    fun startArea(area: Area) =
        start(Plan.mix(items.filter { it.area == area }.shuffled().sortedBy { item -> saved.memories[item.id]?.let { Scheduler.recall(it, today + 1) } ?: 0.5 }.take(EXTRA)))

    private fun start(items: List<Item>) {
        session = Session(items)
        showCurrent()
        open(Screen.Study)
    }

    private fun showCurrent() {
        progress = session.done to session.done + session.left
        showing =
            when (val item = session.current) {
                null -> null
                is Question -> Showing.Ask(item, item.choices.shuffled(), knew = if (saved.choicesOnly) true else null)
                is MathItem -> {
                    val problem = item.problem()
                    Showing.Work(item, problem, if (saved.choicesOnly) problem.asChoices().shuffled() else null)
                }
                is OwnCard -> Showing.Card(item)
            }
    }

    fun recalled(knew: Boolean) {
        val now = showing as? Showing.Ask ?: return
        showing = now.copy(knew = knew)
    }

    /** Better than a guess: a lucky one would keep the question away for too long. */
    fun dontKnow() = pick(DONT_KNOW)

    fun pick(choice: Int) {
        val now = showing as? Showing.Ask ?: return
        if (now.picked != null) return
        val answered = now.copy(picked = choice)
        showing = answered
        grade(now.item, if (!answered.right) Grade.Missed else if (now.knew == true) Grade.Knew else Grade.Unsure)
    }

    /** With null, the user asked to see how it's done. */
    fun solve(typed: String?) {
        val now = showing as? Showing.Work ?: return
        if (now.solved) return
        finish(now.copy(typed = typed ?: ""))
    }

    fun pickSolution(choice: Int) {
        val now = showing as? Showing.Work ?: return
        if (!now.solved) finish(now.copy(picked = choice))
    }

    private fun finish(solved: Showing.Work) {
        showing = solved
        grade(solved.item, if (solved.right) Grade.Knew else Grade.Missed)
    }

    fun turnCard() {
        val now = showing as? Showing.Card ?: return
        showing = now.copy(turned = true)
    }

    fun gradeCard(grade: Grade) {
        val now = showing as? Showing.Card ?: return
        if (!now.turned) return
        grade(now.item, grade)
        next(grade != Grade.Missed)
    }

    fun next() {
        when (val now = showing) {
            is Showing.Ask -> if (now.picked != null) next(now.right)
            is Showing.Work -> if (now.solved) next(now.right)
            else -> Unit
        }
    }

    private fun next(right: Boolean) {
        session.answered(right)
        showCurrent()
    }

    private fun grade(item: Item, grade: Grade) = change { graded(item.id, grade) }

    private fun Saved.graded(id: String, grade: Grade) =
        copy(memories = memories + (id to Scheduler.review(memories[id], grade, id, today, testDay)))

    // Mock exam

    fun openExam() {
        if (saved.exam == null) change { copy(exam = Exam.create(questions, MathProblems.all, cert, cert.outline(place))) }
        open(Screen.Exam)
    }

    fun answerExam(choice: Int) = change { copy(exam = exam?.pick(choice)) }

    fun goInExam(to: Int) = change { copy(exam = exam?.go(to)) }

    var finished by mutableStateOf<Exam?>(null)
        private set

    fun finishExam() {
        val exam = saved.exam ?: return
        finished = exam
        change {
            val byArea = exam.questions.groupBy { it.area }.mapValues { (_, all) -> all.count { it.right } }
            // What was missed goes into the review schedule. Lucky guesses are possible, so a right answer counts as unsure.
            exam.questions.filter { it.picked != null }
                .fold(this) { saved, q -> saved.graded(q.id, if (q.right) Grade.Unsure else Grade.Missed) }
                .copy(exam = null, results = results + ExamResult(today, exam.score, exam.questions.size, byArea, exam.cert))
        }
        back()
        open(Screen.ExamResult)
    }

    fun dropExam() {
        change { copy(exam = null) }
        back()
    }

    // Settings, cards and flags

    fun setTestDay(day: Long?) =
        change { copy(testDay = day, memories = memories.mapValues { (id, memory) -> Scheduler.replan(memory, id, today, day) }) }

    fun saveCard(id: String?, front: String, back: String, area: Area) =
        change {
            val card = OwnCard(id ?: "own-${UUID.randomUUID()}", front.trim(), back.trim(), area)
            copy(cards = if (id == null) cards + card else cards.map { if (it.id == id) card else it })
        }

    fun deleteCard(id: String) = change { copy(cards = cards.filter { it.id != id }, memories = memories - id, flagged = flagged - id) }

    fun toggleFlag(id: String) = change { copy(flagged = if (id in flagged) flagged - id else flagged + id) }

    fun flaggedText(): String =
        questions.filter { it.id in saved.flagged }.joinToString("\n\n") { q ->
            "${q.stem}\nAnswer: ${q.answer.text}\n${q.answer.why}\nSource: ${q.reference?.text ?: "none"}"
        }

    /** How much of an area would be remembered today, counting what hasn't been seen as nothing. */
    fun remembered(area: Area): Float {
        val all = items.filter { it.area == area }
        return (all.sumOf { item -> saved.memories[item.id]?.let { Scheduler.recall(it, today) } ?: 0.0 } / all.size.coerceAtLeast(1)).toFloat()
    }

    private companion object {
        const val EXTRA = 15
        const val MATH = 10
        const val DONT_KNOW = -1
    }
}
