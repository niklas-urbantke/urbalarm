package de.urbalarm.data.directboot

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// SharedPreferences im geräteverschlüsselten Speicher. Der ist schon direkt nach dem Booten
// lesbar, noch bevor das Handy das erste Mal entsperrt wurde.
@Singleton
class DeviceProtectedPrefs @Inject constructor(@ApplicationContext context: Context) {

    val prefs: SharedPreferences = context.createDeviceProtectedStorageContext()
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private companion object {
        const val FILE_NAME = "urbalarm_device_protected"
    }
}
