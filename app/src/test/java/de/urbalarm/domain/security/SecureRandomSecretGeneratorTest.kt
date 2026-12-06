package de.urbalarm.domain.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureRandomSecretGeneratorTest {

    private val generator = SecureRandomSecretGenerator()

    @Test
    fun `secret has 128 bit as lowercase hex`() {
        val secret = generator.newSecret()
        assertEquals(32, secret.length)
        assertTrue(secret.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `secrets do not repeat`() {
        val secrets = List(1_000) { generator.newSecret() }.toSet()
        assertEquals(1_000, secrets.size)
    }
}
