package de.urbalarm.screenshots

// Einheitliches Gerät für alle README-Screenshots (deutsch, Pixel-ähnliches Format, dunkles Theme).
internal const val SCREENSHOT_QUALIFIERS = "de-rDE-w411dp-h891dp-night-xxhdpi"
internal const val SCREENSHOT_SDK = 35

// Tests laufen im Modulordner app/, die Bilder sollen aber in docs/screenshots im Repo-Root landen.
internal fun screenshotPath(name: String) = "../docs/screenshots/$name.png"
