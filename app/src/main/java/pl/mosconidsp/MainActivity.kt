package pl.mosconidsp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.mosconidsp.ui.ChannelsScreen
import pl.mosconidsp.ui.ConnectionScreen
import pl.mosconidsp.ui.EqScreen
import pl.mosconidsp.ui.MosconiTheme
import pl.mosconidsp.ui.PresetsScreen
import pl.mosconidsp.ui.RoutingScreen
import pl.mosconidsp.ui.statusColor
import pl.mosconidsp.ui.statusText

class MainActivity : ComponentActivity() {
    private val vm: DspViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MosconiTheme { AppRoot(vm) }
        }
    }
}

private data class Tab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("Połączenie", Icons.Default.Bluetooth),
    Tab("Routing", Icons.Default.Shuffle),
    Tab("EQ", Icons.Default.GraphicEq),
    Tab("Kanały", Icons.Default.Tune),
    Tab("Presety", Icons.Default.Save),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: DspViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val link by vm.link.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selOut by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mosconi 8to12") },
                actions = {
                    Text(
                        statusText(link),
                        color = statusColor(link),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(end = 16.dp),
                    )
                },
            )
        },
        bottomBar = {
            NavigationBar {
                TABS.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label, fontSize = 10.sp, maxLines = 1) },
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (tab) {
                0 -> ConnectionScreen(vm)
                1 -> RoutingScreen(state, vm::dispatch)
                2 -> EqScreen(state, selOut, { selOut = it }, vm::dispatch)
                3 -> ChannelsScreen(state, selOut, { selOut = it }, vm::dispatch)
                else -> PresetsScreen(vm)
            }
        }
    }
}
