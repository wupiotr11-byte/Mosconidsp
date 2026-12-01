package pl.mosconidsp

import android.annotation.SuppressLint
import android.app.Application
import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.mosconidsp.bt.DspTransport
import pl.mosconidsp.bt.LinkState
import pl.mosconidsp.bt.MockTransport
import pl.mosconidsp.bt.SppTransport
import pl.mosconidsp.data.PresetStore
import pl.mosconidsp.dsp.DspCommand
import pl.mosconidsp.dsp.DspProtocol
import pl.mosconidsp.dsp.DspState
import pl.mosconidsp.dsp.PlaceholderProtocol
import pl.mosconidsp.dsp.apply
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class DspViewModel(app: Application) : AndroidViewModel(app) {

    /** Podmień na prawdziwą implementację protokołu Mosconi, gdy będzie znany. */
    private val protocol: DspProtocol = PlaceholderProtocol()

    private val spp = SppTransport(app)
    private val mock = MockTransport()
    private val active = MutableStateFlow<DspTransport>(spp)
    private val store = PresetStore(File(app.filesDir, "presets"))

    private val _state = MutableStateFlow(DspState())
    val state: StateFlow<DspState> = _state.asStateFlow()

    val link: StateFlow<LinkState> = active
        .flatMapLatest { it.link }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LinkState.Disconnected)

    private val _presets = MutableStateFlow(store.list())
    val presets: StateFlow<List<String>> = _presets.asStateFlow()

    private val _log = MutableStateFlow<List<String>>(emptyList())
    val log: StateFlow<List<String>> = _log.asStateFlow()

    private val pending = LinkedHashMap<String, DspCommand>()
    private var flushJob: Job? = null

    init {
        viewModelScope.launch {
            active.flatMapLatest { it.rx }.collect { addLog("RX", it) }
        }
    }

    // ---- połączenie ----

    @SuppressLint("MissingPermission")
    fun bondedDevices(): List<Pair<String, String>> {
        val ctx = getApplication<Application>()
        val adapter = (ctx.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
            ?: return emptyList()
        return try {
            adapter.bondedDevices.orEmpty()
                .map { (it.name ?: it.address) to it.address }
                .sortedBy { it.first.lowercase() }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun connect(address: String) {
        viewModelScope.launch {
            mock.disconnect()
            active.value = spp
            spp.connect(address)
        }
    }

    fun connectDemo() {
        viewModelScope.launch {
            spp.disconnect()
            active.value = mock
            mock.connect("demo")
        }
    }

    fun disconnect() {
        active.value.disconnect()
    }

    // ---- parametry ----

    /** Zmienia stan lokalnie od razu, a ramki do DSP wysyła z krótkim opóźnieniem (scalanie). */
    fun dispatch(cmd: DspCommand) {
        _state.update { it.apply(cmd) }
        pending.remove(cmd.key)
        pending[cmd.key] = cmd
        if (flushJob?.isActive != true) {
            flushJob = viewModelScope.launch {
                while (pending.isNotEmpty()) {
                    delay(30)
                    val batch = pending.values.toList()
                    pending.clear()
                    transmit(batch.flatMap { protocol.encode(it) })
                }
            }
        }
    }

    fun pushAll() {
        viewModelScope.launch { transmit(protocol.encodeAll(_state.value)) }
    }

    fun loadState(s: DspState, push: Boolean = true) {
        _state.value = s
        pending.clear()
        if (push) pushAll()
    }

    private suspend fun transmit(frames: List<ByteArray>) {
        if (link.value !is LinkState.Connected) return
        val t = active.value
        // BEZPIECZEŃSTWO: do prawdziwego DSP nie wysyłamy nic, dopóki protokół zapisu nie jest
        // potwierdzony (patrz SafetyConfig). Ramki PlaceholderProtocol są wymyślone.
        if (t === spp && !SafetyConfig.LIVE_DSP_WRITES_ENABLED) {
            addLog("TX ZABLOKOWANE", ByteArray(0))
            return
        }
        for (f in frames) {
            t.send(f)
            addLog("TX", f)
            delay(2)
        }
    }

    private fun addLog(prefix: String, bytes: ByteArray) {
        val line = prefix + " " + bytes.joinToString(" ") { "%02X".format(it) }
        _log.update { (it + line).takeLast(80) }
    }

    fun clearLog() {
        _log.value = emptyList()
    }

    // ---- presety lokalne ----

    fun savePreset(name: String) {
        if (name.isBlank()) return
        store.save(name, _state.value)
        _presets.value = store.list()
    }

    fun loadPreset(name: String) {
        store.load(name)?.let { loadState(it) }
    }

    fun deletePreset(name: String) {
        store.delete(name)
        _presets.value = store.list()
    }
}
