package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun QuickReactionTapScreen(
    onSuccess: () -> Unit,
    targetHits: Int = 5
) {

    var hits by remember { mutableStateOf(0) }
    var failed by remember { mutableStateOf(false) }

    // normalized position (0..1)
    var x by remember { mutableStateOf(0f) }
    var y by remember { mutableStateOf(0f) }

    val size = 80.dp

    fun moveTarget() {
        // keep inside screen (avoid edges)
        x = Random.nextFloat() * 0.8f
        y = Random.nextFloat() * 0.8f
    }

    LaunchedEffect(Unit) {
        moveTarget()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        val maxWidth = maxWidth
        val maxHeight = maxHeight

        // empty tap = fail
        Box(
            Modifier
                .fillMaxSize()
                .clickable {
                    failed = true
                    hits = 0
                    moveTarget()
                }
        )

        Text(
            "Quick Tap: $hits / $targetHits",
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
        )

        if (failed) {
            Text(
                "Missed! Restarting...",
                color = Color.Red,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // target
        Box(
            modifier = Modifier
                .offset(
                    x = maxWidth * x,
                    y = maxHeight * y
                )
                .size(size)
                .background(Color.Green, CircleShape)
                .clickable {

                    hits++
                    failed = false

                    if (hits >= targetHits) {
                        onSuccess()
                    } else {
                        moveTarget()
                    }
                }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun QuickReactionPreview() {
    QuickReactionTapScreen(onSuccess = {})
}
