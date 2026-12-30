package io.github.ih8legal.waterprep.data

import io.github.ih8legal.waterprep.study.Area
import io.github.ih8legal.waterprep.study.Exam
import io.github.ih8legal.waterprep.study.ExamResult
import io.github.ih8legal.waterprep.study.Item
import io.github.ih8legal.waterprep.study.Memory
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A card that the user wrote. */
@Serializable
data class OwnCard(override val id: String, val front: String, val back: String, override val area: Area) : Item {
    override val topic get() = "My cards"
}

/** Everything that the app saves. New fields need a default, so older files can still be read. */
@Serializable
data class Saved(
    val testDay: Long? = null,
    val memories: Map<String, Memory> = emptyMap(),
    val cards: List<OwnCard> = emptyList(),
    val flagged: Set<String> = emptySet(),
    val exam: Exam? = null,
    val results: List<ExamResult> = emptyList(),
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
