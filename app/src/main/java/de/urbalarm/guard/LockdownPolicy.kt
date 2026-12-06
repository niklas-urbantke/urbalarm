package de.urbalarm.guard

// Entscheidet, was der Bedienungshilfe-Dienst bei einem Fensterwechsel tut. Reines Kotlin, damit
// sich die Regeln ohne Gerät testen lassen.
object LockdownPolicy {

    enum class Action { None, DismissSystemUi, BringRingingToFront, LeaveScreen }

    data class Context(
        val ownPackage: String,
        val isRunActive: Boolean,
        val isLockWindow: Boolean,
    )

    data class Screen(
        val packageName: String,
        // Nur in den Einstellungen relevant und nur dann ermittelt, das Durchsuchen kostet Zeit
        val mentionsOwnApp: Boolean = false,
        val isDateTimeSettings: Boolean = false,
    )

    // Fenster, die während eines Alarms erlaubt bleiben müssen: die App selbst, der
    // Berechtigungsdialog (Kamera beim ersten Klingeln) und die Tastatur
    private val alwaysAllowedPrefixes = listOf(
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.google.android.inputmethod",
        "com.android.inputmethod",
    )

    private val systemUiPackages = setOf("com.android.systemui")
    private val settingsPackages = setOf("com.android.settings", "com.motorola.settings", "com.google.android.settings")

    fun decide(context: Context, screen: Screen): Action {
        val pkg = screen.packageName
        if (pkg == context.ownPackage || alwaysAllowedPrefixes.any { pkg.startsWith(it) }) return Action.None

        if (context.isRunActive) {
            // Benachrichtigungsleiste, Schnelleinstellungen, Power-Menü
            if (pkg in systemUiPackages) return Action.DismissSystemUi
            return Action.BringRingingToFront
        }

        if (context.isLockWindow && pkg in settingsPackages && (screen.mentionsOwnApp || screen.isDateTimeSettings)) {
            return Action.LeaveScreen
        }
        return Action.None
    }

    fun isSettingsPackage(packageName: String) = packageName in settingsPackages
}
