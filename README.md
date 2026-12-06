# urbalarm

Ein Android-Wecker, den man nicht aus dem Bett heraus ausschalten kann. In der Wohnung hängen
ausgedruckte QR-Codes, zum Beispiel im Bad, in der Küche und auf dem Balkon. Der Alarm verstummt
erst, wenn alle Codes in einer Reihenfolge gescannt wurden, die jeden Morgen neu ausgewürfelt wird.

Das Projekt ist in Entwicklung. Der aktuelle Stand steht in [docs/STATUS.md](docs/STATUS.md).

## Screenshots

| Codes | QR-Code anzeigen | Zu wenige Orte | Alarme |
|---|---|---|---|
| <img src="docs/screenshots/02_codes_list.png" width="200" alt="Liste der Orte mit QR-Codes und Master-Code"> | <img src="docs/screenshots/04_codes_show_qr.png" width="200" alt="Großansicht eines QR-Codes"> | <img src="docs/screenshots/03_codes_too_few.png" width="200" alt="Hinweis, dass mindestens zwei Orte nötig sind"> | <img src="docs/screenshots/01_alarms_empty.png" width="200" alt="Alarmliste ohne Einträge"> |

| Bildschirm erkannt | Kalibrierung |
|---|---|
| <img src="docs/screenshots/05_scanner_screen_rejected.png" width="200" alt="Scanner lehnt einen abfotografierten Code ab"> | <img src="docs/screenshots/06_scanner_calibration.png" width="200" alt="Kalibrierung der gedruckten Codes"> |

## Bereits umgesetzt

- Orte anlegen, umbenennen, löschen. Jeder Ort bekommt einen QR-Code mit zufälligem 128-Bit-Geheimnis.
- Codes neu erzeugen: Der alte Ausdruck ist danach wertlos, zum Beispiel wenn jemand ihn abfotografiert hat.
- Master-Code als Notausgang, getrennt neu erzeugbar.
- Export als druckfertiges A4-PDF: zwei Orte pro Seite mit Schnittlinie, der Master-Code auf einer eigenen Seite.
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
