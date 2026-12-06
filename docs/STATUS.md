# Status

Stand: 2026-12-06

## Aktuelle Phase

Phase 1 (Gerüst) abgeschlossen. Als Nächstes: Phase 2, Codes verwalten und drucken.

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [ ] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [ ] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung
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

- Annahmen aus dem Plan, die der Nutzer noch ändern kann: max. 3 Strafcodes, Wach-Check nach
  5 min, Früh-wach-Fenster 60 min, Standort-Radius 1 km, Backup passwortverschlüsselt,
  Package `de.urbalarm`.
- Remotes `forgejo` und `github` sind noch nicht eingerichtet (erst bei der ersten Push-Anweisung).
