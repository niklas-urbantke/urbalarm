# ADB-Schnittstelle

Notausgang und Fernsteuerung vom eigenen Rechner aus. Alle Befehle wirken auch in der Sperrfrist.
Voraussetzung: USB-Debugging (oder kabelloses Debugging) ist eingeschaltet und das Handy ist mit
dem Rechner gekoppelt.

## Aufruf

Mit dem Skript im Repo:

```bash
scripts/urbalarm-adb.sh status
```

Ohne Skript, direkt über die ADB-Shell:

```bash
adb shell content call --uri content://de.urbalarm.adb --method status
```

Argumente gehen über `--arg`, zum Beispiel `--method add --arg "06:30 mo,di"`.

## Befehle

| Befehl | Wirkung |
|---|---|
| `help` | Übersicht der Befehle |
| `status` | Laufender Alarm (Phase, Fortschritt) und aktive Sperrfristen |
| `list` | Alle Alarme mit id, Uhrzeit, Tagen, Zustand, nächstem Termin |
| `add HH:MM [tage]` | Alarm anlegen. Tage kommagetrennt (`mo,di,mi,do,fr,sa,so` oder englisch `mon,tue,...`), `once` oder weglassen für einmalig |
| `set ID HH:MM [tage]` | Uhrzeit ändern, Tage nur wenn angegeben |
| `enable ID`, `disable ID` | Alarm ein- oder ausschalten |
| `delete ID` | Alarm löschen |
| `stop-active` | Laufenden Alarm beenden. Zählt wie der Master-Code (Notausgang) |
| `master-text TEXT` | Eigenen Master-Text setzen (mindestens 12 Zeichen). Der Text wird nicht zurückgegeben |
| `home-clear` | Zuhause entfernen, die Standortprüfung ist danach aus |

## Sicherheit

Der `ContentProvider` (`adb/AdbCommandProvider`) ist exportiert, damit die ADB-Shell ihn erreicht.
Er prüft bei jedem Aufruf die UID des Aufrufers und akzeptiert nur die ADB-Shell (2000) und Root (0).
Andere Apps auf dem Handy bekommen eine `SecurityException`.

## Geprüft am Gerät

2026-12-06, Motorola Signature: `help`, `status`, `add`, `list`, `set`, `disable`, `delete`
(auch für einen gesperrten Alarm), Fehlermeldung bei ungültiger Uhrzeit, `stop-active` ohne
laufenden Alarm. Ein Aufruf per `run-as` mit der App-UID wurde abgewiesen (schon von Android
selbst, bevor die eigene Prüfung greift).
