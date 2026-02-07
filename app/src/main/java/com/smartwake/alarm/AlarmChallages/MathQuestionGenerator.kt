package com.smartwake.alarm.AlarmChallages

import kotlin.random.Random

data class MathQuestion(
    val question: String,
    val answer: Int
)

object MathQuestionGenerator {

    fun generate(): MathQuestion {

        val a = Random.nextInt(10, 100)
        val b = Random.nextInt(10, 100)

        val answer = a + b

        val question = "$a + $b = ?"

        return MathQuestion(
            question = question,
            answer = answer
        )
    }
}
