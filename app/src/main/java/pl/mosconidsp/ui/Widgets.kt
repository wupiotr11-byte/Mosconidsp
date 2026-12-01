package pl.mosconidsp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.mosconidsp.bt.LinkState
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.NUM_OUTPUTS
import pl.mosconidsp.dsp.formatFreq
import pl.mosconidsp.dsp.freqToPos
import pl.mosconidsp.dsp.posToFreq

typealias Dispatch = (DspCommand) -> Unit

@Composable
fun SectionCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (title != null) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            content()
        }
    }
}

@Composable
fun ParamSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                valueText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range)
    }
}

@Composable
fun FreqSlider(label: String, freq: Float, onChange: (Float) -> Unit) {
    ParamSlider(
        label = label,
        valueText = formatFreq(freq),
        value = freqToPos(freq),
        range = 0f..1f,
        onChange = { onChange(posToFreq(it)) },
    )
}

@Composable
fun OutputChips(selected: Int, onSelect: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items((0 until NUM_OUTPUTS).toList()) { i ->
            FilterChip(
                selected = selected == i,
                onClick = { onSelect(i) },
                label = { Text("OUT ${i + 1}") },
            )
        }
    }
}

fun statusText(link: LinkState): String = when (link) {
    is LinkState.Connected -> "● ${link.name}"
    LinkState.Connecting -> "● łączenie…"
    LinkState.Disconnected -> "○ rozłączono"
    is LinkState.Error -> "○ błąd"
}

fun statusColor(link: LinkState): Color = when (link) {
    is LinkState.Connected -> Color(0xFF66BB6A)
    LinkState.Connecting -> Color(0xFFFFB74D)
    else -> Color(0xFF9E9E9E)
}
