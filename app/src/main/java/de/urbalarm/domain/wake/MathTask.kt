package de.urbalarm.domain.wake

import kotlin.random.Random

// Kopfrechenaufgabe für Wach-Check und Früh-wach-Abschaltung. Schwer genug, dass man dafür
// wach sein muss, aber ohne Zettel lösbar.
data class MathTask(val left: Int, val right: Int, val operator: Operator) {

    enum class Operator(val symbol: String) { Plus("+"), Minus("−"), Times("×") }

    val answer: Int
        get() = when (operator) {
            Operator.Plus -> left + right
            Operator.Minus -> left - right
            Operator.Times -> left * right
        }

    fun isCorrect(input: Int?): Boolean = input == answer

    companion object {
        // Kleinere Ergebnisse wären zu leicht
        private const val MIN_RESULT = 20

        fun generate(random: Random): MathTask = when (Operator.entries.random(random)) {
            Operator.Plus -> MathTask(random.nextInt(23, 90), random.nextInt(23, 90), Operator.Plus)
            Operator.Minus -> {
                val a = random.nextInt(50, 140)
                MathTask(a, random.nextInt(17, a - MIN_RESULT + 1), Operator.Minus)
            }
            Operator.Times -> MathTask(random.nextInt(6, 13), random.nextInt(12, 20), Operator.Times)
        }
    }
}
