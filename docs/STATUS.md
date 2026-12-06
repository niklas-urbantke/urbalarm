# Status

Stand: 2026-12-06

## Aktuelle Phase

Phase 3 (Scanner + Bildschirm-Erkennung) umgesetzt, der Praxistest auf dem Gerät steht noch aus:
gedruckten Code und abfotografierten Code auf einem zweiten Bildschirm scannen, Messwerte
vergleichen (`adb logcat -s urbalarm.scan`), Grenzwerte in `LivenessThresholds` bei Bedarf
anpassen. Danach Phase 4, Alarme.

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [x] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [~] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung (Code fertig, Praxistest offen)
- [ ] 4. Alarme: Liste, Editor, Planung, Sperrfrist-Regeln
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

- Der PDF-Export ist auf dem Motorola Signature geprüft (2026-12-06): Layout korrekt, alle Codes
  inkl. Master per `zbarimg` lesbar. Einen Unit-Test gibt es dafür nicht, weil Robolectric
  `PdfDocument` nicht ausführen kann.
- Auf dem Testgerät sind die Test-Orte "Küche" und "Bad" angelegt, das Test-PDF liegt in
  `Download/urbalarm-codes.pdf`. Vor dem echten Einsatz neu erzeugen oder löschen.
- In Phase 4: Löschen und Neuerzeugen von Codes in der Sperrfrist sperren. Sonst könnte man abends
  einfach Orte löschen und den Alarm so verkürzen.
- Die Orte des Nutzers: Küche, Wohnzimmer, Bad, Balkon (auch als Vorschläge im Dialog hinterlegt).

- Annahmen aus dem Plan, die der Nutzer noch ändern kann: max. 3 Strafcodes, Wach-Check nach
  5 min, Früh-wach-Fenster 60 min, Standort-Radius 1 km, Backup passwortverschlüsselt,
  Package `de.urbalarm`.
- Remotes `forgejo` und `github` sind noch nicht eingerichtet (erst bei der ersten Push-Anweisung).
