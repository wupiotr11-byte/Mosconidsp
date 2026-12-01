package pl.mosconidsp.bt

/**
 * Ostatnia linia obrony przed wysłaniem czegokolwiek do prawdziwego DSP.
 * Gdy zapis jest wyłączony, [send] nie wywołuje [sink] (czyli nie dotyka Bluetooth) i zwraca false.
 */
class WriteGuard(private val liveWritesEnabled: Boolean) {
    suspend fun send(data: ByteArray, sink: suspend (ByteArray) -> Unit): Boolean {
        if (!liveWritesEnabled) return false
        sink(data)
        return true
    }
}
