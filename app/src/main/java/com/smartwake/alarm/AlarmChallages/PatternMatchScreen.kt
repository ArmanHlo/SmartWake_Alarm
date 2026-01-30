package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

/* ---------------- PATTERN MATCH ---------------- */

@Composable
fun PatternMatchScreen(
    onSuccess: () -> Unit,
    difficulty: Int = 4
) {

    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow)

    var pattern by remember { mutableStateOf(generatePattern(difficulty)) }
    var userInput by remember { mutableStateOf(emptyList<Int>()) }
    var highlightIndex by remember { mutableStateOf(-1) }
    var showPattern by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }

    /* ---------- FLASH PATTERN ---------- */

    LaunchedEffect(pattern) {

        showPattern = true
        userInput = emptyList()
        error = false

        delay(400)

        pattern.forEach { value ->
            highlightIndex = value
            delay(500)
            highlightIndex = -1
            delay(200)
        }

        showPattern = false
    }

    /* ---------- USER TAP ---------- */

    fun handleTap(index: Int) {

        if (showPattern) return

        val newInput = userInput + index
        userInput = newInput

        if (pattern.take(newInput.size) != newInput) {
            error = true
            pattern = generatePattern(difficulty)
            return
        }

        if (newInput.size == pattern.size) {
            onSuccess()
        }
    }

    /* ---------- UI ---------- */

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Pattern Match", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(24.dp))

        Column {
            for (row in 0..1) {
                Row {
                    for (col in 0..1) {
                        val index = row * 2 + col
                        val active = highlightIndex == index

                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .padding(8.dp)
                                .background(
                                    if (active) Color.White else colors[index],
                                    CircleShape
                                )
                                .clickable { handleTap(index) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (showPattern) {
            Text("Watch the pattern...")
        }

        if (error) {
            Text(
                "Wrong! Try again",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/* ---------------- PREVIEW ---------------- */

@Preview(showBackground = true)
@Composable
fun PatternMatchPreview() {
    PatternMatchScreen(onSuccess = {})
}

/* ---------------- GENERATOR ---------------- */

fun generatePattern(length: Int): List<Int> {
    return List(length) { Random.nextInt(0, 4) }
}
