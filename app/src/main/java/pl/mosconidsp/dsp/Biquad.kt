package pl.mosconidsp.dsp

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Suma odpowiedzi amplitudowej pasm EQ (dB) przy częstotliwości [f] — do wykresu. */
fun eqMagnitudeDb(bands: List<EqBand>, f: Double, fs: Double = 48000.0): Double {
    var total = 0.0
    for (b in bands) {
        if (abs(b.gainDb) < 0.01f) continue
        total += bandMagnitudeDb(b, f, fs)
    }
    return total
}

private fun bandMagnitudeDb(band: EqBand, f: Double, fs: Double): Double {
    val a = 10.0.pow(band.gainDb / 40.0)
    val w0 = 2.0 * PI * band.freqHz / fs
    val cosw = cos(w0)
    val sinw = sin(w0)
    val alpha = sinw / (2.0 * band.q)
    val sq = 2.0 * sqrt(a) * alpha

    var b0 = 0.0
    var b1 = 0.0
    var b2 = 0.0
    var a0 = 1.0
    var a1 = 0.0
    var a2 = 0.0
    when (band.type) {
        FilterType.PEAK -> {
            b0 = 1 + alpha * a; b1 = -2 * cosw; b2 = 1 - alpha * a
            a0 = 1 + alpha / a; a1 = -2 * cosw; a2 = 1 - alpha / a
        }
        FilterType.LOW_SHELF -> {
            b0 = a * ((a + 1) - (a - 1) * cosw + sq)
            b1 = 2 * a * ((a - 1) - (a + 1) * cosw)
            b2 = a * ((a + 1) - (a - 1) * cosw - sq)
            a0 = (a + 1) + (a - 1) * cosw + sq
            a1 = -2 * ((a - 1) + (a + 1) * cosw)
            a2 = (a + 1) + (a - 1) * cosw - sq
        }
        FilterType.HIGH_SHELF -> {
            b0 = a * ((a + 1) + (a - 1) * cosw + sq)
            b1 = -2 * a * ((a - 1) + (a + 1) * cosw)
            b2 = a * ((a + 1) + (a - 1) * cosw - sq)
            a0 = (a + 1) - (a - 1) * cosw + sq
            a1 = 2 * ((a - 1) - (a + 1) * cosw)
            a2 = (a + 1) - (a - 1) * cosw - sq
        }
    }

    val w = 2.0 * PI * f / fs
    val cw = cos(w)
    val sw = sin(w)
    val c2 = cos(2 * w)
    val s2 = sin(2 * w)
    val numRe = b0 + b1 * cw + b2 * c2
    val numIm = -(b1 * sw + b2 * s2)
    val denRe = a0 + a1 * cw + a2 * c2
    val denIm = -(a1 * sw + a2 * s2)
    val mag2 = (numRe * numRe + numIm * numIm) / (denRe * denRe + denIm * denIm)
    return 10.0 * log10(mag2)
}

// ---- mapowanie logarytmiczne dla suwaków (20 Hz – 20 kHz oraz Q 0,3 – 10) ----

fun freqToPos(f: Float): Float = (ln(f / 20f) / ln(1000f)).coerceIn(0f, 1f)

fun posToFreq(p: Float): Float = (20f * 1000f.pow(p.coerceIn(0f, 1f))).roundToInt().toFloat()

fun qToPos(q: Float): Float = (ln(q / 0.3f) / ln(10f / 0.3f)).coerceIn(0f, 1f)

fun posToQ(p: Float): Float = 0.3f * (10f / 0.3f).pow(p.coerceIn(0f, 1f))

fun formatFreq(f: Float): String =
    if (f >= 1000f) "%.2f kHz".format(f / 1000f) else "${f.roundToInt()} Hz"
