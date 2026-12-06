# Status

Stand: 2026-12-06

## Aktuelle Phase

Phase 3 (Scanner + Bildschirm-Erkennung) umgesetzt, der Praxistest auf dem Gerät steht noch aus:
gedruckten Code und abfotografierten Code auf einem zweiten Bildschirm scannen, Messwerte
vergleichen (`adb logcat -s urbalarm.scan`), Grenzwerte in `LivenessThresholds` bei Bedarf
anpassen. Phase 4 (Alarme + Sperrfrist) abgeschlossen. Als Nächstes: Phase 5, Klingeln (Receiver,
Foreground Service, Vollbild über dem Sperrbildschirm, Lautsprecher-Zwang).

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [x] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [~] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung (Code fertig, Praxistest offen)
- [x] 4. Alarme: Liste, Editor, Planung, Sperrfrist-Regeln
- [ ] 5. Klingeln: Receiver, Foreground Service, Full-Screen-Activity, Lautsprecher-Zwang
- [ ] 6. Zustandsmaschine mit Route, Cooldown, Strafcodes, Schritten, Master-Code
- [ ] 7. Guard Stufe 1, Boot-Resume, Wächter-Alarm, Uhrzeit-Schutz
- [ ] 8. Guard Stufe 2 (Accessibility, Device-Admin)
- [ ] 9. Wach-Check und Früh-wach-Abschaltung
- [ ] 10. Standortprüfung
- [ ] 11. ADB-Schnittstelle + Skript + Doku
- [ ] 12. Setup-Assistent, Probealarm, Akku-Warnung
- [ ] 13. Statistik/Streak, Widget, Backup/Export
- [ ] 14. README-Feinschliff, Release-Workflows, Keystore

## Offene Punkte

- Der Nutzer hat einen eigenen Master-Text. Er gibt ihn selbst in der App ein (Codes, Master-Code,
  "Eigener Text"). Der Text gehört nicht ins Repo.

- Der PDF-Export ist auf dem Motorola Signature geprüft (2026-12-06): Codes exakt 70 mm,
  6 pro Seite, alle inkl. Master per `zbarimg` lesbar. Einen Unit-Test gibt es dafür nicht, weil Robolectric
  `PdfDocument` nicht ausführen kann.
- Auf dem Testgerät sind die Test-Orte "Küche" und "Bad" angelegt, das Test-PDF liegt in
  `Download/urbalarm-codes.pdf`. Vor dem echten Einsatz neu erzeugen oder löschen.
- Der `AlarmReceiver` trägt zur Weckzeit bisher nur den nächsten Termin ein. Das eigentliche
  Klingeln kommt in Phase 5. Einmal-Alarme müssen nach dem Klingeln deaktiviert werden.
- Die Orte des Nutzers: Küche, Wohnzimmer, Bad, Balkon (auch als Vorschläge im Dialog hinterlegt).

- Annahmen aus dem Plan, die der Nutzer noch ändern kann: max. 3 Strafcodes, Wach-Check nach
  5 min, Früh-wach-Fenster 60 min, Standort-Radius 1 km, Backup passwortverschlüsselt,
  Package `de.urbalarm`.
- Remotes `forgejo` und `github` sind noch nicht eingerichtet (erst bei der ersten Push-Anweisung).
