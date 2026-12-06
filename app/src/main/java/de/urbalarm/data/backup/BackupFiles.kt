package de.urbalarm.data.backup

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.domain.backup.BackupSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

// Liest und schreibt verschlüsselte Backup-Dateien über das Storage Access Framework.
class BackupFiles @Inject constructor(@ApplicationContext private val context: Context) {

    private val codec = BackupCodec()

    suspend fun write(uri: Uri, snapshot: BackupSnapshot, password: CharArray) = withContext(Dispatchers.IO) {
        val file = codec.encrypt(BackupRecords.encode(snapshot), password)
        val output = context.contentResolver.openOutputStream(uri) ?: error("Datei lässt sich nicht öffnen")
        output.use { it.write(file) }
    }

    // Wirft BackupCodec.WrongPasswordException oder InvalidFormatException
    suspend fun read(uri: Uri, password: CharArray): BackupSnapshot = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri) ?: error("Datei lässt sich nicht öffnen")
        val file = input.use { it.readBytes() }
        BackupRecords.decode(codec.decrypt(file, password))
    }
}
