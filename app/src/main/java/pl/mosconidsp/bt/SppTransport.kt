package pl.mosconidsp.bt

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

/** Klasyczny Bluetooth (RFCOMM / SPP) do sparowanego urządzenia. */
@SuppressLint("MissingPermission")
class SppTransport(private val context: Context) : DspTransport {

    private val _link = MutableStateFlow<LinkState>(LinkState.Disconnected)
    override val link: StateFlow<LinkState> = _link.asStateFlow()

    private val _rx = MutableSharedFlow<ByteArray>(extraBufferCapacity = 64)
    override val rx: SharedFlow<ByteArray> = _rx.asSharedFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sendLock = Mutex()
    private var socket: BluetoothSocket? = null
    private var reader: Job? = null

    override suspend fun connect(address: String) {
        withContext(Dispatchers.IO) {
            disconnect()
            _link.value = LinkState.Connecting
            try {
                val adapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)
                    ?.adapter
                    ?: throw IOException("Brak modułu Bluetooth")
                if (!adapter.isEnabled) throw IOException("Bluetooth jest wyłączony")
                val device = adapter.getRemoteDevice(address)
                adapter.cancelDiscovery()
                val s = device.createRfcommSocketToServiceRecord(SPP_UUID)
                s.connect()
                socket = s
                _link.value = LinkState.Connected(device.name ?: address)
                startReader(s)
            } catch (e: Exception) {
                closeQuietly()
                _link.value = LinkState.Error(e.message ?: "Błąd połączenia")
            }
        }
    }

    private fun startReader(s: BluetoothSocket) {
        reader = scope.launch {
            val buf = ByteArray(256)
            try {
                val input = s.inputStream
                while (isActive) {
                    val n = input.read(buf)
                    if (n < 0) break
                    _rx.tryEmit(buf.copyOf(n))
                }
            } catch (_: IOException) {
                // połączenie zerwane
            }
            if (socket === s) {
                closeQuietly()
                _link.value = LinkState.Error("Połączenie zerwane")
            }
        }
    }

    // BEZPIECZEŃSTWO: zapis do prawdziwego DSP przechodzi przez WriteGuard (patrz SafetyConfig).
    private val guard = WriteGuard(pl.mosconidsp.SafetyConfig.LIVE_DSP_WRITES_ENABLED)

    override suspend fun send(data: ByteArray) {
        guard.send(data) { writeRaw(it) }
    }

    private suspend fun writeRaw(data: ByteArray) {
        sendLock.withLock {
            withContext(Dispatchers.IO) {
                try {
                    socket?.outputStream?.let {
                        it.write(data)
                        it.flush()
                    }
                } catch (e: IOException) {
                    closeQuietly()
                    _link.value = LinkState.Error(e.message ?: "Błąd wysyłania")
                }
            }
        }
    }

    override fun disconnect() {
        closeQuietly()
        _link.value = LinkState.Disconnected
    }

    private fun closeQuietly() {
        reader?.cancel()
        reader = null
        try {
            socket?.close()
        } catch (_: IOException) {
        }
        socket = null
    }

    companion object {
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
