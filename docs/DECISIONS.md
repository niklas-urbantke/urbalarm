# Entscheidungen

Ergänzungen und Abweichungen gegenüber `docs/PLAN.md`, neueste oben.

## 2026-12-20: GPL-3.0, ZXing statt ML Kit, Lizenz-Bildschirm
Vor der Veröffentlichung entschieden:
- Lizenz GNU GPL 3.0 (`LICENSE`). Änderungen und Weitergaben müssen wieder offen sein.
- ML Kit war die einzige nicht freie Abhängigkeit (ML Kit Terms of Service, Play-Services-Teile
  unter der Android SDK License) und schickt Nutzungsdaten an Google. Beides verträgt sich nicht
  mit der GPL und einer App, die nichts nach außen sendet. Die Code-Erkennung läuft jetzt mit
  ZXing (`QrFrameDecoder`), das schon für die Druckvorlagen im Projekt war. Gelesen wird die
  Helligkeitsebene des Kamerabilds ohne Drehung, ZXing findet Codes in jeder Lage. Den Bereich
  des Codes bilden die drei Suchmuster plus 20 % Rand, er dient der Bildschirm-Erkennung.
- Alle übrigen Bibliotheken stehen unter Apache 2.0, BSD-3 oder MIT und sind mit der GPL-3.0
  vereinbar. Der Bildschirm „Open-Source-Lizenzen“ (AboutLibraries, Liste wird beim Build aus den
  Abhängigkeiten erzeugt) erfüllt die Hinweispflichten bei der Weitergabe der APK.
- AboutLibraries ist für Java 21 kompiliert. Die App zielt weiter auf Java 17 (D8 übersetzt das),
  die Unit-Tests laufen deshalb in einer Java-21-JVM (`javaLauncher` in `app/build.gradle.kts`).
- Autor-Adresse aller Commits auf info@urbantke-media.de umgeschrieben.

## 2026-12-20: Release-Workflow mit eigenen Speicherwerten
Die ersten Release-Läufe (v0.1.0, v0.1.1) blieben nach `OutOfMemoryError: Metaspace` in Lint und
R8 hängen und wurden nach 6 Stunden abgebrochen. Ursache: die knappe Grenze aus
`gradle.properties`, die den Entwicklungsrechner schont. Der Workflow übergibt deshalb eigene
Werte (4 GB Heap, 1 GB Metaspace), trennt Tests und Release-Build und hat ein Zeitlimit von
45 Minuten. Die Tags v0.1.0 und v0.1.1 wurden gelöscht, das erste Release ist v0.1.2.

## 2026-12-07: Bildschirm-Erkennung ohne zuverlässige Belichtungssperre
Auf dem Motorola Signature (Android 17) greift die Belichtungssperre (AE-Lock über Camera2-Interop)
nicht: Die Automatik gleicht das Lampenlicht sofort aus. Mit der alten Regel "unklar zählt nie
als bestanden" lehnte die App dadurch jeden Scan als "zu ungenau" ab, auch den Master-Code.
Neue Auswertung in `LivenessEvaluator`:
1. Wirkt die Lampe deutlich (Sperre greift): Reflexionstest wie bisher.
2. Wirkt sie kaum (Automatik regelt nach): Kontrastvergleich ohne und mit Lampe. Papier behält
   seinen Kontrast, bei einem Display hellt die spiegelnde Glasscheibe Schwarz auf
   (`contrastDrop`, Grenze 25 %).
3. "Unklar" nur noch bei zu wenig Grundkontrast (zu dunkel, unscharf, unter 25 %).
Die Pixelraster-Prüfung bleibt in beiden Fällen. Die Grenzwerte sind noch nicht mit echten
Messwerten vom Gerät abgeglichen, der Mitschnitt riss ab. Am Gerät bestätigt: gedruckte Codes
werden jetzt erkannt, Kalibrierung klappt.

## 2026-12-06: Wie die Sperre Stufe 2 Seiten erkennt
Der Bedienungshilfe-Dienst greift nur ein, wenn ein Alarm läuft oder eine Sperrfrist aktiv ist.
Während eines Alarms gilt: Systemoberfläche (Leiste, Power-Menü) schließen, jede andere App durch
den Klingel-Bildschirm ersetzen. Ausnahmen sind Berechtigungsdialog und Tastatur. In der
Sperrfrist wird nur in den Einstellungen-Apps eingegriffen, und zwar, sobald auf dem Bildschirm
"urbalarm" steht (App-Info, Bedienungshilfe-Seite, Administrator-Seite, leider auch die App-Liste,
wenn urbalarm sichtbar ist) oder die Seite "Datum und Uhrzeit" offen ist. Die Erkennung über
sichtbaren Text ist robuster als über Klassennamen, die jeder Hersteller anders vergibt.

## 2026-12-06: "Nie als erster Ort" pro Ort
Wunsch des Nutzers: Der Balkon soll nie als Erstes kommen, damit der Alarm draußen nicht die
Nachbarn weckt. Umsetzung als Markierung pro Ort (`Station.neverFirst`, Room-Version 4). Ein so
markierter Ort steht nie am Anfang der Route und wird auch nie als Strafcode eingeschoben, weil
man in beiden Fällen klingelnd dorthin läuft. Sind alle Orte markiert, wird die Markierung
ignoriert. Restfall: Sind alle 3 Strafcodes aufgebraucht und der Cooldown läuft vor einem
markierten Ort ab, klingelt es auf dem Weg dorthin.

## 2026-12-06: Druckvorlage mit 7 x 7 cm, eigener Master-Text
- Auf Wunsch des Nutzers ist jeder QR-Code exakt 7 x 7 cm groß, mit Ortsname darüber und Hinweis
  darunter. Pro A4-Seite passen 6 Codes (2 x 3), das Raster wird in `PrintSheetLayout` aus den
  Maßen berechnet. Der Master-Code steht nicht mehr auf einer eigenen Seite, sondern als letzter
  Eintrag im Raster, damit möglichst wenig Papier verbraucht wird. Er ist an der Beschriftung
  "Master-Code (Notausgang)" erkennbar und wird einfach ausgeschnitten.
- Der Master-Code kann statt des Zufallsgeheimnisses einen eigenen Text enthalten (mindestens
  12 Zeichen, keine Zeilenumbrüche). Der Text wird nur in der App eingegeben und liegt nur auf dem
  Gerät, bewusst nie im Repo, weil das Repo veröffentlicht werden soll.

## 2026-12-06: Bildschirm-Erkennung über den Reflexionskontrast
Statt drei getrennter Detektoren (Taschenlampe, Moiré, Glanz) gibt es zwei Signale:
1. Reflexionstest: Belichtung und Weißabgleich einfrieren, je ein Bild ohne und mit Lampe.
   Papier: Weiß wird viel heller, Schwarz kaum (Kontrastverhältnis nahe 1). Display: Die
   Glasscheibe spiegelt überall gleich, Schwarz und Weiß werden gleich viel heller (Verhältnis
   nahe 0). Ein Glanzfleck senkt genau dieses Verhältnis, ein eigener Glanz-Detektor ist daher
   unnötig. Helle und dunkle Module werden pro Bild per Otsu getrennt, leichtes Verwackeln stört
   so nicht.
2. Feinstruktur der weißen Flächen (Pixelraster, Moiré).
Wirkt die Lampe kaum (zu weit weg, selbstleuchtendes Display), ist das Ergebnis "unklar" und
zählt nie als bestanden. Kalibrierung pro Ausdruck verschiebt die Grenzwerte, aber nie unter feste
Untergrenzen. Grenze der Methode: Ein Ausdruck neben dem Bett besteht den Test, dagegen hilft die
Schrittzähler-Pflicht (Phase 6).

## 2026-12-06: compileSdk 37.2, targetSdk 36
Die aktuellen AndroidX-Bibliotheken (Compose BOM 2026.12, core-ktx 1.19) verlangen compileSdk 37.1
oder neuer. targetSdk bleibt auf 36, bis die Verhaltensänderungen von Android 17 geprüft sind.
minSdk 33 (Android 13) wie geplant.

## 2026-12-06: Kotlin 2.4.21 statt 2.5
Hilt 2.61 kann die Kotlin-Metadaten der Version 2.5 noch nicht lesen
(`maximum supported version is 2.4.0`). Sobald Hilt das unterstützt, kann Kotlin angehoben werden.

## 2026-12-06: Roborazzi schon ab Phase 1
Damit die README von Anfang an echte Screenshots hat, werden die Screens per Roborazzi auf der
JVM gerendert (`./gradlew recordRoborazziDebug`), Ausgabe in `docs/screenshots/`.

## 2026-12-06: Stil-Regel in Compose
Compose kennt kein CSS. Die Regel "keine Inline-Styles" wird so umgesetzt: Farben, Typografie,
Abstände und Formen liegen ausschließlich in `ui/theme/`, Texte in `strings.xml`.
