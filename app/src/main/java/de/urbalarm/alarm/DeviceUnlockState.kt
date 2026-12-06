package de.urbalarm.alarm

import android.content.Context
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// Nach einem Neustart ist der normale App-Speicher (Datenbank, DataStore) erst lesbar, wenn das
// Handy einmal entsperrt wurde. Bis dahin gilt nur der geräteverschlüsselte Speicher.
class DeviceUnlockState @Inject constructor(@ApplicationContext private val context: Context) {
    val isUnlocked: Boolean get() = context.getSystemService(UserManager::class.java).isUserUnlocked
}
