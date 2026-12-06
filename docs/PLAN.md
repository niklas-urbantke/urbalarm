# Plan: urbalarm (Android-Wecker mit QR-Code-Jagd)

Abgestimmter Gesamtplan. Der aktuelle Umsetzungsstand steht in `docs/STATUS.md`, spätere
Abweichungen in `docs/DECISIONS.md`.

## Context

Ein Wecker, der sich nicht aus dem Bett heraus ausschalten lässt. In der Wohnung hängen QR-Codes
(z. B. Bad, Balkon, Küche). Zum Deaktivieren müssen jeden Morgen alle Codes in einer neu
ausgewürfelten Reihenfolge gescannt werden. Zwischen zwei Codes gibt es einen Cooldown von
60 Sekunden, wer zu langsam ist, bekommt einen Strafcode. Während eines aktiven Alarms und in der
Sperrfrist davor lässt sich die App praktisch nicht beenden oder austricksen. Ziel: zuverlässig
aufstehen, weil man durch die Wohnung laufen muss.

Ausgangslage: Ordner `urbalarm` ist leer, Android-SDK unter `~/Android/Sdk`, Java, adb und `gh`
sind vorhanden, Forgejo läuft lokal auf `127.0.0.1:3000` (kein Runner). Keine Zusatzhardware
(kein NFC, keine Beacons).

## Getroffene Entscheidungen

| Thema | Entscheidung |
|---|---|
| Codes pro Morgen | Immer alle angelegten Codes, Reihenfolge täglich neu gewürfelt, erster Ort nie derselbe wie am Vortag. Mindestens 2 Codes nötig. |
| Cooldown | Nach einem Scan 60 s Stille, der nächste Ort wird groß angezeigt und ist sofort scannbar. |
| Strafe | Nach 60 s ohne Scan klingelt es wieder, ein bereits gescannter Ort wird vor dem nächsten eingeschoben. Max. 3 Strafcodes pro Morgen (Annahme, einstellbar). |
| Schritte | Zwischen zwei Scans müssen mindestens N Schritte erkannt werden, Standard 5 (einstellbar, kleine Wohnung). |
| Anti-Kopie | QR mit Bildschirm-Erkennung: Taschenlampen-Test, Moiré/Pixelraster, Glanzflecken. Nur Live-Kamera, kein Galerie-Import. |
| Sperre | Stufe 1 (Basis) + Stufe 2 (Accessibility-Service + Device-Admin), Vertrieb per Sideload. |
| Notausgang | Master-QR-Code (beendet sofort, bricht die Streak) und ADB. |
| Wach-Check | 5 min nach Abschluss (Annahme) Kopfrechenaufgabe im Vollbild, 2 min Zeit, sonst Alarm mit neuer Route komplett neu. |
| Sperrfrist | Pro Alarm einstellbar, Standard 8 h. Erlaubt: Alarme anlegen, bestehende früher stellen. Gesperrt: löschen, deaktivieren, später stellen. Per ADB geht alles. |
| Früh wach | Im Fenster vor der Weckzeit (Standard 60 min, Annahme) heutigen Alarm abschalten durch: Rechenaufgabe + 40 zufällige Zeichen abtippen + `I AM AWAKE` tippen. |
| Standort | Zuhause per Adresse (Geocoder) oder aktuellem Standort, Radius 1 km (Annahme). Weit weg: Alarm fällt an dem Tag komplett aus. Standort unklar oder vorgetäuscht (`isMock`): klingelt normal. |
| Audio | Immer über den eingebauten Lautsprecher, auch mit Bluetooth/Kopfhörern, Lautstärke fest auf Maximum. |
| Extras | Statistik + Streak, Setup-Assistent + Probealarm, Backup/Export (passwortverschlüsselt, Annahme), Homescreen-Widget. |
| Zielgeräte | Android 13+ (minSdk 33), targetSdk 35, Testgerät Motorola Signature. |
| Design | Dunkles Material-3-Theme mit hohem Kontrast, beim Klingeln Signalfarbe und sehr große Schrift mit dem nächsten Ort. |
| Git | Zwei getrennte Remotes `forgejo` und `github`, Ziel wird bei der Push-Abfrage gewählt. |
| Releases | GitHub: Actions baut signierte APK ans Release, danach Artifacts und Caches per `gh` löschen. Forgejo: APK lokal bauen, per API ans Release hängen, lokale Build-Ausgaben aufräumen. |
| Package | `de.urbalarm` (Annahme). |

### Zusätzliche Schutzmaßnahmen (von mir vorgeschlagen, ohne Widerspruch übernommen)
1. In der Sperrfrist blockt der Accessibility-Service gezielt: App-Info von urbalarm
   (Beenden erzwingen, Daten löschen), seine eigene Accessibility-Seite, die Device-Admin-Seite
   und Datum/Uhrzeit. Der Rest des Handys bleibt normal nutzbar. Grund: Zwangsbeenden löscht alle
   geplanten Alarme der App.
2. Uhrzeit-Manipulation: zusätzlicher `ELAPSED_REALTIME`-Timer, Reaktion auf `TIME_SET` und
   `TIMEZONE_CHANGED`. Uhr zurückstellen verschiebt den Alarm nicht.
3. Wächter-Alarm 2 min nach Weckzeit prüft, ob wirklich geklingelt wurde, und startet sonst neu.
4. Abendliche Akku-Warnung unter 30 %, wenn das Handy nicht lädt.

## Projektregeln (gehen 1:1 in CLAUDE.md)

- Lokales Git ab dem ersten Schritt, Push nur auf ausdrückliche Anweisung und Zielangabe.
- Nach jeder Änderung ein Commit (für diese Session vom Nutzer freigegeben), ohne
  Claude-Annotation / Co-Authored-By. Mehrzeilige Messages per `git commit -F <datei>`. Git-Autor
  bleibt der lokal konfigurierte Nutzer.
- Keine Inline-Styles: Farben, Typografie, Abstände und Formen nur in `ui/theme/*`, Composables
  greifen ausschließlich über Theme bzw. `Dimens` darauf zu. Texte nur in `strings.xml`.
- Funktionsbausteine thematisch in eigene Dateien, klare Schichtenarchitektur, kein Spaghetti.
- Bezeichner, Dateinamen und Code auf Englisch, Kommentare deutsch und natürlich formuliert.
- Korrekte Umlaute (ä, ö, ü, ß) in allen Texten, Dateien UTF-8.
- Keine M-Dashes, keine Werbesätze, README ohne Smileys und immer mit Screenshots.
- Vor jedem Push README und `docs/STATUS.md` aktualisieren.
- Nach jeder umgesetzten Anfrage Abfrage: 1. Git push 2. Release bauen 3. lokal belassen
  4. auf neuen Branch pushen 5. Sonstiges.
- Nach jedem Release Build-Artifacts und Actions-Cache/Storage löschen.
- Kein Chat-Wissen: Stand, Entscheidungen und nächste Schritte liegen immer im Repo.

## Technischer Ansatz

- Kotlin, Jetpack Compose, Material 3, Gradle Version Catalog, Hilt, Glance (Widget).
- Persistenz: Room (Alarme, Codes, Tagesläufe, Statistik), DataStore (Einstellungen). Zustand
  eines laufenden Alarms im Device-Protected-Storage (Direct Boot, lesbar vor dem Entsperren).
- Scanner: CameraX + ML Kit Barcode Scanning (gebündeltes Modell, offline).
- Bildschirm-Erkennung (`scanner/liveness/`): Luminanz der QR-Module mit Lampe an/aus vergleichen
  (Papier reflektiert diffus, Display leuchtet selbst), FFT auf Pixelraster/Moiré, Glanzfleck-
  Erkennung. Schwellwerte werden im Einrichtungsmodus kalibriert, bei unsicherem Ergebnis
  "näher ran / nochmal" statt Ablehnung.
- QR-Erzeugung: ZXing core, Inhalt `urbalarm:<codeId>:<secret>` mit 128-bit-Secret, Neuerzeugen
  macht alte Codes ungültig, PDF-Export mit Ortsname, Master-Code auf eigener Seite.
- Schritte: `TYPE_STEP_DETECTOR` (Berechtigung `ACTIVITY_RECOGNITION`). Fehlt der Sensor, warnt
  der Setup-Assistent und die Prüfung entfällt.
- Alarm: `AlarmManager.setAlarmClock()` mit `USE_EXACT_ALARM`, Foreground Service
  (`systemExempted`), Full-Screen-Intent, Audio mit `USAGE_ALARM` und `setPreferredDevice` auf
  den eingebauten Lautsprecher.
- Standort: Prüfung 30 min vor und zur Weckzeit über den Fused/Platform-Provider, braucht
  `ACCESS_BACKGROUND_LOCATION`. Nur "sicher weit weg" (gute Genauigkeit, nicht gemockt) lässt den
  Alarm ausfallen.
- ADB-Schnittstelle: `ContentProvider.call()`, akzeptiert nur Aufrufer mit Shell- oder Root-UID.
  Befehle: `list`, `set`, `enable`, `disable`, `delete`, `stop-active`, `status`. Aufruf über
  `adb shell content call --uri content://de.urbalarm.adb --method <befehl> ...`, Wrapper
  `scripts/urbalarm-adb.sh`, Doku in `docs/ADB.md`.

### Sperre (Guard)
- Stufe 1: Vollbild, Zurück und Lautstärketasten abgefangen, Activity kommt bei Verlassen sofort
  zurück, Ton läuft im Service weiter, Alarmlautstärke wird zurückgesetzt, `BOOT_COMPLETED` und
  `LOCKED_BOOT_COMPLETED` setzen einen laufenden Alarm fort, Wächter-Alarm.
- Stufe 2: Accessibility-Service holt während eines aktiven Alarms bei jedem fremden Fenster
  sofort den Alarm zurück und blockt in der Sperrfrist die oben genannten Einstellungsseiten.
  Device-Admin verhindert Deinstallation. Der Setup-Assistent erklärt "Eingeschränkte
  Einstellungen zulassen" (Android 13+ bei Sideload).
- Nicht abfangbar: Hard-Reboot per Tastenkombination (Boot-Resume fängt das auf) und leerer Akku.
  Steht ehrlich in der README.

## Ablauf eines Morgens (Zustandsmaschine, reines Kotlin, voll unit-getestet)

```
Scheduled
 -> (Standort weit weg) Skipped
 -> (Früh-wach-Prüfung bestanden) Skipped
 -> Ringing(target = Route[0])
 -> Scan ok (+ Liveness ok, + Schritte >= N ab Code 2) -> Cooldown(60 s, next)
      Scan im Cooldown ok   -> Cooldown(next+1) bzw. Done
      Cooldown abgelaufen   -> Ringing(next) + Strafcode eingeschoben (max. 3)
 -> Done -> WakeCheckPending(5 min) -> WakeCheck(Rechenaufgabe, 2 min)
      gelöst      -> Finished (Statistik schreiben)
      abgelaufen  -> Ringing mit neuer Route
Master-Code oder ADB stop-active in jedem Zustand -> Finished (als Notausgang markiert)
```

Falscher Code, Display erkannt oder zu wenige Schritte: kurze Meldung, Zustand bleibt.

## Architektur (Paketstruktur)

```
app/src/main/java/de/urbalarm/
  data/        Room-Entities, DAOs, Repositories, DataStore, ActiveRunStore, BackupCodec
  domain/      Modelle, AlarmStateMachine, RouteShuffler, ScanValidator, LockWindowPolicy,
               MathTaskGenerator, AwakeProofGenerator, StreakCalculator, HomeProximityPolicy
  alarm/       AlarmScheduler, AlarmReceiver, BootReceiver, TimeChangeReceiver, WatchdogReceiver,
               AlarmService, AudioController, VibrationController
  guard/       RelaunchGuard, VolumeGuard, LockdownAccessibilityService, UninstallAdminReceiver
  scanner/     CameraX-Preview, QrAnalyzer, liveness/ (TorchResponseCheck, MoireDetector,
               GlareDetector)
  sensors/     StepCounter
  location/    HomeLocationResolver, LocationCheck
  adb/         AdbCommandProvider, AdbCommandHandler
  qr/          QrPayloadCodec, QrBitmapRenderer, PrintSheetExporter (PDF)
  setup/       PermissionChecks, SetupState, BatteryReminder
  widget/      NextAlarmWidget (Glance)
  ui/          screens/ (AlarmList, AlarmEditor, Codes, Ringing, Scanner, WakeCheck, EarlyWake,
               Stats, Setup, Settings), jeweils Screen + ViewModel getrennt, components/
  ui/theme/    Color.kt, Type.kt, Dimens.kt, Shape.kt, Theme.kt
docs/          ARCHITECTURE.md, STATUS.md, DECISIONS.md, ADB.md, screenshots/
.github/workflows/release.yml
scripts/       forgejo-release.sh, cleanup-github-actions.sh, urbalarm-adb.sh
```

Die Domain-Schicht hat keine Android-Abhängigkeiten. Würfel, Zustandsmaschine, Sperrfrist und
Standortlogik sind dadurch rein auf der JVM testbar.

## Umsetzungsphasen

Jede Phase endet lauffähig mit Commit(s) und aktualisierter `docs/STATUS.md`.

1. Gerüst: `git init`, `.gitignore`, Gradle-Projekt, Theme, Navigation, CLAUDE.md, docs.
2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code.
3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung.
4. Alarme: Liste, Editor (Zeit, Wochentage, Ton, Sperrfrist), Planung, Sperrfrist-Regeln.
5. Klingeln: Receiver, Foreground Service, Full-Screen-Activity, Lautsprecher-Zwang, Vibration.
6. Zustandsmaschine mit Route, Cooldown, Strafcodes, Schritten, Master-Code.
7. Guard Stufe 1, Boot-Resume, Wächter-Alarm, Uhrzeit-Schutz.
8. Guard Stufe 2 (Accessibility inkl. Sperrfrist-Seiten, Device-Admin).
9. Wach-Check und Früh-wach-Abschaltung.
10. Standortprüfung.
11. ADB-Schnittstelle + Skript + Doku.
12. Setup-Assistent mit Berechtigungsprüfung, Probealarm (jederzeit abbrechbar, Guard aus),
    Akku-Warnung.
13. Statistik/Streak, Widget, Backup/Export.
14. README mit Screenshots (Roborazzi), GitHub-Release-Workflow, Forgejo-Release-Skript,
    Keystore außerhalb des Repos (`keystore.properties` in `.gitignore`).

## Verifikation

- Unit-Tests (JVM): RouteShuffler, AlarmStateMachine (alle Übergänge inkl. Strafcode-Obergrenze,
  Schritte, Master/ADB), ScanValidator, LockWindowPolicy, MathTaskGenerator, AwakeProofGenerator,
  StreakCalculator, HomeProximityPolicy, BackupCodec (Roundtrip).
- Screenshot-Tests mit Roborazzi für alle Screens, Ergebnisse in `docs/screenshots/`.
- Emulator (API 33 und 35): Alarm in 1 Minute, Codes über die virtuelle Kameraszene scannen,
  Zurück, Home, Einstellungen, Neustart, Uhrzeit ändern, Mock-Location testen, ADB-Befehle.
- Motorola Signature per adb: Nacht-Test mit Doze, Bildschirm-Erkennung mit Foto auf zweitem
  Handy vs. Papier, Schrittzählung in der Wohnung, Bluetooth-Box verbunden, Sideload-Freigabe.
- `./gradlew lint test assembleRelease` muss vor jedem Release grün sein.
