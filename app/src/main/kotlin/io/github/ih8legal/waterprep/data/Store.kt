package io.github.ih8legal.waterprep.data

import io.github.ih8legal.waterprep.study.Cert
import io.github.ih8legal.waterprep.study.Exam
import io.github.ih8legal.waterprep.study.ExamResult
import io.github.ih8legal.waterprep.study.Memory
import io.github.ih8legal.waterprep.study.OwnCard
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Everything that the app saves. New fields need a default, so older files can still be read. */
@Serializable
data class Saved(
    val testDay: Long? = null,
    val memories: Map<String, Memory> = emptyMap(),
    val cards: List<OwnCard> = emptyList(),
    val flagged: Set<String> = emptySet(),
    val exam: Exam? = null,
    val results: List<ExamResult> = emptyList(),
    /** Minutes after midnight, or null without a daily reminder. */
    val reminder: Int? = null,
    /** Shows the choices right away, for math too. */
    val choicesOnly: Boolean = false,
    /** The code of the state where the test is taken, "" for elsewhere, or null if it wasn't asked yet. */
    val state: String? = null,
    /** The exam that is studied for. What is known stays known when it changes. */
    val cert: Cert = Cert.WDM1,
)

/** Keeps [Saved] in one JSON file, with the previous version beside it in case the newest can't be read. */
class Store(private val folder: File) {
    private val file = File(folder, "progress.json")
    private val previous = File(folder, "progress.previous.json")
    private val json = Json { ignoreUnknownKeys = true }

    fun load(): Saved = read(file) ?: read(previous) ?: Saved()

    @Synchronized
    fun save(saved: Saved) {
        folder.mkdirs()
        val fresh = File(folder, "progress.new.json")
        fresh.writeText(json.encodeToString(Saved.serializer(), saved))
        // Only a file that can be read is worth keeping as the spare one.
        if (read(file) != null) file.renameTo(previous)
        check(fresh.renameTo(file)) { "Can't save progress" }
    }

    private fun read(from: File): Saved? =
        runCatching { json.decodeFromString(Saved.serializer(), from.readText()) }.getOrNull()
}
