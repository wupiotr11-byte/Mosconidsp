package pl.mosconidsp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.mosconidsp.DspViewModel
import pl.mosconidsp.dsp.DEVICE_SLOTS
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.DspState

@Composable
fun PresetsScreen(vm: DspViewModel) {
    val presets by vm.presets.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard("Zapisz bieżące ustawienia") {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nazwa presetu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { vm.savePreset(name); name = "" },
                enabled = name.isNotBlank(),
            ) { Text("Zapisz") }
        }

        SectionCard("Presety w telefonie") {
            if (presets.isEmpty()) {
                Text("Brak zapisanych presetów.", style = MaterialTheme.typography.bodySmall)
            }
            presets.forEach { p ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(p, Modifier.weight(1f))
                    TextButton(onClick = { vm.loadPreset(p) }) { Text("Wczytaj") }
                    TextButton(onClick = { vm.deletePreset(p) }) { Text("Usuń") }
                }
            }
            Text(
                "Wczytanie presetu zmienia ustawienia w aplikacji i wysyła je do DSP (jeśli połączono).",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SectionCard("Pamięć DSP (eksperymentalne)") {
            Text(
                "Sloty w urządzeniu – liczba i sposób obsługi zależą od protokołu Mosconi (do potwierdzenia).",
                style = MaterialTheme.typography.bodySmall,
            )
            for (slot in 1..DEVICE_SLOTS) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Slot $slot", Modifier.weight(1f))
                    OutlinedButton(onClick = { vm.dispatch(DspCommand.StoreSlot(slot)) }) {
                        Text("Zapisz")
                    }
                    OutlinedButton(onClick = { vm.dispatch(DspCommand.RecallSlot(slot)) }) {
                        Text("Wczytaj")
                    }
                }
            }
        }

        OutlinedButton(onClick = { vm.loadState(DspState()) }) {
            Text("Przywróć ustawienia domyślne")
        }
    }
}
