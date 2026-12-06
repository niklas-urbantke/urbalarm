package de.urbalarm.data.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

// Verschlüsselt Backups mit einem Passwort: PBKDF2 leitet den Schlüssel ab, AES-GCM verschlüsselt
// und erkennt dabei auch jede nachträgliche Veränderung der Datei.
class BackupCodec(private val random: SecureRandom = SecureRandom()) {

    class WrongPasswordException : Exception()
    class InvalidFormatException : Exception()

    @Serializable
    private data class Envelope(
        val format: String,
        val version: Int,
        val iterations: Int,
        val salt: String,
        val iv: String,
        val data: String,
    )

    fun encrypt(plain: ByteArray, password: CharArray): ByteArray {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, deriveKey(password, salt, ITERATIONS), GCMParameterSpec(TAG_BITS, iv))
        }
        val envelope = Envelope(FORMAT, VERSION, ITERATIONS, encode(salt), encode(iv), encode(cipher.doFinal(plain)))
        return json.encodeToString(envelope).toByteArray()
    }

    fun decrypt(file: ByteArray, password: CharArray): ByteArray {
        val envelope = runCatching { json.decodeFromString<Envelope>(file.decodeToString()) }.getOrNull()
            ?.takeIf { it.format == FORMAT && it.version == VERSION }
            ?: throw InvalidFormatException()
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, deriveKey(password, decode(envelope.salt), envelope.iterations), GCMParameterSpec(TAG_BITS, decode(envelope.iv)))
        }
        return try {
            cipher.doFinal(decode(envelope.data))
        } catch (_: AEADBadTagException) {
            // Falsches Passwort und veränderte Datei sehen für GCM gleich aus
            throw WrongPasswordException()
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, iterations, KEY_BITS)
        val bytes = SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    private fun encode(bytes: ByteArray) = Base64.getEncoder().encodeToString(bytes)
    private fun decode(text: String) = runCatching { Base64.getDecoder().decode(text) }.getOrElse { throw InvalidFormatException() }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        private const val FORMAT = "urbalarm-backup"
        private const val VERSION = 1
        private const val KDF = "PBKDF2WithHmacSHA256"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val ITERATIONS = 210_000
        private const val KEY_BITS = 256
        private const val TAG_BITS = 128
        private const val SALT_BYTES = 16
        private const val IV_BYTES = 12
        private val json = Json { ignoreUnknownKeys = true }
    }
}
