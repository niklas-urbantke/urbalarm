package de.urbalarm.adb

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.util.Log
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking

// Einstieg für "adb shell content call --uri content://de.urbalarm.adb --method BEFEHL --arg ARGUMENTE".
// Der Provider ist exportiert, damit die ADB-Shell ihn erreicht. Jeder Aufruf, der nicht von der
// Shell oder von Root kommt, wird abgewiesen, andere Apps kommen also nicht an diese Befehle.
class AdbCommandProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val caller = Binder.getCallingUid()
        if (caller != SHELL_UID && caller != ROOT_UID) {
            Log.w(LOG_TAG, "Abgewiesener Aufruf von UID $caller")
            throw SecurityException("Nur über adb shell erlaubt")
        }
        val handler = EntryPointAccessors.fromApplication(requireNotNull(context).applicationContext, AdbEntryPoint::class.java).commandHandler()
        // Binder-Thread: kurzes Blockieren ist hier in Ordnung, die Befehle sind schnell
        val output = runBlocking { handler.execute(AdbCommandParser.parse(method, arg)) }
        return Bundle().apply { putString(KEY_OUTPUT, output) }
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    private companion object {
        // Feste UIDs von Android: 2000 ist die ADB-Shell, 0 ist Root
        const val SHELL_UID = 2000
        const val ROOT_UID = 0
        const val KEY_OUTPUT = "output"
        const val LOG_TAG = "urbalarm.adb"
    }
}
