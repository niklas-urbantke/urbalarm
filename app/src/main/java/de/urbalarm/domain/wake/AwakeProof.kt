package de.urbalarm.domain.wake

import kotlin.random.Random

// Nachweis für "früh wach": eine Zeichenkette, die man exakt abtippen muss, und ein fester Satz.
// Verwechselbare Zeichen wie 0/O oder 1/l/I kommen nicht vor.
class AwakeProof(val characters: String) {

    // Leerzeichen sind egal, Groß- und Kleinschreibung nicht
    fun matches(input: String): Boolean = input.filterNot(Char::isWhitespace) == characters

    // In Fünfergruppen angezeigt, damit man beim Abtippen nicht verrutscht
    val grouped: String get() = characters.chunked(GROUP_SIZE).joinToString(" ")

    companion object {
        const val LENGTH = 40
        const val PHRASE = "I AM AWAKE"
        private const val GROUP_SIZE = 5
        private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789#+-*?!"

        fun generate(random: Random): AwakeProof = AwakeProof(String(CharArray(LENGTH) { ALPHABET[random.nextInt(ALPHABET.length)] }))

        fun phraseMatches(input: String): Boolean = input.trim().equals(PHRASE, ignoreCase = true)
    }
}
