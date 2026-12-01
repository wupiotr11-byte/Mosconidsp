package pl.mosconidsp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.DspState
import pl.mosconidsp.dsp.EqBand
import pl.mosconidsp.dsp.FilterType
import pl.mosconidsp.dsp.defaultEq
import pl.mosconidsp.dsp.eqMagnitudeDb
import pl.mosconidsp.dsp.freqToPos
import pl.mosconidsp.dsp.posToFreq
import pl.mosconidsp.dsp.posToQ
import pl.mosconidsp.dsp.qToPos
import kotlin.math.roundToInt

@Composable
fun EqScreen(state: DspState, selOut: Int, onSelOut: (Int) -> Unit, dispatch: Dispatch) {
    val bands = state.outputs[selOut].eq

    LazyColumn(
        Modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { OutputChips(selOut, onSelOut) }
        item {
            SectionCard("Korektor – OUT ${selOut + 1}") {
                EqGraph(bands, Modifier.fillMaxWidth().height(160.dp))
                OutlinedButton(onClick = {
                    defaultEq().forEachIndexed { i, b -> dispatch(DspCommand.OutEq(selOut, i, b)) }
                }) { Text("Resetuj EQ") }
            }
        }
        itemsIndexed(bands) { index, band ->
            BandCard(index, band) { dispatch(DspCommand.OutEq(selOut, index, it)) }
        }
        item { androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun BandCard(index: Int, band: EqBand, onChange: (EqBand) -> Unit) {
    SectionCard("Pasmo ${index + 1}") {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterType.entries.forEach { t ->
                FilterChip(
                    selected = band.type == t,
                    onClick = { onChange(band.copy(type = t)) },
                    label = {
                        Text(
                            when (t) {
                                FilterType.PEAK -> "Peak"
                                FilterType.LOW_SHELF -> "Low shelf"
                                FilterType.HIGH_SHELF -> "High shelf"
                            }
                        )
                    },
                )
            }
        }
        FreqSlider("Częstotliwość", band.freqHz) { onChange(band.copy(freqHz = it)) }
        ParamSlider(
            label = "Wzmocnienie",
            valueText = "%+.1f dB".format(band.gainDb),
            value = band.gainDb,
            range = -15f..15f,
            onChange = { onChange(band.copy(gainDb = (it * 2).roundToInt() / 2f)) },
        )
        ParamSlider(
            label = "Q",
            valueText = "%.2f".format(band.q),
            value = qToPos(band.q),
            range = 0f..1f,
            onChange = { onChange(band.copy(q = (posToQ(it) * 100f).roundToInt() / 100f)) },
        )
    }
}

@Composable
private fun EqGraph(bands: List<EqBand>, modifier: Modifier) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    val line = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val dbMax = 15f
        fun y(db: Float) = h / 2f - db / dbMax * h / 2f

        for (db in -12..12 step 6) {
            drawLine(
                grid,
                Offset(0f, y(db.toFloat())),
                Offset(w, y(db.toFloat())),
                strokeWidth = if (db == 0) 3f else 1f,
            )
        }
        for (f in listOf(100f, 1000f, 10000f)) {
            val x = freqToPos(f) * w
            drawLine(grid, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
        }

        val path = Path()
        val n = 200
        for (i in 0..n) {
            val p = i / n.toFloat()
            val db = eqMagnitudeDb(bands, posToFreq(p).toDouble()).toFloat().coerceIn(-dbMax, dbMax)
            val x = p * w
            if (i == 0) path.moveTo(x, y(db)) else path.lineTo(x, y(db))
        }
        drawPath(path, line, style = Stroke(width = 4f))
    }
}
