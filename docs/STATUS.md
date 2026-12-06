# Status

Stand: 2026-12-06

## Aktuelle Phase

Phase 8 (Guard Stufe 2) umgesetzt, auf dem Gerät noch nicht aktiviert: Der Nutzer muss im Tab
Einstellungen die Bedienungshilfe „urbalarm Sperre“ und den Deinstallationsschutz einschalten
(bei Sideload vorher „Eingeschränkte Einstellungen zulassen“). Danach am Gerät testen:
Benachrichtigungsleiste und Power-Menü während eines Probealarms, App-Info von urbalarm in der
Sperrfrist.

Phase 9 abgeschlossen: Wach-Check (5 min nach dem letzten Ort, Rechenaufgabe mit eigenem
Ziffernfeld, 2 min Zeit, sonst Neustart mit neuer Route) und Früh-wach-Abschaltung (in der
Stunde vor dem Alarm: Rechenaufgabe, 40 Zeichen, „I AM AWAKE“). Beides ist auf dem Gerät noch
nicht im echten Ablauf getestet. 
Phase 10 abgeschlossen: Zuhause per aktuellem Standort oder Adresse (Einstellungen, Bereich
„Unterwegs“), Prüfung zur Weckzeit mit höchstens 15 s, Ausfall nur bei sicher mehr als 1 km
Entfernung. Auf dem Gerät noch nicht getestet (braucht Standort „Immer erlauben“). 
Phase 11 abgeschlossen: ADB-Schnittstelle (`docs/ADB.md`, `scripts/urbalarm-adb.sh`), am Gerät
geprüft. 
Phase 12 abgeschlossen: Einrichtungsassistent (erscheint beim ersten Start, sonst über
Einstellungen, „Einrichtung öffnen“), Akku-Ausnahme, abendliche Akku-Warnung zu Beginn der
Sperrfrist (mindestens 8 h vor dem Alarm, unter 30 % ohne Laden). Assistent am Gerät geprüft,
die Akku-Warnung noch nicht. 
Phase 13 zu einem Drittel: Statistik mit Serie fertig (jeder Morgen wird festgehalten, auch
früh wach und unterwegs). Widget fertig (Glance, nächster Alarm, Sperrfrist, Serie), am Gerät
registriert, aber noch nicht auf dem Homescreen platziert und angesehen. Backup fertig
(verschlüsselt mit Passwort, Einstellungen, Bereich „Sicherung“), Export und Import am Gerät
geprüft. Zusätzlich auf Wunsch des Nutzers „Ausdruck einscannen“ (Codes-Tab): gelöschte Orte
per Scan zurückholen (immer erlaubt), alte Ausdrucke wieder gültig machen und Master-Code
übernehmen (nicht in der Sperrfrist). Am Gerät nur bis zum Scanner geprüft, ein echter Scan
eines gelöschten Ausdrucks steht aus. Jeder Code lässt sich auch einzeln drucken (Menü am Ort,
„Drucken“ beim Master-Code), in derselben Größe, am Gerät geprüft. Als Nächstes: Phase 14 (README-Feinschliff,
Release-Workflows, Keystore).

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [x] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [~] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung (Code fertig, Praxistest offen)
- [x] 4. Alarme: Liste, Editor, Planung, Sperrfrist-Regeln
- [x] 5. Klingeln: Receiver, Foreground Service, Full-Screen-Activity, Lautsprecher-Zwang
- [x] 6. Zustandsmaschine mit Route, Cooldown, Strafcodes, Schritten, Master-Code
- [x] 7. Guard Stufe 1, Boot-Resume, Wächter-Alarm, Uhrzeit-Schutz
- [x] 8. Guard Stufe 2 (Accessibility, Device-Admin), Gerätetest offen
- [x] 9. Wach-Check und Früh-wach-Abschaltung
- [x] 10. Standortprüfung
- [x] 11. ADB-Schnittstelle + Skript + Doku
- [x] 12. Setup-Assistent, Probealarm, Akku-Warnung
- [x] 13. Statistik/Streak, Widget, Backup/Export
- [ ] 14. README-Feinschliff, Release-Workflows, Keystore

## Offene Punkte

- Der Nutzer hat einen eigenen Master-Text. Er gibt ihn selbst in der App ein (Codes, Master-Code,
  "Eigener Text"). Der Text gehört nicht ins Repo.

- Der PDF-Export ist auf dem Motorola Signature geprüft (2026-12-06): Codes exakt 70 mm,
  6 pro Seite, alle inkl. Master per `zbarimg` lesbar. Einen Unit-Test gibt es dafür nicht, weil Robolectric
  `PdfDocument` nicht ausführen kann.
- Auf dem Testgerät sind die Test-Orte "Küche" und "Bad" angelegt, das Test-PDF liegt in
  `Download/urbalarm-codes.pdf`. Vor dem echten Einsatz neu erzeugen oder löschen.
- Gerätetest 2026-12-06 (Motorola, Android 17): Probealarm klingelt, Ton mit USAGE_ALARM über den
  Lautsprecher, Abbrechen beendet Dienst und Ton. Gesperrt: Der direkte Activity-Start aus dem
  Hintergrund wird von Android blockiert (BAL). Die Vollbild-Benachrichtigung wurde zunächst
  abgelehnt, weil per APK installierte Apps ab Android 14 die Erlaubnis nicht automatisch
  bekommen. Nach dem Erlauben erscheint der Alarm über dem Sperrbildschirm. Die Alarmliste warnt
  jetzt, wenn die Erlaubnis fehlt.
- Phase 7 teilweise umgesetzt: `RelaunchGuard` holt den Klingel-Bildschirm jede Sekunde zurück,
  wenn er nicht vorne ist (Gerätetest: Home-Taste, nach ca. 1 s wieder da). Voraussetzung ist die
  Erlaubnis "Über anderen Apps einblenden" plus ein sichtbares 1-Pixel-Overlay (`OverlayAnchor`),
  weil Android 15+ sonst den Start aus dem Hintergrund blockiert. `VolumeGuard` setzt die
  Lautstärke bei jeder Änderung zurück.
- Neustart-Schutz umgesetzt: Der laufende Weckvorgang liegt mit einer Momentaufnahme von Orten,
  Master-Code und Ton im geräteverschlüsselten Speicher (`data/directboot`). Ein Spiegel der
  nächsten Weckzeiten erlaubt das Neueintragen schon vor dem ersten Entsperren. `BootReceiver`
  setzt fort, trägt neu ein und holt einen verpassten Alarm (bis 6 h) sofort nach. Gerätetest:
  absichtlicher Absturz (`am crash`) während eines Probealarms, Android startet den Dienst neu,
  Ton und Klingel-Bildschirm sind wieder da. Ein echter Neustart ist noch nicht getestet, ebenso
  wenig der Betrieb vor dem ersten Entsperren (unklar, ob ML Kit dort Dateien schreiben muss).
- Wächter-Alarm: Zu jedem Alarm ein zweiter Eintrag nach der Uhr seit dem Booten
  (`ELAPSED_REALTIME_WAKEUP`, 90 s nach der Weckzeit, `WatchdogPolicy`). Er startet den Vorgang,
  falls der normale Alarm nicht kam (Absturz oder zurückgestellte Uhr). In der Sperrfrist wird ein
  bestehender Wächter nie neu berechnet. `TimeChangeReceiver` trägt nach Zeit- oder
  Zeitzonenänderung neu ein. Auf dem Gerät noch nicht mit einem echten Alarm getestet.
- Die Benachrichtigungsleiste bleibt während des Alarms erreichbar, der Wächter holt den
  Bildschirm aber sofort zurück. Das Schließen der Leiste übernimmt der Accessibility-Service.
- Die Orte des Nutzers: Küche, Wohnzimmer, Bad, Balkon (auch als Vorschläge im Dialog hinterlegt).
  Der Balkon soll "Nie als erster Ort" bekommen (Menü am Ort im Codes-Tab).

- Annahmen aus dem Plan, die der Nutzer noch ändern kann: max. 3 Strafcodes, Wach-Check nach
  5 min, Früh-wach-Fenster 60 min, Standort-Radius 1 km, Backup passwortverschlüsselt,
  Package `de.urbalarm`.
- Remotes `forgejo` und `github` sind noch nicht eingerichtet (erst bei der ersten Push-Anweisung).
