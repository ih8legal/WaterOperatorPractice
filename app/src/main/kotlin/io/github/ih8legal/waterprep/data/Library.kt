package io.github.ih8legal.waterprep.data

import android.content.Context
import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.Item
import io.github.ih8legal.waterprep.study.Question
import io.github.ih8legal.waterprep.study.QuestionFile
import java.io.File

/** Where the app's questions and progress are, for its screens and for the reminder. */
object Library {
    fun questions(context: Context): List<Question> =
        Area.entries.flatMap { area ->
            QuestionFile.parse(area, context.assets.open("questions/${area.file}.txt").bufferedReader().use { it.readText() })
        }

    /** What daily reviews are made of. Math is practiced apart, as the exam comes with a formula sheet. */
    fun daily(questions: List<Question>, saved: Saved): List<Item> =
        questions.filter { saved.cert.asks(it) && (it.onlyIn == null || it.onlyIn == saved.state || !saved.cert.national) } +
            saved.cards.filter { it.area in saved.cert.areas }

    fun store(context: Context) = Store(File(context.filesDir, "study"))
}
