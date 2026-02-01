package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun MathChallengeScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    var question by remember { mutableStateOf(MathQuestionGenerator.generate()) }
    var userAnswer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {

            Text(
                text = "Solve to stop alarm",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = question.question,
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = userAnswer,
                onValueChange = {
                    userAnswer = it
                    error = false
                },
                label = { Text("Your Answer") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                isError = error
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val answer = userAnswer.toIntOrNull()
                    if (answer == question.answer) {
                        onSuccess()
                    } else {
                        error = true
                        userAnswer = ""
                        question = MathQuestionGenerator.generate()
                    }
                }
            ) {
                Text("Submit")
            }

            if (error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Wrong answer! Try again.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    // ❌ user gives up → alarm resumes
                    onFailure()
                }
            ) {
                Text("Give up")
            }
        }
    }
}
