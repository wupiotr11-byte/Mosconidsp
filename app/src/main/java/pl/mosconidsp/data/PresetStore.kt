package pl.mosconidsp.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pl.mosconidsp.dsp.DspState
import java.io.File

/** Presety zapisywane lokalnie jako pliki JSON w pamięci aplikacji. */
class PresetStore(private val dir: File) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    init {
        dir.mkdirs()
    }

    fun list(): List<String> =
        dir.listFiles { f -> f.extension == "json" }
            ?.map { it.nameWithoutExtension }
            ?.sortedBy { it.lowercase() }
            ?: emptyList()

    fun save(name: String, state: DspState) {
        file(name).writeText(json.encodeToString(state))
    }

    fun load(name: String): DspState? =
        runCatching { json.decodeFromString<DspState>(file(name).readText()) }.getOrNull()

    fun delete(name: String) {
        file(name).delete()
    }

    private fun file(name: String): File {
        val safe = name.trim().replace(Regex("[^\\p{L}\\p{N} _.-]"), "_").ifBlank { "preset" }
        return File(dir, "$safe.json")
    }
}
