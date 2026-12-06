package de.urbalarm.ui.theme

import androidx.compose.ui.graphics.Color

// Basispalette: dunkel und kontrastreich, damit man sie verschlafen noch gut lesen kann.
internal object Palette {
    val Night = Color(0xFF0B0D10)
    val NightRaised = Color(0xFF15181D)
    val NightHigh = Color(0xFF20242B)
    val Outline = Color(0xFF3A404A)
    val Snow = Color(0xFFF5F7FA)
    val Mist = Color(0xFFB4BCC8)

    val Amber = Color(0xFFFFB300)
    val AmberDeep = Color(0xFF3D2B00)
    val Teal = Color(0xFF4DD0C4)
    val TealDeep = Color(0xFF00332F)

    // Signalfarben für den klingelnden Alarm
    val Alarm = Color(0xFFFF3D00)
    val AlarmDeep = Color(0xFF4A1200)
    val Calm = Color(0xFF2E7D32)
    // Helleres Grün für Text und Symbole auf dunklem Grund
    val CalmBright = Color(0xFF66BB6A)
    val CalmDeep = Color(0xFF0E2A10)

    val Error = Color(0xFFFF6B6B)
    val ErrorDeep = Color(0xFF4A0F0F)
}
