# Status

Stand: 2026-12-20

## Aktuelle Phase

Alle 14 Phasen umgesetzt. Phase 14: README überarbeitet, Signatur-Konfiguration,
GitHub-Release-Workflow, Skripte für Keystore, GitHub-Secrets, Forgejo-Release und Aufräumen der
Actions (`docs/RELEASE.md`). Release-Build mit R8 am Gerät geprüft. Remotes eingerichtet,
Signatur-Keystore unter `~/.config/urbalarm`, Secrets im GitHub-Repo.

Auf dem Testgerät läuft zurzeit ein Debug-Build von 0.1.1 (Debug-Schlüssel, Daten bleiben bei
Updates erhalten).

In 0.1.1 behoben: Jeder Scan wurde als „zu ungenau“ abgelehnt, weil die Belichtungssperre auf
dem Motorola nicht greift (siehe DECISIONS.md), am Gerät bestätigt.

Release-Stand: Es gibt noch kein Release. Die Läufe für v0.1.0 und v0.1.1 hingen mit
`OutOfMemoryError: Metaspace` (Grenze aus gradle.properties) und wurden nach 6 Stunden
abgebrochen. Der Workflow hat jetzt eigene Speicherwerte, getrennte Schritte und ein Zeitlimit.
Ein Lauf für v0.1.2 (noch mit ML Kit) wurde absichtlich abgebrochen, alle Tags sind gelöscht.
Das erste Release kommt später mit ZXing, nach dem Gerätetest (Vorschlag: v0.1.3).

Historie am 2026-12-20 umgeschrieben: Autor und Committer aller Commits sind jetzt
info@urbantke-media.de (lokal per `git config user.email` gesetzt). Weil GitHub alte Commits
noch eine Weile per SHA ausliefert, wurde das GitHub-Repo danach gelöscht, leer neu angelegt
und öffentlich geschaltet. Die Signatur-Secrets wurden neu eingespielt
(`scripts/upload-github-secrets.sh`). Forgejo war nicht erreichbar, der Force-Push dorthin
steht noch aus. Backup des alten Stands: `~/.config/urbalarm/urbalarm-vor-email-umschreibung.bundle`.

Vorbereitung der Veröffentlichung (DECISIONS.md, 2026-12-20): Lizenz GPL-3.0 (`LICENSE`),
Code-Erkennung von ML Kit auf ZXing umgestellt (`QrFrameDecoder`, mit Testbildern geprüft,
am Gerät noch nicht), Bildschirm „Open-Source-Lizenzen“ in den Einstellungen, README mit
Lizenz, Datenschutz und Haftung. Offen: ZXing-Scan am Gerät mit den gedruckten Codes prüfen,
danach ein Release mit ZXing bauen.

## Phasen

- [x] 1. Gerüst: Git, Gradle, Theme, Navigation, CLAUDE.md, docs, Roborazzi-Screenshots
- [x] 2. Codes: anlegen, umbenennen, neu erzeugen, QR-Anzeige, PDF-Export inkl. Master-Code
- [x] 3. Scanner + Bildschirm-Erkennung inkl. Kalibrierung (Papier am Gerät geprüft, Grenzwerte noch ohne Messdaten)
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
- [x] 14. README-Feinschliff, Release-Workflows, Keystore (Keystore selbst noch nicht angelegt)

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
  wenig der Betrieb vor dem ersten Entsperren.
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
- Remotes (seit 2026-12-07): `github` = https://github.com/niklas-urbantke/urbalarm (privat),
  `forgejo` = http://localhost:3000/niklas.urbantke/urbalarm.git
- Wechsel vom Debug-Schlüssel auf den echten Release-Keystore erfordert eine Neuinstallation, die
  App-Daten gehen dabei verloren. Vorher ein Backup erstellen und danach einspielen, sonst sind
  die Geheimnisse der aufgehängten Codes weg.
