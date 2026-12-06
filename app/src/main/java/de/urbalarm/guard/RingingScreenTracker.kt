package de.urbalarm.guard

import javax.inject.Inject
import javax.inject.Singleton

// Merkt sich, ob der Klingel-Bildschirm gerade im Vordergrund ist.
@Singleton
class RingingScreenTracker @Inject constructor() {
    @Volatile
    var isInForeground: Boolean = false
}
