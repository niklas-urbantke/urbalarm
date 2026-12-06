# urbalarm

Ein Android-Wecker, den man nicht aus dem Bett heraus ausschalten kann. In der Wohnung hängen
ausgedruckte QR-Codes, zum Beispiel im Bad, in der Küche und auf dem Balkon. Der Alarm verstummt
erst, wenn alle Codes in einer Reihenfolge gescannt wurden, die jeden Morgen neu ausgewürfelt wird.

Das Projekt ist in Entwicklung. Der aktuelle Stand steht in [docs/STATUS.md](docs/STATUS.md).

## Screenshots

| Alarme |
|---|
| <img src="docs/screenshots/01_alarms_empty.png" width="260" alt="Alarmliste ohne Einträge"> |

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
