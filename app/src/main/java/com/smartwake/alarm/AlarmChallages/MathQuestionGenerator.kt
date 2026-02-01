package com.smartwake.alarm.AlarmChallages

import kotlin.random.Random

data class MathQuestion(
    val question: String,
    val answer: Int
)

object MathQuestionGenerator {

    fun generate(): MathQuestion {

        // ✅ generate three 2-digit numbers (10–99)
        val a = Random.nextInt(10, 100)
        val b = Random.nextInt(10, 100)
        val c = Random.nextInt(10, 100)

        val answer = a + b + c

        val question = "$a + $b + $c = ?"

        return MathQuestion(
            question = question,
            answer = answer
        )
    }
}
