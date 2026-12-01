# Mosconi DSP – sterowanie Mosconi Aerospace 8to12 przez Bluetooth

Aplikacja Android (Kotlin + Jetpack Compose, Material 3) do sterowania procesorem DSP
Mosconi Aerospace 8to12 (8 wejść → 12 wyjść).

## Funkcje

- **Połączenie** – klasyczny Bluetooth (RFCOMM/SPP) ze sparowanym urządzeniem, tryb demo, dziennik ramek TX/RX
- **Routing 8 → 12** – macierz 12×8 z włączaniem komórek i poziomem miksu (−24…+12 dB), regulacja i mute wejść
- **EQ** – 10 pasm na wyjście (Peak / Low shelf / High shelf), częstotliwość, wzmocnienie, Q, wykres odpowiedzi
- **Kanały** – poziom, mute, odwrócenie fazy, opóźnienie 0–30 ms (z przelicznikiem na cm),
  zwrotnice HP/LP (Butterworth, Linkwitz-Riley, Bessel; 6–48 dB/okt)
- **Presety** – zapis/odczyt/usuwanie lokalnych presetów (JSON), sloty pamięci DSP (eksperymentalne)

## ⚠️ Zapis do prawdziwego DSP jest zablokowany

`SafetyConfig.LIVE_DSP_WRITES_ENABLED = false`: aplikacja nie wysyła żadnych ramek do prawdziwego
urządzenia przez Bluetooth (tylko tryb demo i edycja lokalna). Flagę wolno zmienić dopiero po
zaimplementowaniu potwierdzonego protokołu zapisu (ramka dla FW 5.20, ACK/NACK, odczyt zwrotny,
kopia zapasowa i rollback). Rozpoznany protokół odczytu jest opisany w repozytorium
`mosconi-aerospace-android`.

## ⚠️ Protokół urządzenia

Protokół komunikacyjny Mosconi 8to12 **nie jest publicznie udokumentowany**. Aplikacja zawiera
wymienną warstwę `DspProtocol` (`app/src/main/java/pl/mosconidsp/dsp/DspProtocol.kt`) z tymczasową
implementacją `PlaceholderProtocol` (własny format ramek). Dzięki temu cały interfejs działa
(w tym tryb demo), ale **sterowanie prawdziwym urządzeniem wymaga podmiany protokołu**:

1. Zarejestruj ruch oficjalnej aplikacji Mosconi (Android: opcja *Bluetooth HCI snoop log*
   w opcjach deweloperskich, potem analiza w Wiresharku).
2. Zaimplementuj `DspProtocol.encode(cmd)` tak, aby zwracał właściwe ramki dla każdej
   `DspCommand`.
3. Podmień `PlaceholderProtocol()` w `DspViewModel`.
4. Jeśli urządzenie używa BLE zamiast SPP, dodaj implementację `DspTransport` (interfejs w `bt/Transport.kt`).

Dziennik ramek na ekranie „Połączenie” pokazuje bajty wysyłane i odbierane – pomocne przy analizie.

## Budowanie

Lokalnie (Android SDK + JDK 17):

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Na GitHubie workflow `.github/workflows/build-apk.yml` buduje APK przy każdym pushu
(artefakt **MosconiDSP-debug-apk** w zakładce *Actions*). Tag `v*` (np. `v0.1.0`)
dodatkowo dołącza APK do wydania (Release).

## Struktura

```
app/src/main/java/pl/mosconidsp/
  dsp/    model 8→12, komendy (reducer), protokół, matematyka biquad
  bt/     transport SPP + tryb demo
  data/   lokalne presety
  ui/     ekrany Compose
```
