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

Vorhanden: `ui/theme`, `ui/navigation` (vier Tabs: Alarme, Codes, Statistik, Einstellungen),
Platzhalter-Screens, `ui/components/EmptyState`.

## Design-System

| Datei | Inhalt |
|---|---|
| `ui/theme/Color.kt` | Basispalette (intern) |
| `ui/theme/ExtendedColors.kt` | Signalfarben für Klingeln und Cooldown |
| `ui/theme/Type.kt` | Material-Typografie und Zusatzstile (z. B. großer Ortsname) |
| `ui/theme/Dimens.kt` | Abstände und Größen |
| `ui/theme/Shape.kt` | Eckenradien |
| `ui/theme/Theme.kt` | `UrbalarmTheme` (immer dunkel) |
