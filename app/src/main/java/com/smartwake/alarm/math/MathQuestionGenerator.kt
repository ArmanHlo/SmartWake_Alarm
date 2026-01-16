package com.smartwake.alarm.math

import kotlin.random.Random

data class MathQuestion(
    val question: String,
    val answer: Int
)

object MathQuestionGenerator {

    fun generate(): MathQuestion {
        val a = Random.nextInt(10, 50)
        val b = Random.nextInt(10, 50)
        return MathQuestion(
            question = "$a + $b = ?",
            answer = a + b
        )
    }
}
