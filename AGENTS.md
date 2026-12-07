# Instrukcje dla asystentów AI (Claude, ChatGPT i inni)

## Projekt
Aplikacja Android (Kotlin, Jetpack Compose) do sterowania DSP Mosconi Aerospace 8to12 (8→12) przez Bluetooth.
Opis funkcji i struktury: `README.md`.

## Właściciel
- Pisz po polsku, prostym językiem.
- Pracuje tylko na telefonie (Realme 16, przez SSH na Realme 8 z Termuxem). Nie ma komputera.
- Nie każ mu przeklejać wielu komend; jeśli się da, zrób jeden skrypt.
- Używaj tylko darmowych narzędzi.

## Bezpieczeństwo DSP (nie łamać)
- `SafetyConfig.LIVE_DSP_WRITES_ENABLED` zostaje `false`.
- Każdy zapis przez Bluetooth przechodzi przez `bt/WriteGuard.kt`.
- Nie usuwaj i nie osłabiaj `WriteGuardTest`.
- `PlaceholderProtocol` ma wymyślone ramki. Nie traktuj ich jak protokołu urządzenia.
- Odblokowanie zapisu dopiero po potwierdzeniu ramki dla FW 5.20, ACK/NACK, odczytu zwrotnego,
  kopii zapasowej i rollbacku, oraz za wyraźną zgodą właściciela.

## Budowanie i testy
- `gradle testDebugUnitTest` i `gradle assembleDebug` (JDK 17, Gradle 8.10.2).
- GitHub Actions (`build-apk.yml`) buduje APK dla pull requestów, `main`/`master` i tagów `v*`.

## Współpraca
- Pracuj na osobnej gałęzi i otwieraj pull request. Nie wypychaj prosto na `main`.
- W opisie PR napisz, co zmieniono, co przetestowano, a czego nie.
- Drugie repozytorium: `mosconi-aerospace-android` (opis protokołu odczytu). Interfejs Compose ma tam zostać przeniesiony.
