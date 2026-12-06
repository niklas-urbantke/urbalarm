# CLAUDE.md

Arbeitsanweisungen für KI-Assistenten (und Menschen) in diesem Repo. Alles, was man zum
Weiterarbeiten braucht, steht hier oder in `docs/`. Es gibt kein Wissen, das nur in einem Chat
existiert.

## Einstieg in einer neuen Session

1. Diese Datei lesen.
2. `docs/STATUS.md` lesen: aktueller Stand, nächste Schritte, offene Punkte.
3. Bei Bedarf `docs/PLAN.md` (abgestimmter Gesamtplan), `docs/ARCHITECTURE.md` (Aufbau) und
   `docs/DECISIONS.md` (Entscheidungen und Abweichungen vom Plan).

## Projekt in einem Satz

Android-Wecker (Kotlin, Compose), der sich nur abschalten lässt, indem man alle in der Wohnung
versteckten QR-Codes in einer täglich neu gewürfelten Reihenfolge scannt.

## Build-Umgebung

- JDK 21 verwenden, der System-Standard auf dem Entwicklungsrechner ist Java 8:
  `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk`
- Android-SDK unter `~/Android/Sdk` (in `local.properties`, nicht im Repo).
  Benötigt: `platforms;android-37.2`, `build-tools;37.0.0`.
- Wichtige Befehle:
  - `./gradlew assembleDebug` baut die Debug-APK
  - `./gradlew testDebugUnitTest` führt die Unit-Tests aus
  - `./gradlew recordRoborazziDebug` erzeugt die README-Screenshots in `docs/screenshots/`
  - `./gradlew lint` statische Prüfung
- Speicher schonen: Der Entwicklungsrechner läuft sonst ins RAM-Limit. `gradle.properties` begrenzt
  Gradle auf 1,5 GB, Kotlin kompiliert im Gradle-Prozess, Tests laufen in einer JVM mit 1 GB.
  Nicht mehrere Gradle-Aufrufe parallel starten. Nach größeren Build-Runden `./gradlew --stop`.
- Kotlin bleibt vorerst auf 2.4.x, weil Hilt 2.61 die Metadaten von Kotlin 2.5 noch nicht lesen
  kann (siehe `docs/DECISIONS.md`).
- Testgerät: Motorola Signature (Android 17) per adb. Sperrfunktionen (Accessibility,
  Device-Admin) nur nach Rückfrage auf dem Gerät aktivieren.

## Verbindliche Regeln

### Git
- Lokales Git, Push nur auf ausdrückliche Anweisung mit Zielangabe.
- Remotes: `github` (https://github.com/niklas-urbantke/urbalarm, privat) und `forgejo`
  (http://localhost:3000/niklas.urbantke/urbalarm.git), getrennt. Das Ziel wird bei der
  Push-Abfrage gewählt.
- Nach jeder Änderung ein Commit. Der Nutzer hat selbstständiges Committen ausdrücklich
  freigegeben. Bei jedem Commit kurz zeigen, was hineingeht (Dateien und Message).
- Keine Claude-Annotation, kein `Co-Authored-By`. Git-Autor bleibt der lokal konfigurierte Nutzer.
- Mehrzeilige Commit-Messages in eine Datei schreiben und mit `git commit -F <datei>` committen.
- Vor jedem Push README und `docs/STATUS.md` aktualisieren.

### Nach jeder umgesetzten Anfrage
Abfrage an den Nutzer mit diesen Optionen:
1. Git push (nur)
2. Release bauen auf Git
3. lokal belassen
4. auf neuen Branch pushen
5. Sonstiges (selbst eintragen)

### Releases
Ablauf und Einrichtung stehen in `docs/RELEASE.md`. Kurz:
- GitHub: Tag `v<version>` pushen, `.github/workflows/release.yml` baut die signierte APK und
  hängt sie ans Release. Danach `scripts/cleanup-github-actions.sh` (Artifacts und Caches löschen).
- Forgejo: `scripts/forgejo-release.sh` baut lokal, legt das Release per API an und räumt auf.
- Keystore und `keystore.properties` liegen nie im Repo (`scripts/create-keystore.sh`).
- Vor dem ersten Release fragen, ob der Keystore angelegt werden soll, und die Ziel-Repos
  erfragen.

### Code
- Klare Schichten: `domain` (reines Kotlin, keine Android-Abhängigkeit), `data`, Plattform-Pakete
  (`alarm`, `guard`, `scanner`, ...), `ui`. Details in `docs/ARCHITECTURE.md`.
- Kein Spaghetti-Code. Funktionsbausteine thematisch in eigene Dateien, Screen und ViewModel
  getrennt.
- Keine Inline-Styles: Farben nur in `ui/theme/Color.kt` bzw. `ExtendedColors.kt`, Schrift in
  `Type.kt`, Abstände und Größen in `Dimens.kt`, Formen in `Shape.kt`. Composables nutzen nur
  `MaterialTheme`, `UrbalarmTheme` und `Dimens`, nie direkt `Color(...)` oder `16.dp`.
- Alle Texte in `res/values/strings.xml`, nie hart im Code.
- Bezeichner, Dateinamen und Code auf Englisch. Kommentare auf Deutsch, natürlich formuliert und
  nur dort, wo sie etwas erklären.
- Umlaute (ä, ö, ü, ß) korrekt schreiben, alle Dateien UTF-8.
- Domain-Logik bekommt Unit-Tests, neue Screens bekommen einen Roborazzi-Screenshot-Test.

### Texte und Doku
- Keine M-Dashes (das lange Strichzeichen), stattdessen Komma, Doppelpunkt oder Punkt.
- Keine Werbesätze wie "Eine Anwendung, unbegrenzte Möglichkeiten".
- README ohne Smileys und immer mit aktuellen Screenshots aus `docs/screenshots/`.
