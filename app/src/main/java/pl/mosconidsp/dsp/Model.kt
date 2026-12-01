package pl.mosconidsp.dsp

import kotlinx.serialization.Serializable

/** Mosconi Aerospace 8to12: 8 wejść → 12 wyjść. */
const val NUM_INPUTS = 8
const val NUM_OUTPUTS = 12
const val NUM_EQ_BANDS = 10
const val MAX_DELAY_MS = 30f
const val DEVICE_SLOTS = 6

val XOVER_SLOPES = listOf(6, 12, 18, 24, 36, 48)
val LR_SLOPES = listOf(12, 24, 48)
val DEFAULT_EQ_FREQS = listOf(31f, 63f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)

@Serializable
enum class FilterType { PEAK, LOW_SHELF, HIGH_SHELF }

@Serializable
enum class XoverFamily { BUTTERWORTH, LINKWITZ_RILEY, BESSEL }

@Serializable
data class Crossover(
    val enabled: Boolean = false,
    val family: XoverFamily = XoverFamily.LINKWITZ_RILEY,
    val slopeDbOct: Int = 24,
    val freqHz: Float = 80f,
)

@Serializable
data class EqBand(
    val freqHz: Float,
    val gainDb: Float = 0f,
    val q: Float = 1.4f,
    val type: FilterType = FilterType.PEAK,
)

/** Jedna komórka macierzy routingu (wyjście × wejście). */
@Serializable
data class RouteCell(
    val enabled: Boolean = false,
    val gainDb: Float = 0f,
)

@Serializable
data class InputChannel(
    val name: String,
    val gainDb: Float = 0f,
    val mute: Boolean = false,
)

@Serializable
data class OutputChannel(
    val name: String,
    val gainDb: Float = 0f,
    val mute: Boolean = false,
    val invert: Boolean = false,
    val delayMs: Float = 0f,
    val highPass: Crossover = Crossover(freqHz = 80f),
    val lowPass: Crossover = Crossover(freqHz = 5000f),
    val eq: List<EqBand> = defaultEq(),
)

@Serializable
data class DspState(
    val inputs: List<InputChannel> = List(NUM_INPUTS) { InputChannel("IN ${it + 1}") },
    val outputs: List<OutputChannel> = List(NUM_OUTPUTS) { OutputChannel("OUT ${it + 1}") },
    /** routing[wyjście][wejście] */
    val routing: List<List<RouteCell>> = List(NUM_OUTPUTS) { List(NUM_INPUTS) { RouteCell() } },
)

fun defaultEq(): List<EqBand> = DEFAULT_EQ_FREQS.map { EqBand(freqHz = it) }
