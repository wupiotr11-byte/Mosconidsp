package pl.mosconidsp.bt

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/** Tryb demo: udaje połączenie, ramki trafiają tylko do dziennika w aplikacji. */
class MockTransport : DspTransport {
    private val _link = MutableStateFlow<LinkState>(LinkState.Disconnected)
    override val link: StateFlow<LinkState> = _link.asStateFlow()

    private val _rx = MutableSharedFlow<ByteArray>()
    override val rx: SharedFlow<ByteArray> = _rx.asSharedFlow()

    override suspend fun connect(address: String) {
        _link.value = LinkState.Connecting
        delay(300)
        _link.value = LinkState.Connected("Demo (symulacja)")
    }

    override suspend fun send(data: ByteArray) {
        // celowo pusto
    }

    override fun disconnect() {
        _link.value = LinkState.Disconnected
    }
}
