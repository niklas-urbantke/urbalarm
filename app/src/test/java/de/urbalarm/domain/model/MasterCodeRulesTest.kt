package de.urbalarm.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterCodeRulesTest {

    @Test
    fun `long phrase with punctuation is valid`() {
        assertTrue(MasterCodeRules.isValid("a-long-phrase-that's-easy-to-remember"))
    }

    @Test
    fun `too short or multi-line text is rejected`() {
        assertFalse(MasterCodeRules.isValid("kurz"))
        assertFalse(MasterCodeRules.isValid("erste-zeile-lang\nzweite-zeile"))
        assertFalse(MasterCodeRules.isValid("x".repeat(MasterCodeRules.MAX_LENGTH + 1)))
    }

    @Test
    fun `surrounding spaces do not count`() {
        assertFalse(MasterCodeRules.isValid("     kurz     "))
    }
}
