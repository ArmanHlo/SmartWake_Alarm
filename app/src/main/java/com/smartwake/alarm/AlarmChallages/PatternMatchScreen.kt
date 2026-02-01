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

/* ============================================================
   PATTERN MATCH (SIMON GAME STYLE)
   ============================================================ */

@Composable
fun PatternMatchScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit,
    difficulty: Int = 4
) {

    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow)

    var pattern by remember { mutableStateOf(generatePattern(difficulty)) }
    var userIndex by remember { mutableStateOf(0) }

    var highlightIndex by remember { mutableStateOf(-1) }
    var playingPattern by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }

    // trigger restart safely
    var restartKey by remember { mutableStateOf(0) }

    /* ---------- PLAY PATTERN ---------- */

    LaunchedEffect(pattern, restartKey) {

        playingPattern = true
        error = false
        userIndex = 0

        delay(500)

        for (value in pattern) {
            highlightIndex = value
            delay(500)
            highlightIndex = -1
            delay(200)
        }

        playingPattern = false
    }

    /* ---------- USER TAP ---------- */

    fun handleTap(index: Int) {

        if (playingPattern) return

        if (pattern[userIndex] != index) {
            error = true

            // ❌ user failed → resume alarm
            onFailure()

            // reset pattern
            restartKey++
            pattern = generatePattern(difficulty)
            return
        }

        userIndex++

        if (userIndex == pattern.size) {
            // ✅ solved successfully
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

        Text(
            text = "Pattern Match",
            style = MaterialTheme.typography.titleLarge
        )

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

        when {
            playingPattern -> Text("Watch the pattern...")
            error -> Text(
                "Wrong! Alarm resumed.",
                color = MaterialTheme.colorScheme.error
            )
            else -> Text("Repeat the pattern")
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = {
                // user gives up manually
                onFailure()
            }
        ) {
            Text("Give up")
        }
    }
}

/* ============================================================
   GENERATOR
   ============================================================ */

fun generatePattern(length: Int): List<Int> {
    return List(length) { Random.nextInt(0, 4) }
}

/* ============================================================
   PREVIEW
   ============================================================ */

@Preview(showBackground = true)
@Composable
fun PatternMatchPreview() {
    PatternMatchScreen(
        onSuccess = {},
        onFailure = {}
    )
}
