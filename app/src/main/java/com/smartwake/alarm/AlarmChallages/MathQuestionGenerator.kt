package com.smartwake.alarm.AlarmChallages

import kotlin.random.Random

data class MathQuestion(
    val question: String,
    val answer: Int
)

object MathQuestionGenerator {

    fun generate(level: Int = 1): MathQuestion {

        val max = when (level) {
            1 -> 10
            2 -> 25
            3 -> 50
            else -> 10
        }

        val a = Random.nextInt(1, max)
        val b = Random.nextInt(1, max)

        return when (Random.nextInt(4)) {

            0 -> MathQuestion("$a + $b = ?", a + b)

            1 -> MathQuestion("$a - $b = ?", a - b)

            2 -> MathQuestion("$a × $b = ?", a * b)

            else -> {
                val product = a * b
                MathQuestion("$product ÷ $a = ?", b)
            }
        }
    }
}
