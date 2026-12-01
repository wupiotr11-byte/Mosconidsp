package pl.mosconidsp

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.mosconidsp.bt.WriteGuard

class WriteGuardTest {

    @Test
    fun disabledGuardNeverCallsSink() = runBlocking {
        var calls = 0
        val sent = WriteGuard(liveWritesEnabled = false).send(byteArrayOf(1, 2, 3)) { calls++ }
        assertFalse(sent)
        assertEquals("Bluetooth nie może dostać żadnych danych", 0, calls)
    }

    @Test
    fun enabledGuardCallsSinkOnce() = runBlocking {
        var calls = 0
        val sent = WriteGuard(liveWritesEnabled = true).send(byteArrayOf(1)) { calls++ }
        assertTrue(sent)
        assertEquals(1, calls)
    }

    /**
     * Bezpiecznik: jeśli ten test nie przechodzi, ktoś włączył zapis do prawdziwego DSP.
     * Wolno to zrobić dopiero po potwierdzeniu protokołu zapisu (ramka, ACK, odczyt zwrotny, rollback).
     */
    @Test
    fun liveWritesAreDisabledByDefault() {
        assertFalse(SafetyConfig.LIVE_DSP_WRITES_ENABLED)
    }
}
