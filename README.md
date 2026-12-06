# urbalarm

Ein Android-Wecker, den man nicht aus dem Bett heraus ausschalten kann. In der Wohnung hängen
ausgedruckte QR-Codes, zum Beispiel im Bad, in der Küche und auf dem Balkon. Der Alarm verstummt
erst, wenn alle Codes in einer Reihenfolge gescannt wurden, die jeden Morgen neu ausgewürfelt wird.

Das Projekt ist in Entwicklung. Der aktuelle Stand steht in [docs/STATUS.md](docs/STATUS.md).

## Screenshots

| Alarme | Alarm in der Sperrfrist | Codes | Statistik |
|---|---|---|---|
| <img src="docs/screenshots/07_alarm_list.png" width="200" alt="Alarmliste mit Countdown und Sperrfrist-Hinweis"> | <img src="docs/screenshots/08_alarm_editor_locked.png" width="200" alt="Alarm-Editor während der Sperrfrist"> | <img src="docs/screenshots/02_codes_list.png" width="200" alt="Liste der Orte mit QR-Codes und Master-Code"> | <img src="docs/screenshots/16_stats.png" width="200" alt="Statistik mit Serie und letzten Morgen"> |

| Es klingelt | Cooldown | Wach-Check | Einrichtung |
|---|---|---|---|
| <img src="docs/screenshots/09_ringing.png" width="200" alt="Klingel-Bildschirm mit dem nächsten Ort"> | <img src="docs/screenshots/10_ringing_cooldown.png" width="200" alt="Cooldown mit Countdown bis zum nächsten Klingeln"> | <img src="docs/screenshots/12_wake_check.png" width="200" alt="Wach-Check mit Rechenaufgabe und Ziffernfeld"> | <img src="docs/screenshots/15_setup.png" width="200" alt="Einrichtungsassistent als Checkliste"> |

## Bereits umgesetzt

- Klingeln: Vollbild über dem Sperrbildschirm, Alarmton mit voller Lautstärke immer über den
  eingebauten Lautsprecher, Vibration. Zurück und die Lautstärketasten bewirken nichts.
- Jeden Morgen alle Orte in neu gewürfelter Reihenfolge, der erste Ort wechselt täglich.
- Orte lassen sich als "Nie als erster Ort" markieren, zum Beispiel der Balkon, damit der Alarm
  draußen nicht die Nachbarn weckt. Solche Orte kommen auch nie als Strafcode.
- Nach jedem Scan 60 Sekunden Ruhe, der nächste Ort ist sofort scannbar. Läuft die Zeit ab,
  klingelt es wieder und ein schon gescannter Ort kommt als Strafe dazu (höchstens 3 pro Morgen).
- Zwischen zwei Codes muss der Schrittzähler mindestens 5 Schritte zählen.
- Wach-Check: 5 Minuten nach dem letzten Ort erscheint eine Kopfrechenaufgabe mit Ziffernfeld.
  Wer sie nicht innerhalb von 2 Minuten löst, startet den ganzen Morgen von vorn.
- Früh wach: In der Stunde vor dem Alarm lässt sich der heutige Termin abschalten, nach einer
  Rechenaufgabe, 40 exakt abgetippten Zeichen und dem Satz „I AM AWAKE“.
- Master-Code beendet den Alarm sofort. Probealarm mit Abbrechen-Knopf zum Ausprobieren, auch
  zeitversetzt, um den Sperrbildschirm zu testen.
- Der Klingel-Bildschirm holt sich zurück, wenn man ihn verlässt (Home, andere Benachrichtigung,
  App-Übersicht). Die Alarmlautstärke springt bei jeder Änderung zurück auf Maximum.
- Ein laufender Alarm übersteht Abstürze und Neustarts. War das Handy zur Weckzeit aus, klingelt es
  direkt nach dem Hochfahren.
- Sperre Stufe 2 (optional einzuschalten): Ein Bedienungshilfe-Dienst schließt während des Alarms
  Benachrichtigungsleiste und Power-Menü und schützt urbalarm in der Sperrfrist vor dem Beenden
  über die Einstellungen. Ein Geräteadministrator verhindert die Deinstallation.
- Einrichtungsassistent beim ersten Start: alle Erlaubnisse und Schutzfunktionen als Checkliste mit
  direktem Sprung in die passende Einstellung, dazu der Probealarm.
- Statistik: aktuelle und beste Serie ohne Notausgang, durchschnittliche Zeit bis wach,
  Strafcodes und die letzten Morgen.
- Verschlüsseltes Backup mit Passwort (PBKDF2, AES-GCM): Orte samt Geheimnissen, Master-Code,
  Alarme, Zuhause und Kalibrierung. Auf einem neuen Handy funktionieren die Ausdrucke weiter.
- Homescreen-Widget mit nächstem Alarm, Sperrfrist-Hinweis und aktueller Serie.
- Abendliche Erinnerung ans Laden, wenn der Akku vor einem Alarm unter 30 % liegt.
- Unterwegs: Ist man zur Weckzeit sicher mehr als 1 km von zu Hause entfernt, fällt der Alarm aus.
  Zuhause wird per Standort oder Adresse festgelegt. Bei fehlendem, ungenauem oder vorgetäuschtem
  Standort klingelt es normal. In der Sperrfrist lässt sich Zuhause nicht ändern.
- Notausgang und Fernsteuerung per ADB vom eigenen Rechner, auch in der Sperrfrist
  (siehe [docs/ADB.md](docs/ADB.md)).
- Ein Wächter-Alarm nach der Zeit seit dem Booten fängt eine zurückgestellte Uhr und eine nicht
  angesprungene App ab.

- Alarme mit Uhrzeit, Wochentagen, Klingelton und Sperrfrist (0 bis 12 Stunden). Sie werden exakt
  über den AlarmManager geplant und erscheinen als Wecker in der Statusleiste.
- Sperrfrist: In den Stunden vor dem Klingeln lassen sich Alarme nur noch früher stellen. Löschen,
  Deaktivieren, späteres Klingeln und das Verkürzen der Sperrfrist sind gesperrt, ebenso das
  Löschen und Neuerzeugen von Codes. Neue Alarme und neue Orte gehen immer.
- Ein Alarm lässt sich erst aktivieren, wenn mindestens zwei Orte angelegt sind.
- Orte anlegen, umbenennen, löschen. Jeder Ort bekommt einen QR-Code mit zufälligem 128-Bit-Geheimnis.
- Codes neu erzeugen: Der alte Ausdruck ist danach wertlos, zum Beispiel wenn jemand ihn abfotografiert hat.
- Master-Code als Notausgang, neu erzeugbar oder mit eigenem Text.
- Ausdruck einscannen: Ein versehentlich gelöschter Ort lässt sich über seinen gedruckten Code
  zurückholen, ebenso ein alter Ausdruck oder ein früherer Master-Code.
- Export als druckfertiges A4-PDF: Jeder Code ist exakt 7 x 7 cm groß und beschriftet, 6 Codes pro
  Seite, gestrichelte Schnittlinien. Der Master-Code ist als letzter Eintrag dabei. Jeder Code
  lässt sich auch einzeln drucken, in derselben Größe.
- Scanner mit Bildschirm-Erkennung: Die Taschenlampe blitzt kurz auf, bei eingefrorener Belichtung.
  Papier wird dabei in den weißen Feldern viel heller als in den schwarzen, die Glasscheibe eines
  Displays spiegelt dagegen überall gleich. Dazu kommt eine Prüfung auf Pixelraster und Moiré.
- Kalibrierung: Jeder gedruckte Code wird einmal an seinem Platz gescannt, die Grenzwerte richten
  sich danach.

## Geplanter Funktionsumfang

- Jeden Morgen alle Codes in neu gewürfelter Reihenfolge scannen, der erste Ort wechselt täglich.
- Nach jedem Scan 60 Sekunden Ruhe. Wer den nächsten Code nicht rechtzeitig scannt, bekommt einen
  zusätzlichen Strafcode.
- Zwischen zwei Codes muss der Schrittzähler einige Schritte erkennen.
- Bildschirm-Erkennung beim Scan, damit abfotografierte Codes auf einem zweiten Handy nicht
  funktionieren.
- Während des Alarms lässt sich die App praktisch nicht verlassen, nach einem Neustart klingelt es
  weiter.
- Sperrfrist vor dem Alarm: Alarme lassen sich dann nicht mehr löschen, deaktivieren oder später
  stellen.
- Wach-Check mit Rechenaufgabe einige Minuten nach dem letzten Scan.
- Wer schon vorher wach ist, kann den Alarm im Zeitfenster davor mit einer Wach-Prüfung abschalten.
- Ist man weit weg von zu Hause, fällt der Alarm automatisch aus.
- Master-Code und ADB als Notausgang.
- Statistik, Widget, Backup.

## Grenzen

Android erlaubt keine App, die sich wirklich nicht beenden lässt. Ein Hard-Reboot über die
Tastenkombination lässt sich nicht verhindern, der Alarm wird nach dem Start aber fortgesetzt.
Gegen einen leeren Akku hilft nichts.

## Bauen

Voraussetzungen: JDK 21, Android-SDK mit `platforms;android-37.2`.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew assembleDebug
```

Unit-Tests: `./gradlew testDebugUnitTest`, Screenshots neu erzeugen: `./gradlew recordRoborazziDebug`.

## Anforderungen

Android 13 oder neuer. Die App wird per APK installiert (Sideload), nicht über den Play Store.
