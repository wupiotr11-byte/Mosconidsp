package pl.mosconidsp

/**
 * Blokada zapisu do prawdziwego DSP.
 *
 * Protokół zapisu Mosconi 8to12 (FW 5.20) nie jest potwierdzony: ramki z PlaceholderProtocol są
 * wymyślone i wysłane do urządzenia mogłyby nadpisać jego ustawienia. Do czasu zaimplementowania
 * potwierdzonego protokołu (ramka, ACK/NACK, odczyt zwrotny, kopia zapasowa, rollback — patrz
 * docs/HARDWARE_TEST_GATE.md w repozytorium mosconi-aerospace-android) ta flaga ma być false.
 */
object SafetyConfig {
    const val LIVE_DSP_WRITES_ENABLED = false
}
