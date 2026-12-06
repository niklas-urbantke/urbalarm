# Entscheidungen

Ergänzungen und Abweichungen gegenüber `docs/PLAN.md`, neueste oben.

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
