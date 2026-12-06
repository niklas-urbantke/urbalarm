package de.urbalarm.domain.security

import java.security.SecureRandom

fun interface SecretGenerator {
    fun newSecret(): String
}

// 128 Bit aus SecureRandom, als Hex-String. Lang genug, dass niemand einen Code nachbaut.
class SecureRandomSecretGenerator(
    private val random: SecureRandom = SecureRandom(),
) : SecretGenerator {

    override fun newSecret(): String {
        val bytes = ByteArray(SECRET_BYTES)
        random.nextBytes(bytes)
        return bytes.joinToString(separator = "") { "%02x".format(it) }
    }

    private companion object {
        const val SECRET_BYTES = 16
    }
}
