package pl.mosconidsp.dsp

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/**
 * Kodowanie komend do ramek bajtowych wysyłanych przez Bluetooth.
 *
 * UWAGA: protokół Mosconi 8to12 nie jest publicznie udokumentowany.
 * [PlaceholderProtocol] to tymczasowy format własny, służący do działania UI i testów
 * (tryb demo + dziennik ramek). Aby sterować prawdziwym urządzeniem, zaimplementuj
 * [DspProtocol] zgodnie z faktycznym protokołem (np. na podstawie zrzutu ruchu
 * oficjalnej aplikacji) i podmień instancję w DspViewModel.
 */
interface DspProtocol {
    fun encode(cmd: DspCommand): List<ByteArray>
    fun encodeAll(state: DspState): List<ByteArray> = state.toCommands().flatMap { encode(it) }
}

class PlaceholderProtocol : DspProtocol {

    // Ramka: 55 AA | id | len | payload... | xor(id..payload)
    private fun frame(id: Int, build: ByteBuffer.() -> Unit): ByteArray {
        val body = ByteBuffer.allocate(32).order(ByteOrder.BIG_ENDIAN)
        body.build()
        val len = body.position()
        val out = ByteArray(5 + len)
        out[0] = 0x55
        out[1] = 0xAA.toByte()
        out[2] = id.toByte()
        out[3] = len.toByte()
        body.flip()
        body.get(out, 4, len)
        var x = 0
        for (i in 2 until 4 + len) x = x xor (out[i].toInt() and 0xFF)
        out[4 + len] = x.toByte()
        return out
    }

    private fun ByteBuffer.putDb(v: Float) {
        putShort((v * 10f).roundToInt().toShort())
    }

    private fun ByteBuffer.putBool(v: Boolean) {
        put((if (v) 1 else 0).toByte())
    }

    private fun ByteBuffer.putXo(xo: Crossover) {
        putBool(xo.enabled)
        put(xo.family.ordinal.toByte())
        put((xo.slopeDbOct / 6).toByte())
        putShort(xo.freqHz.roundToInt().toShort())
    }

    override fun encode(cmd: DspCommand): List<ByteArray> = listOf(
        when (cmd) {
            is DspCommand.InputGain -> frame(0x10) { put(cmd.ch.toByte()); putDb(cmd.db) }
            is DspCommand.InputMute -> frame(0x11) { put(cmd.ch.toByte()); putBool(cmd.mute) }
            is DspCommand.Route -> frame(0x20) {
                put(cmd.out.toByte())
                put(cmd.input.toByte())
                putBool(cmd.cell.enabled)
                putDb(cmd.cell.gainDb)
            }
            is DspCommand.OutGain -> frame(0x30) { put(cmd.ch.toByte()); putDb(cmd.db) }
            is DspCommand.OutMute -> frame(0x31) { put(cmd.ch.toByte()); putBool(cmd.mute) }
            is DspCommand.OutInvert -> frame(0x32) { put(cmd.ch.toByte()); putBool(cmd.invert) }
            is DspCommand.OutDelay -> frame(0x33) {
                put(cmd.ch.toByte())
                putShort((cmd.ms * 100f).roundToInt().toShort()) // 0,01 ms
            }
            is DspCommand.OutCrossover -> frame(0x40) {
                put(cmd.ch.toByte())
                putBool(cmd.high)
                putXo(cmd.xo)
            }
            is DspCommand.OutEq -> frame(0x50) {
                put(cmd.ch.toByte())
                put(cmd.index.toByte())
                put(cmd.band.type.ordinal.toByte())
                putShort(cmd.band.freqHz.roundToInt().toShort())
                putDb(cmd.band.gainDb)
                putShort((cmd.band.q * 100f).roundToInt().toShort())
            }
            is DspCommand.StoreSlot -> frame(0x60) { put(cmd.slot.toByte()) }
            is DspCommand.RecallSlot -> frame(0x61) { put(cmd.slot.toByte()) }
        }
    )
}
