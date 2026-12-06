# Status

Stand: 2026-12-06

## Aktuelle Phase

Phase 3 (Scanner + Bildschirm-Erkennung) umgesetzt, der Praxistest auf dem Gerät steht noch aus:
gedruckten Code und abfotografierten Code auf einem zweiten Bildschirm scannen, Messwerte
vergleichen (`adb logcat -s urbalarm.scan`), Grenzwerte in `LivenessThresholds` bei Bedarf
anpassen. Phase 5 und 6 (Klingeln + Zustandsmaschine) umgesetzt, gemeinsam, weil sich Klingeln ohne
Abschalten über die Codes nicht sicher testen lässt. Ein einfacher Probealarm (Play-Symbol in der
Alarmliste, mit Abbrechen-Knopf) ist schon dabei. Gerätetest steht aus. Als Nächstes: Phase 7,
Guard Stufe 1 (Activity holt sich zurück, Boot-Resume mit dauerhaftem ActiveRunStore,
Wächter-Alarm, Uhrzeit-Schutz).

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [x] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [~] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung (Code fertig, Praxistest offen)
- [x] 4. Alarme: Liste, Editor, Planung, Sperrfrist-Regeln
- [x] 5. Klingeln: Receiver, Foreground Service, Full-Screen-Activity, Lautsprecher-Zwang
- [x] 6. Zustandsmaschine mit Route, Cooldown, Strafcodes, Schritten, Master-Code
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
- Der laufende Weckvorgang liegt noch im Speicher (`InMemoryActiveRunStore`). Ein Neustart des
  Handys beendet ihn. Wird in Phase 7 durch einen dauerhaften Speicher ersetzt.
- Laufzeit-Berechtigungen (Benachrichtigungen, Bewegungsdaten) fragt vorerst `MainActivity` beim
  Start ab. Der Einrichtungsassistent (Phase 12) ersetzt das.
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
  Lautstärke bei jeder Änderung zurück. Noch offen in Phase 7: dauerhafter ActiveRunStore,
  Boot-Resume, Wächter-Alarm, Uhrzeit-Schutz.
- Die Benachrichtigungsleiste bleibt während des Alarms erreichbar, der Wächter holt den
  Bildschirm aber sofort zurück. Das Schließen der Leiste übernimmt der Accessibility-Service.
- Die Orte des Nutzers: Küche, Wohnzimmer, Bad, Balkon (auch als Vorschläge im Dialog hinterlegt).
  Der Balkon soll "Nie als erster Ort" bekommen (Menü am Ort im Codes-Tab).

- Annahmen aus dem Plan, die der Nutzer noch ändern kann: max. 3 Strafcodes, Wach-Check nach
  5 min, Früh-wach-Fenster 60 min, Standort-Radius 1 km, Backup passwortverschlüsselt,
  Package `de.urbalarm`.
- Remotes `forgejo` und `github` sind noch nicht eingerichtet (erst bei der ersten Push-Anweisung).
