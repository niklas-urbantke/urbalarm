# Architektur

## Schichten

```
ui  ──>  domain  <──  data
 │          ^
 └──> Plattform-Pakete (alarm, guard, scanner, sensors, location, adb, qr, setup, widget)
```

- `domain`: reines Kotlin ohne Android-Abhängigkeit. Modelle, Zustandsmaschine des Morgens,
  Würfel, Regeln (Sperrfrist, Standort, Streak). Komplett per JVM-Unit-Tests abgedeckt.
- `data`: Room, DataStore, Device-Protected-Storage für den laufenden Alarm, Backup.
- Plattform-Pakete kapseln jeweils eine Android-API (AlarmManager, Kamera, Sensoren, ...).
- `ui`: Compose-Screens. Jeder Screen hat eine eigene Datei, die zugehörige Logik steckt im
  ViewModel. Gemeinsame Bausteine liegen in `ui/components`, das Design in `ui/theme`.
- Dependency Injection über Hilt.

## Paketstruktur (Ziel)

```
de.urbalarm
  data/        Room-Entities, DAOs, Repositories, DataStore, ActiveRunStore, BackupCodec
  domain/      Modelle, AlarmStateMachine, RouteShuffler, ScanValidator, LockWindowPolicy,
               MathTaskGenerator, AwakeProofGenerator, StreakCalculator, HomeProximityPolicy
  alarm/       AlarmScheduler, Receiver (Alarm, Boot, Zeitänderung, Wächter), AlarmService,
               AudioController, VibrationController
  guard/       RelaunchGuard, VolumeGuard, LockdownAccessibilityService, UninstallAdminReceiver
  scanner/     CameraX-Preview, QrAnalyzer, liveness/ (Taschenlampe, Moiré, Glanz)
  sensors/     StepCounter
  location/    HomeLocationResolver, LocationCheck
  adb/         AdbCommandProvider, AdbCommandHandler
  qr/          QrPayloadCodec, QrBitmapRenderer, PrintSheetExporter
  setup/       PermissionChecks, SetupState, BatteryReminder
  widget/      NextAlarmWidget
  ui/          navigation/, screens/, components/, theme/
```

## Aktueller Stand

Vorhanden:
- `ui/theme`, `ui/navigation` (vier Tabs: Alarme, Codes, Statistik, Einstellungen)
- `ui/components`: `AppScreenScaffold` (gemeinsames Gerüst mit TopAppBar), `EmptyState`,
  `ConfirmDialog`, `QrImage`
- `domain/model` (`Station`, `MasterCode`), `domain/repository` (Interfaces),
  `domain/security/SecretGenerator`
- `data/db` (Room: `AppDatabase`, `StationEntity`, `StationDao`), `data/repository`,
  `data/prefs` (Master-Code im DataStore)
- `di` (Hilt-Module `DataModule`, `RepositoryModule`)
- `qr`: `QrPayloadCodec` (Format `urbalarm:<id>:<secret>`, Master-id `master`),
  `QrBitmapRenderer` (ZXing), `PrintSheetExporter` (A4-PDF, zwei Orte pro Seite, Master-Code
  auf eigener Seite), `PrintSheetStyle` (Maße und Farben des Ausdrucks)
- `domain/scan`: `ScanValidator` (Rohtext -> Ort, Master, alter Ausdruck, unbekannt, fremd)
- `scanner`: `ScannerEngine` (ImageAnalysis-Analyzer: ML Kit erkennt den Code, danach Messung
  ohne und mit Lampe), `ExposureLock` (AE/AWB-Lock über Camera2-Interop), `LumaExtractor`
  (QR-Bereich aus der Y-Ebene), `ScannerListener` (Schnittstelle zum ViewModel)
- `scanner/liveness` (reines Kotlin, unit-getestet): `LumaPatch`, `LumaStats` (Otsu, Textur),
  `LivenessMeasurement`, `LivenessThresholds` (Standard und kalibriert), `LivenessEvaluator`,
  `CalibrationStore` (Interface, Room-Implementierung in `data/repository`)
- `ui/screens/scanner`: Scanner im Test- und Kalibriermodus, Route `scanner/{mode}`
- `domain/model/Alarm`, `domain/schedule/NextOccurrence` (nächster Termin, Zeitumstellung),
  `domain/lock/LockWindowPolicy` (Sperrfrist-Regeln), `domain/time/TimeSource`
- `domain/usecase`: `AlarmEditor` und `StationEditor` setzen die Sperrfrist durch. Die Oberfläche
  ändert Alarme und Orte nur über diese beiden Klassen, nie direkt über die Repositories.
- `alarm`: `AlarmScheduler` (`setAlarmClock`), `AlarmScheduleSync` (hält AlarmManager und
  Datenbank automatisch synchron, wird in `UrbalarmApp` gestartet), `AlarmReceiver`, `AlarmSounds`
- `ui/format`: Anzeigeformate (Uhrzeit, Wochentage in der Sprache der App, Countdown)
- `ui/screens/alarms` (Liste) und `ui/screens/alarmeditor` (Route `alarm/{alarmId}`, 0 = neu)
- `ui/components/InfoCard`: gemeinsame Hinweiskarte (Info, Warnung)
- `ui/screens/codes`: `CodesScreen` (ViewModel-Anbindung), `CodesContent` (zustandslos,
  für Screenshots), Karten, Dialoge, `CodesViewModel`

## Muster für Screens

- `XyzScreen` holt das ViewModel und reicht Zustand und Callbacks weiter.
- `XyzContent` ist zustandslos und bekommt `XyzUiState` plus eine `XyzActions`-Klasse mit allen
  Callbacks. Diese Funktion nutzen auch die Roborazzi-Tests.
- Offene Dialoge werden als ein einziges `sealed interface` modelliert, nicht als viele Booleans.
- Einmalige Rückmeldungen (Snackbar) laufen über einen `Channel` im ViewModel.

## Design-System

| Datei | Inhalt |
|---|---|
| `ui/theme/Color.kt` | Basispalette (intern) |
| `ui/theme/ExtendedColors.kt` | Signalfarben für Klingeln und Cooldown |
| `ui/theme/Type.kt` | Material-Typografie und Zusatzstile (z. B. großer Ortsname) |
| `ui/theme/Dimens.kt` | Abstände und Größen |
| `ui/theme/Shape.kt` | Eckenradien |
| `ui/theme/Theme.kt` | `UrbalarmTheme` (immer dunkel) |
