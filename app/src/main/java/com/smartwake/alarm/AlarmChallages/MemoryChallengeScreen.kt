package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/* ---------------- MEMORY SCREEN ---------------- */

@Composable
fun MemoryChallengeScreen(
    onSuccess: () -> Unit,
    difficulty: Int = 4 // number length
) {

    var sequence by remember { mutableStateOf(generateSequence(difficulty)) }
    var showSequence by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    /* ---------- SHOW SEQUENCE ---------- */

    LaunchedEffect(sequence) {
        showSequence = true
        delay(3000)
        showSequence = false
        error = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Memory Challenge",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        if (showSequence) {

            Text(
                sequence,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

        } else {

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Enter numbers") },
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (input == sequence) {
                        onSuccess()
                    } else {
                        error = true
                        input = ""
                        sequence = generateSequence(difficulty)
                    }
                }
            ) {
                Text("Submit")
            }

            if (error) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Wrong! Try again",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/* ---------------- PREVIEW ---------------- */

@Preview(showBackground = true)
@Composable
fun MemoryChallengePreview() {
    MemoryChallengeScreen(onSuccess = {})
}

/* ---------------- GENERATOR ---------------- */

fun generateSequence(length: Int = 4): String {
    return List(length) { Random.nextInt(0, 9) }.joinToString("")
}
