package com.smartwake.alarm.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.smartwake.alarm.AlarmChallages.MathQuestionGenerator

@Composable
fun ChallengeScreen(
    difficulty: Int = 1,
    requiredCorrect: Int = 3,
    onSolved: () -> Unit
) {

    var question by remember {
        mutableStateOf(MathQuestionGenerator.generate(difficulty))
    }

    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var correctCount by remember { mutableStateOf(0) }

    val focusManager = LocalFocusManager.current

    // 🚫 Disable back button (anti-cheat)
    BackHandler(enabled = true) {}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Solve to Stop Alarm",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = correctCount / requiredCorrect.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = question.question,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = input,
            onValueChange = {
                if (it.length <= 5) input = it
            },
            label = { Text("Your Answer") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {

                focusManager.clearFocus()

                if (input.toIntOrNull() == question.answer) {

                    correctCount++
                    input = ""
                    error = false

                    if (correctCount >= requiredCorrect) {
                        onSolved()
                        return@Button
                    }

                    question = MathQuestionGenerator.generate(difficulty)

                } else {
                    error = true
                    input = ""
                    question = MathQuestionGenerator.generate(difficulty)
                }
            }
        ) {
            Text("Submit")
        }

        if (error) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Wrong answer! Try again.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Solved: $correctCount / $requiredCorrect",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/* ---------------- PREVIEW ---------------- */

@Preview(showBackground = true)
@Composable
fun ChallengeScreenPreview() {
    MaterialTheme {
        ChallengeScreen(onSolved = {})
    }
}
