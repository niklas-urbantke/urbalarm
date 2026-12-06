package de.urbalarm.widget

import androidx.glance.unit.ColorProvider
import de.urbalarm.ui.theme.Palette

// Farben des Widgets aus derselben Palette wie die App. Das Widget ist wie die App immer dunkel.
internal object WidgetColors {
    val background = ColorProvider(Palette.NightRaised)
    val title = ColorProvider(Palette.Mist)
    val time = ColorProvider(Palette.Snow)
    val accent = ColorProvider(Palette.Amber)
    val muted = ColorProvider(Palette.Mist)
}
