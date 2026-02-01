package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MemoryChallengeScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    val pattern = remember { List(4) { Random.nextInt(0, 4) } }

    var showIndex by remember { mutableStateOf(-1) }
    var userInput by remember { mutableStateOf(listOf<Int>()) }
    var showingPattern by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }

    // 🔹 Show pattern sequence
    LaunchedEffect(Unit) {
        delay(500)
        for (index in pattern) {
            showIndex = index
            delay(600)
            showIndex = -1
            delay(300)
        }
        showingPattern = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (showingPattern) "Memorize the pattern" else "Repeat the pattern",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        // 🔹 Pattern display (visual memory)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            if (showIndex == index) Color.Yellow else Color.Gray,
                            RoundedCornerShape(12.dp)
                        )
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // 🔹 User input area
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.Blue, RoundedCornerShape(14.dp))
                        .clickable(enabled = !showingPattern) {

                            userInput = userInput + index

                            val currentStep = userInput.lastIndex
                            if (pattern[currentStep] != index) {
                                error = true
                                onFailure()
                            } else if (userInput.size == pattern.size) {
                                onSuccess()
                            }
                        }
                )
            }
        }

        if (error) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Wrong pattern! Alarm resumed.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = onFailure) {
            Text("Give up")
        }
    }
}
