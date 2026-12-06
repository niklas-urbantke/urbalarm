# Releases

## Einmalig vorbereiten

1. Keystore anlegen (außerhalb des Repos, `keystore.properties` steht in `.gitignore`):
   ```bash
   scripts/create-keystore.sh
   ```
   Keystore und `keystore.properties` sichern. Ohne sie lassen sich spätere Versionen nicht als
   Update über eine installierte App spielen.
2. Remotes einrichten (erst, wenn der Nutzer die Ziele nennt):
   ```bash
   git remote add forgejo http://127.0.0.1:3000/<owner>/urbalarm.git
   git remote add github git@github.com:<owner>/urbalarm.git
   ```
3. GitHub: Secrets für die Release-Action hinterlegen:
   ```bash
   scripts/upload-github-secrets.sh <owner>/urbalarm
   ```
4. Forgejo: API-Token (Berechtigung für Repository-Schreibzugriff) in
   `~/.config/urbalarm/forgejo-token` ablegen oder als `FORGEJO_TOKEN` exportieren.

## Ein Release bauen

1. Version in `app/build.gradle.kts` erhöhen (`versionName` und `versionCode`), README und
   `docs/STATUS.md` aktualisieren, committen.
2. Pushen (Ziel laut Nutzer).
3. GitHub: Tag `v<versionName>` pushen. Die Action `.github/workflows/release.yml` testet, baut
   die signierte APK und hängt sie ans Release. Danach aufräumen:
   ```bash
   scripts/cleanup-github-actions.sh <owner>/urbalarm
   ```
4. Forgejo: lokal bauen und hochladen, das Skript räumt die Build-Ausgaben danach selbst auf:
   ```bash
   scripts/forgejo-release.sh
   ```

## Hinweise

- Release-Builds laufen mit R8. ML Kit braucht dafür Keep-Regeln in `app/proguard-rules.pro`,
  sonst startet der Scanner nicht. Vor einem Release die verkleinerte APK einmal am Gerät
  starten und den Scanner öffnen.
- Die APK ist rund 27 MB groß, vor allem wegen des eingebauten ML-Kit-Modells.
