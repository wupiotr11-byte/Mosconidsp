package pl.mosconidsp.bt

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface LinkState {
    data object Disconnected : LinkState
    data object Connecting : LinkState
    data class Connected(val name: String) : LinkState
    data class Error(val message: String) : LinkState
}

/** Abstrakcja łącza do DSP. Można dodać kolejną implementację (np. BLE GATT). */
interface DspTransport {
    val link: StateFlow<LinkState>

    /** Surowe bajty odebrane z urządzenia (przydatne do podglądu / inżynierii protokołu). */
    val rx: SharedFlow<ByteArray>

    suspend fun connect(address: String)
    suspend fun send(data: ByteArray)
    fun disconnect()
}
