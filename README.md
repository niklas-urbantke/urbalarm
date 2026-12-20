# urbalarm

Ein Android-Wecker, den man nicht aus dem Bett heraus ausschalten kann. In der Wohnung hängen
ausgedruckte QR-Codes, zum Beispiel in Küche, Bad und Wohnzimmer. Der Alarm verstummt erst, wenn
alle Codes in einer Reihenfolge gescannt sind, die jeden Morgen neu ausgewürfelt wird.

Aktueller Entwicklungsstand: [docs/STATUS.md](docs/STATUS.md).

## Screenshots

| Es klingelt | Cooldown | Wach-Check | Alarme |
|---|---|---|---|
| <img src="docs/screenshots/09_ringing.png" width="200" alt="Klingel-Bildschirm mit dem nächsten Ort"> | <img src="docs/screenshots/10_ringing_cooldown.png" width="200" alt="Cooldown mit Countdown bis zum nächsten Klingeln"> | <img src="docs/screenshots/12_wake_check.png" width="200" alt="Wach-Check mit Rechenaufgabe und Ziffernfeld"> | <img src="docs/screenshots/07_alarm_list.png" width="200" alt="Alarmliste mit Countdown und Sperrfrist-Hinweis"> |

| Codes | Alarm in der Sperrfrist | Statistik | Einrichtung |
|---|---|---|---|
| <img src="docs/screenshots/02_codes_list.png" width="200" alt="Liste der Orte mit QR-Codes und Master-Code"> | <img src="docs/screenshots/08_alarm_editor_locked.png" width="200" alt="Alarm-Editor während der Sperrfrist"> | <img src="docs/screenshots/16_stats.png" width="200" alt="Statistik mit Serie und letzten Morgen"> | <img src="docs/screenshots/15_setup.png" width="200" alt="Einrichtungsassistent als Checkliste"> |

| Bildschirm erkannt | Kalibrierung | Früh wach | Unterwegs |
|---|---|---|---|
| <img src="docs/screenshots/05_scanner_screen_rejected.png" width="200" alt="Scanner lehnt einen abfotografierten Code ab"> | <img src="docs/screenshots/06_scanner_calibration.png" width="200" alt="Kalibrierung der gedruckten Codes"> | <img src="docs/screenshots/13_early_wake.png" width="200" alt="Früh-wach-Abschaltung mit Rechenaufgabe"> | <img src="docs/screenshots/14_settings_home.png" width="200" alt="Schutz-Übersicht und Zuhause in den Einstellungen"> |

| Lizenzen |
|---|
| <img src="docs/screenshots/17_licenses.png" width="200" alt="Open-Source-Lizenzen der App und aller Bibliotheken"> |

## So läuft ein Morgen ab

1. Der Alarm klingelt im Vollbild über dem Sperrbildschirm, mit voller Lautstärke und immer über
   den eingebauten Lautsprecher. Der Bildschirm nennt den ersten Ort.
2. Dort den Code scannen. Danach sind 60 Sekunden Ruhe, und der nächste Ort steht schon fest.
3. Wer den nächsten Code nicht innerhalb der 60 Sekunden scannt, hört den Alarm wieder, und ein
   schon gescannter Ort kommt als Strafcode dazu (höchstens 3 pro Morgen).
4. Zwischen zwei Codes muss der Schrittzähler mindestens 5 Schritte zählen.
5. Nach dem letzten Ort ist 5 Minuten Ruhe, dann kommt der Wach-Check: eine Rechenaufgabe, die
   innerhalb von 2 Minuten gelöst sein muss. Sonst beginnt der Morgen von vorn.

## Funktionen

**Codes**
- Orte anlegen, umbenennen, löschen. Jeder Ort bekommt einen QR-Code mit zufälligem
  128-Bit-Geheimnis. Neu erzeugen macht einen alten Ausdruck wertlos.
- Druckvorlage als A4-PDF: Jeder Code ist exakt 7 x 7 cm und beschriftet, 6 Codes pro Seite mit
  Schnittlinien. Jeder Code lässt sich auch einzeln drucken.
- „Nie als erster Ort“, zum Beispiel für den Balkon, damit der Alarm draußen nicht die Nachbarn
  weckt. Solche Orte kommen auch nie als Strafcode.
- Master-Code als Notausgang, mit Zufallsgeheimnis oder eigenem Text.
- Ausdruck einscannen: Ein versehentlich gelöschter Ort lässt sich über seinen gedruckten Code
  zurückholen, ebenso ein alter Ausdruck oder ein früherer Master-Code.

**Schutz gegen Schummeln**
- Bildschirm-Erkennung: Beim Scan blitzt die Taschenlampe bei eingefrorener Belichtung. Papier
  wird in den weißen Feldern viel heller als in den schwarzen, die Glasscheibe eines Displays
  spiegelt dagegen überall gleich. Dazu kommt eine Prüfung auf Pixelraster und Moiré. Jeder Code
  lässt sich an seinem Platz kalibrieren.
- Sperrfrist (0 bis 12 Stunden vor dem Klingeln): Alarme lassen sich nur noch früher stellen.
  Löschen, Deaktivieren, späteres Klingeln, das Verkürzen der Sperrfrist, das Löschen und
  Neuerzeugen von Codes, das Ändern von Zuhause und das Einspielen eines Backups sind gesperrt.
- Der Klingel-Bildschirm holt sich zurück, wenn man ihn verlässt. Zurück und die
  Lautstärketasten bewirken nichts, die Lautstärke springt bei jeder Änderung zurück.
- Optional: Ein Bedienungshilfe-Dienst schließt während des Alarms Benachrichtigungsleiste und
  Power-Menü und schützt urbalarm in der Sperrfrist vor dem Beenden über die Einstellungen. Ein
  Geräteadministrator verhindert die Deinstallation.
- Ein laufender Alarm übersteht Abstürze und Neustarts, auch vor dem ersten Entsperren. War das
  Handy zur Weckzeit aus, klingelt es direkt nach dem Hochfahren.
- Ein Wächter-Alarm nach der Zeit seit dem Booten fängt eine zurückgestellte Uhr und eine nicht
  angesprungene App ab.

**Komfort**
- Früh wach: In der Stunde vor dem Alarm lässt sich der heutige Termin abschalten, nach einer
  Rechenaufgabe, 40 exakt abgetippten Zeichen und dem Satz „I AM AWAKE“.
- Unterwegs: Ist man zur Weckzeit sicher mehr als 1 km von zu Hause entfernt, fällt der Alarm aus.
  Bei fehlendem, ungenauem oder vorgetäuschtem Standort klingelt es normal.
- Statistik mit aktueller und bester Serie ohne Notausgang, Zeit bis wach und Strafcodes.
- Homescreen-Widget mit nächstem Alarm, Sperrfrist-Hinweis und Serie.
- Abendliche Erinnerung ans Laden, wenn der Akku vor einem Alarm unter 30 % liegt.
- Verschlüsseltes Backup mit Passwort (PBKDF2, AES-GCM). Auf einem neuen Handy funktionieren die
  aufgehängten Ausdrucke weiter.
- Notausgang und Fernsteuerung per ADB vom eigenen Rechner, auch in der Sperrfrist
  (siehe [docs/ADB.md](docs/ADB.md)).

## Einrichtung

1. APK installieren (Sideload, Android 13 oder neuer).
2. Beim ersten Start führt der Einrichtungsassistent durch alle Erlaubnisse: Benachrichtigungen,
   Kamera, Bewegungsdaten, Vollbild-Benachrichtigungen, Über anderen Apps einblenden,
   Akku-Optimierung. Empfohlen sind zusätzlich Bedienungshilfe und Deinstallationsschutz. Für die
   Bedienungshilfe verlangt Android bei Apps außerhalb des Play Store vorher in der App-Info
   „Eingeschränkte Einstellungen zulassen“.
3. Im Tab Codes die Orte anlegen, das PDF drucken, die Codes ausschneiden und aufhängen.
4. Jeden Code einmal an seinem Platz kalibrieren (Codes, Symbol mit den Schiebereglern).
5. Einen Alarm anlegen und mit dem Probealarm testen, gern zeitversetzt bei gesperrtem Handy.
6. Optional: Zuhause festlegen (Einstellungen, Bereich „Unterwegs“) und den Standort auf „Immer
   erlauben“ stellen.

## Grenzen

Android erlaubt keine App, die sich wirklich nicht beenden lässt. Ein Hard-Reboot über die
Tastenkombination lässt sich nicht verhindern, der Alarm wird nach dem Start aber fortgesetzt.
Gegen einen leeren Akku hilft nichts. Ein Ausdruck der Codes neben dem Bett besteht die
Bildschirm-Erkennung, dagegen hilft die Schrittzähler-Pflicht nur zum Teil.

## Datenschutz

urbalarm hat keinen Server und sendet nichts ins Internet. Kamerabilder werden nur im Speicher
ausgewertet und nicht gespeichert. Der Standort dient nur dem Vergleich mit dem eingetragenen
Zuhause und bleibt auf dem Gerät. Für die Umwandlung einer Adresse in Koordinaten nutzt die App
den Geocoder von Android, der je nach Gerät einen Online-Dienst des Herstellers fragt. Backups
sind mit einem eigenen Passwort verschlüsselt und liegen dort, wo man sie speichert.

## Haftung

urbalarm wird ohne jede Gewährleistung bereitgestellt (siehe Lizenz). Wer sich auf einen Wecker
verlassen muss, etwa für Arbeit, Termine oder Medikamente, sollte einen zweiten Wecker stellen.

## Bauen

Voraussetzungen: JDK 21, Android-SDK mit `platforms;android-37.2` und `build-tools;37.0.0`.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew assembleDebug
```

- Unit-Tests: `./gradlew testDebugUnitTest`
- Screenshots neu erzeugen: `./gradlew recordRoborazziDebug`
- Release bauen und veröffentlichen: [docs/RELEASE.md](docs/RELEASE.md)

## Dokumentation

- [docs/STATUS.md](docs/STATUS.md): Stand und nächste Schritte
- [docs/PLAN.md](docs/PLAN.md): ursprünglich abgestimmter Plan
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md): Aufbau des Codes
- [docs/DECISIONS.md](docs/DECISIONS.md): Entscheidungen und Abweichungen vom Plan
- [docs/ADB.md](docs/ADB.md): ADB-Befehle
- [docs/RELEASE.md](docs/RELEASE.md): Releases

## Lizenz

urbalarm ist freie Software unter der [GNU General Public License, Version 3](LICENSE). Die
eingebauten Bibliotheken stehen unter Apache 2.0, BSD-3 oder MIT. Die vollständige Liste mit
Lizenztexten zeigt die App unter Einstellungen, „Open-Source-Lizenzen“.
