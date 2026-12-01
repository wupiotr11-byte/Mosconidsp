@file:OptIn(ExperimentalFoundationApi::class)

package pl.mosconidsp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.DspState
import pl.mosconidsp.dsp.NUM_INPUTS
import pl.mosconidsp.dsp.NUM_OUTPUTS
import pl.mosconidsp.dsp.RouteCell
import kotlin.math.roundToInt

private val CELL = 34.dp

@Composable
fun RoutingScreen(state: DspState, dispatch: Dispatch) {
    var selOut by rememberSaveable { mutableStateOf(0) }
    var selIn by rememberSaveable { mutableStateOf(0) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard("Macierz routingu 8 → 12") {
            Text(
                "Dotknij komórki, aby włączyć/wyłączyć. Przytrzymaj, aby wybrać i ustawić poziom.",
                style = MaterialTheme.typography.bodySmall,
            )
            Row {
                Spacer(Modifier.width(CELL))
                for (i in 0 until NUM_INPUTS) {
                    Text(
                        "I${i + 1}",
                        Modifier.width(CELL),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                    )
                }
            }
            for (o in 0 until NUM_OUTPUTS) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("O${o + 1}", Modifier.width(CELL), fontSize = 11.sp)
                    for (i in 0 until NUM_INPUTS) {
                        val cell = state.routing[o][i]
                        Cell(
                            cell = cell,
                            selected = o == selOut && i == selIn,
                            onTap = { dispatch(DspCommand.Route(o, i, cell.copy(enabled = !cell.enabled))) },
                            onLong = { selOut = o; selIn = i },
                        )
                    }
                }
            }
        }

        val sel = state.routing[selOut][selIn]
        SectionCard("IN ${selIn + 1} → OUT ${selOut + 1}") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = sel.enabled,
                    onCheckedChange = { dispatch(DspCommand.Route(selOut, selIn, sel.copy(enabled = it))) },
                )
                Spacer(Modifier.width(8.dp))
                Text(if (sel.enabled) "Aktywne" else "Nieaktywne")
            }
            ParamSlider(
                label = "Poziom",
                valueText = "%+.1f dB".format(sel.gainDb),
                value = sel.gainDb,
                range = -24f..12f,
                onChange = {
                    dispatch(DspCommand.Route(selOut, selIn, sel.copy(gainDb = (it * 2).roundToInt() / 2f)))
                },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                for (o in 0 until NUM_OUTPUTS) for (i in 0 until NUM_INPUTS) {
                    dispatch(DspCommand.Route(o, i, RouteCell()))
                }
            }) { Text("Wyczyść") }
            OutlinedButton(onClick = {
                for (o in 0 until NUM_OUTPUTS) for (i in 0 until NUM_INPUTS) {
                    dispatch(DspCommand.Route(o, i, RouteCell(enabled = o == i)))
                }
            }) { Text("1:1 (IN n → OUT n)") }
        }

        SectionCard("Wejścia") {
            for (i in 0 until NUM_INPUTS) {
                val inp = state.inputs[i]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("IN ${i + 1}", Modifier.width(48.dp), fontSize = 12.sp)
                    Slider(
                        value = inp.gainDb.coerceIn(-24f, 12f),
                        onValueChange = {
                            dispatch(DspCommand.InputGain(i, (it * 2).roundToInt() / 2f))
                        },
                        valueRange = -24f..12f,
                        modifier = Modifier.weight(1f),
                    )
                    Text("%+.1f".format(inp.gainDb), Modifier.width(48.dp), fontSize = 12.sp)
                    FilterChip(
                        selected = inp.mute,
                        onClick = { dispatch(DspCommand.InputMute(i, !inp.mute)) },
                        label = { Text("M") },
                    )
                }
            }
        }
    }
}

@Composable
private fun Cell(cell: RouteCell, selected: Boolean, onTap: () -> Unit, onLong: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier
            .size(CELL)
            .padding(2.dp)
            .clip(shape)
            .background(
                if (cell.enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .then(
                if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.tertiary, shape)
                else Modifier
            )
            .combinedClickable(onClick = onTap, onLongClick = onLong),
        contentAlignment = Alignment.Center,
    ) {
        if (cell.enabled && cell.gainDb != 0f) {
            Text(
                "%.0f".format(cell.gainDb),
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
