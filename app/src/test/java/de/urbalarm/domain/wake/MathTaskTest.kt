package de.urbalarm.domain.wake

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathTaskTest {

    @Test
    fun `answers are computed correctly`() {
        assertTrue(MathTask(37, 48, MathTask.Operator.Plus).isCorrect(85))
        assertTrue(MathTask(91, 27, MathTask.Operator.Minus).isCorrect(64))
        assertTrue(MathTask(9, 14, MathTask.Operator.Times).isCorrect(126))
        assertFalse(MathTask(9, 14, MathTask.Operator.Times).isCorrect(125))
        assertFalse(MathTask(9, 14, MathTask.Operator.Times).isCorrect(null))
    }

    @Test
    fun `generated tasks stay positive and not trivial`() {
        repeat(500) { seed ->
            val task = MathTask.generate(Random(seed))
            assertTrue(task.toString(), task.answer > 0)
            assertTrue(task.toString(), task.answer >= 20)
        }
    }
}
