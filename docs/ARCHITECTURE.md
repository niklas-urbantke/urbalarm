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
- `scanner`: `ScannerEngine` (ImageAnalysis-Analyzer: `QrFrameDecoder` erkennt den Code mit ZXing
  in der Helligkeitsebene, danach Messung ohne und mit Lampe), `ExposureLock` (AE/AWB-Lock über Camera2-Interop), `LumaExtractor`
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
- `domain/run` (reines Kotlin, unit-getestet): `ActiveRun`, `RunPhase` (Ringing, Cooldown,
  WakeCheckPending, WakeCheck, Finished), `RunConfig`, `RouteShuffler`, `AlarmStateMachine`
  (Scan, Cooldown-Ablauf mit Strafcode, Wach-Check, Master-Code)
- `domain/wake`: `MathTask`, `AwakeProof` (40 Zeichen und Satz), `EarlyWakePolicy`;
  `domain/usecase/EarlyWakeSkip` überspringt einen Termin (`Alarm.skippedOccurrenceMillis`)
- `alarm/RingingController`: steuert einen Weckvorgang (Route würfeln, Scan prüfen inkl.
  Bildschirm-Erkennung, Cooldown-Timer, Ende, Einmal-Alarme deaktivieren)
- `alarm/AlarmService`: Vordergrund-Dienst, spielt Ton und Vibration nur in der Phase Ringing
- `alarm/AudioController` (Alarmton, voller Pegel, immer eingebauter Lautsprecher),
  `VibrationController`, `AlarmNotifications` (Vollbild-Benachrichtigung)
- `data/directboot`: geräteverschlüsselter Speicher, lesbar vor dem ersten Entsperren.
  `DeviceProtectedActiveRunStore` (laufender Weckvorgang), `DeviceProtectedScheduleMirror`
  (nächste Weckzeiten plus Orte), `DeviceProtectedRunPreferences`, `RunRecords` (Speicherformat
  mit kotlinx.serialization, getrennt vom Domänenmodell)
- `alarm/BootReceiver` (Fortsetzen, Neueintragen, verpassten Alarm nachholen),
  `TimeChangeReceiver` (neu eintragen nach Zeitänderung), Wächter-Alarm im `AlarmScheduler` mit
  Regeln in `domain/schedule/WatchdogPolicy`,
  `RunSnapshotLoader` (Daten aus der Datenbank oder vor dem Entsperren aus dem Spiegel),
  `DeviceUnlockState`
- `domain/location`: `HomeLocation`, `LocationFix`, `HomeProximityPolicy` (Entscheidung und
  Haversine-Entfernung); `domain/usecase/HomeLocationEditor` (Sperrfrist beachten)
- `location`: `CurrentLocationProvider` (LocationManager, ohne Play Services), `AddressGeocoder`,
  `LocationGate` (Prüfung zur Weckzeit, genutzt von `AlarmReceiver` und `BootReceiver`)
- `adb`: `AdbCommandParser` (reines Kotlin, getestet), `AdbCommandHandler` (führt aus, umgeht die
  Sperrfrist), `AdbCommandProvider` (exportiert, nur Shell- und Root-UID), `AdbEntryPoint`
- `guard`: `RelaunchGuard` (holt den Klingel-Bildschirm zurück), `OverlayAnchor` (1-Pixel-Overlay,
  nötig für Activity-Starts aus dem Hintergrund ab Android 15), `RingingScreenTracker`,
  `VolumeGuard`, `LockdownAccessibilityService` (Sperre Stufe 2, Regeln in `LockdownPolicy`,
  Zustand aus `GuardState`), `UninstallAdminReceiver` (Geräteadministrator ohne Rechte)
- `setup/SystemSettings`: Sprungziele in die Android-Einstellungen, `setup/ProtectionCheck`:
  Status der vier Schutzfunktionen
- `ui/screens/settings`: Schutz-Übersicht mit Status und Knopf zum Einrichten, Bereich „Unterwegs“
- `setup/SetupItem`, `setup/SetupCheck` (alle Punkte des Assistenten mit Status und Aktion),
  `ui/screens/setup` (Route `setup`, beim ersten Start über `AppViewModel` aufgerufen)
- `alarm/TrialStarter` (Probealarm sofort oder in 30 s, genutzt von Alarmliste und Assistent),
  `alarm/BatteryReminderReceiver` mit Regeln in `domain/schedule/BatteryReminderPolicy`
- `ui/components/ChecklistRow`: gemeinsame Zeile für Assistent und Schutz-Übersicht
- `sensors/StepCounter`: Schrittdetektor während eines Weckvorgangs
- `ui/ringing`: `RingingActivity` (über dem Sperrbildschirm, Zurück und Lautstärketasten
  wirkungslos), `RingingViewModel`, `RingingContent`
- `domain/stats`: `MorningRecord`, `StreakCalculator`, `MorningSummary`;
  `domain/usecase/MorningRecorder` hält Morgen fest (aus `RingingController`, `EarlyWakeSkip`,
  `AlarmReceiver`, `BootReceiver`); Room-Tabelle `morning_records`
- `ui/screens/stats`: Statistik-Tab
- `domain/usecase/PrintedCodeImporter`: ordnet eingescannte Ausdrucke ein (gelöschter Ort, alter
  Ausdruck, anderer Master-Code) und holt sie zurück; Scanner-Modus `Import`
- `domain/backup/BackupSnapshot`, `domain/usecase/BackupManager` (sammeln, wiederherstellen mit
  Sperrfrist-Prüfung); `data/backup`: `BackupCodec` (PBKDF2 und AES-GCM), `BackupRecords`
  (Klartext-Format), `BackupFiles` (Storage Access Framework)
- `widget`: `NextAlarmWidget` (Glance) mit `WidgetData`, `WidgetColors` und `WidgetText` (Farben
  und Schrift aus der App-Palette), `WidgetUpdater` (aufgerufen von `AlarmScheduleSync` und
  `RingingController`), `WidgetEntryPoint`
- `ui/format`: Anzeigeformate (Uhrzeit, Wochentage in der Sprache der App, Countdown)
- `ui/screens/alarms` (Liste) und `ui/screens/alarmeditor` (Route `alarm/{alarmId}`, 0 = neu),
  `ui/screens/earlywake` (Route `earlywake/{alarmId}`)
- `ui/components/InfoCard`: gemeinsame Hinweiskarte (Info, Warnung), `StationNameDialog`
- `ui/screens/codes`: `CodesScreen` (ViewModel-Anbindung), `CodesContent` (zustandslos,
  für Screenshots), Karten, Dialoge, `CodesViewModel`

## Muster für Screens

- `XyzScreen` holt das ViewModel und reicht Zustand und Callbacks weiter.
- `XyzContent` ist zustandslos und bekommt `XyzUiState` plus eine `XyzActions`-Klasse mit allen
  Callbacks. Diese Funktion nutzen auch die Roborazzi-Tests.
- Offene Dialoge werden als ein einziges `sealed interface` modelliert, nicht als viele Booleans.
- Einmalige Rückmeldungen (Snackbar) laufen über einen `Channel` im ViewModel.

## Ablauf eines Weckvorgangs

1. `AlarmManager` löst `AlarmReceiver` aus, dieser ruft `RingingController.startRun`.
2. Der Controller würfelt die Route, startet Schrittzähler und `AlarmService`, der Service zeigt die
   Vollbild-Benachrichtigung und spielt den Ton.
3. `RingingActivity` scannt über `ScannerEngine`. Jeder Scan geht an `RingingController.handleScan`
   (Code prüfen, Bildschirm-Erkennung, Zustandsmaschine).
4. Im Cooldown schweigt der Service. Läuft der Cooldown ab, setzt der Controller per
   `AlarmStateMachine.onCooldownExpired` einen Strafcode und es klingelt wieder.
5. Nach dem letzten Ort oder dem Master-Code ist der Vorgang beendet, der Service stoppt.

Der Vorgang trägt eine Momentaufnahme (`RunSnapshot`) von Orten, Master-Code und Ton. Scans werden
nur dagegen geprüft. Dadurch wirken Änderungen an Orten während des Alarms nicht, und Dienst und
Klingel-Bildschirm brauchen keine Datenbank, funktionieren also auch direkt nach einem Neustart.

## Design-System

| Datei | Inhalt |
|---|---|
| `ui/theme/Color.kt` | Basispalette (intern) |
| `ui/theme/ExtendedColors.kt` | Signalfarben für Klingeln und Cooldown |
| `ui/theme/Type.kt` | Material-Typografie und Zusatzstile (z. B. großer Ortsname) |
| `ui/theme/Dimens.kt` | Abstände und Größen |
| `ui/theme/Shape.kt` | Eckenradien |
| `ui/theme/Theme.kt` | `UrbalarmTheme` (immer dunkel) |

## Build und Release

- `app/build.gradle.kts`: Signatur aus `keystore.properties` oder Umgebungsvariablen, Task
  `printVersionName` für die Skripte, R8 im Release-Build (Regeln in `app/proguard-rules.pro`)
- `.github/workflows/release.yml`: Release bei Tag `v*`, ohne Artifacts und Cache
- `scripts/`: `create-keystore.sh`, `upload-github-secrets.sh`, `forgejo-release.sh`,
  `cleanup-github-actions.sh`, `urbalarm-adb.sh` (Release-Skripte siehe `docs/RELEASE.md`)
