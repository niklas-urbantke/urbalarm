package de.urbalarm.guard

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import de.urbalarm.R

// Geräteadministrator ohne eigene Rechte. Solange er aktiv ist, lässt sich urbalarm nicht
// deinstallieren. Das Deaktivieren blockt in der Sperrfrist der Bedienungshilfe-Dienst.
class UninstallAdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        context.getString(R.string.admin_disable_warning)
}
