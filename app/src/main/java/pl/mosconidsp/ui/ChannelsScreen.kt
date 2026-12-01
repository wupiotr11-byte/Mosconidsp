package pl.mosconidsp.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.mosconidsp.dsp.Crossover
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.DspState
import pl.mosconidsp.dsp.LR_SLOPES
import pl.mosconidsp.dsp.MAX_DELAY_MS
import pl.mosconidsp.dsp.XOVER_SLOPES
import pl.mosconidsp.dsp.XoverFamily
import kotlin.math.roundToInt

@Composable
fun ChannelsScreen(state: DspState, selOut: Int, onSelOut: (Int) -> Unit, dispatch: Dispatch) {
    val ch = state.outputs[selOut]

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutputChips(selOut, onSelOut)

        SectionCard("Wyjście ${selOut + 1}") {
            ParamSlider(
                label = "Poziom",
                valueText = "%+.1f dB".format(ch.gainDb),
                value = ch.gainDb,
                range = -40f..12f,
                onChange = { dispatch(DspCommand.OutGain(selOut, (it * 2).roundToInt() / 2f)) },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(ch.mute, { dispatch(DspCommand.OutMute(selOut, it)) })
                Spacer(Modifier.width(8.dp))
                Text("Mute")
                Spacer(Modifier.width(24.dp))
                Switch(ch.invert, { dispatch(DspCommand.OutInvert(selOut, it)) })
                Spacer(Modifier.width(8.dp))
                Text("Odwrócenie fazy (180°)")
            }
        }

        SectionCard("Opóźnienie") {
            ParamSlider(
                label = "Czas",
                valueText = "%.2f ms  (≈ %.0f cm)".format(ch.delayMs, ch.delayMs * 34.3f),
                value = ch.delayMs,
                range = 0f..MAX_DELAY_MS,
                onChange = { dispatch(DspCommand.OutDelay(selOut, (it * 100f).roundToInt() / 100f)) },
            )
        }

        CrossoverCard("Zwrotnica górnoprzepustowa (HP)", ch.highPass) {
            dispatch(DspCommand.OutCrossover(selOut, true, it))
        }
        CrossoverCard("Zwrotnica dolnoprzepustowa (LP)", ch.lowPass) {
            dispatch(DspCommand.OutCrossover(selOut, false, it))
        }
    }
}

@Composable
private fun CrossoverCard(title: String, xo: Crossover, onChange: (Crossover) -> Unit) {
    val slopes = if (xo.family == XoverFamily.LINKWITZ_RILEY) LR_SLOPES else XOVER_SLOPES

    SectionCard(title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(xo.enabled, { onChange(xo.copy(enabled = it)) })
            Spacer(Modifier.width(8.dp))
            Text(if (xo.enabled) "Włączona" else "Wyłączona")
        }

        Text("Rodzaj", style = MaterialTheme.typography.labelMedium)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            XoverFamily.entries.forEach { fam ->
                FilterChip(
                    selected = xo.family == fam,
                    onClick = {
                        val allowed = if (fam == XoverFamily.LINKWITZ_RILEY) LR_SLOPES else XOVER_SLOPES
                        val slope = if (xo.slopeDbOct in allowed) xo.slopeDbOct else 24
                        onChange(xo.copy(family = fam, slopeDbOct = slope))
                    },
                    label = {
                        Text(
                            when (fam) {
                                XoverFamily.BUTTERWORTH -> "Butterworth"
                                XoverFamily.LINKWITZ_RILEY -> "Linkwitz-Riley"
                                XoverFamily.BESSEL -> "Bessel"
                            }
                        )
                    },
                )
            }
        }

        Text("Nachylenie", style = MaterialTheme.typography.labelMedium)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slopes.forEach { s ->
                FilterChip(
                    selected = xo.slopeDbOct == s,
                    onClick = { onChange(xo.copy(slopeDbOct = s)) },
                    label = { Text("$s dB/okt") },
                )
            }
        }

        FreqSlider("Częstotliwość", xo.freqHz) { onChange(xo.copy(freqHz = it)) }
    }
}
