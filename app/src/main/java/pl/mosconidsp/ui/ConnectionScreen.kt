package pl.mosconidsp.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.mosconidsp.DspViewModel
import pl.mosconidsp.bt.LinkState

private fun hasBtPermission(ctx: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        (
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.BLUETOOTH_SCAN) ==
                PackageManager.PERMISSION_GRANTED
        )

@Composable
fun ConnectionScreen(vm: DspViewModel) {
    val ctx = LocalContext.current
    val link by vm.link.collectAsStateWithLifecycle()
    val log by vm.log.collectAsStateWithLifecycle()

    var granted by remember { mutableStateOf(hasBtPermission(ctx)) }
    var devices by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        granted = hasBtPermission(ctx)
    }
    LaunchedEffect(granted) {
        devices = if (granted) vm.bondedDevices() else emptyList()
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard("Stan połączenia") {
            Text(statusText(link), color = statusColor(link))
            if (link is LinkState.Error) {
                Text(
                    (link as LinkState.Error).message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = vm::disconnect) { Text("Rozłącz") }
                Button(onClick = vm::pushAll, enabled = link is LinkState.Connected) {
                    // Do prawdziwego DSP zapis jest zablokowany (SafetyConfig); działa tylko w demo.
                    Text("Wyślij całość do DSP")
                }
            }
        }

        SectionCard("Sparowane urządzenia") {
            Text(
                "Najpierw sparuj DSP w ustawieniach Bluetooth telefonu, potem wybierz je tutaj.",
                style = MaterialTheme.typography.bodySmall,
            )
            if (!granted) {
                Button(
                    onClick = {
                        launcher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN,
                            ),
                        )
                    },
                ) {
                    Text("Zezwól na Bluetooth")
                }
            } else {
                TextButton(onClick = { devices = vm.bondedDevices() }) { Text("Odśwież listę") }
                if (devices.isEmpty()) {
                    Text("Brak sparowanych urządzeń.", style = MaterialTheme.typography.bodySmall)
                }
                devices.forEach { (name, address) ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(name)
                            Text(address, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = { vm.connect(address) }) { Text("Połącz") }
                    }
                }
            }
            OutlinedButton(onClick = vm::connectDemo) { Text("Tryb demo (bez urządzenia)") }
        }

        SectionCard("Uwaga o protokole") {
            Text(
                "ZAPIS DO PRAWDZIWEGO DSP JEST ZABLOKOWANY. Protokół Mosconi 8to12 nie jest " +
                    "potwierdzony, a aplikacja używa tymczasowych, wymyślonych ramek " +
                    "(PlaceholderProtocol), które mogłyby zepsuć ustawienia urządzenia. Zmiany " +
                    "działają tylko lokalnie i w trybie demo. Dziennik poniżej pokazuje, kiedy " +
                    "wysyłanie zostało zablokowane.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SectionCard("Dziennik ramek") {
            TextButton(onClick = vm::clearLog) { Text("Wyczyść") }
            Text(
                log.takeLast(40).joinToString("\n").ifEmpty { "(pusto)" },
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
            )
        }
    }
}
