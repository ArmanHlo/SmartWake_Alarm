package com.smartwake.alarm.AlarmChallages

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun MemoryChallengeScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    var targetNumber by remember { mutableStateOf((10000..99999).random().toString()) }
    var userInput by remember { mutableStateOf("") }
    var isMemorizing by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    
    val shakeOffset = remember { Animatable(0f) }
    val memorizeProgress = remember { Animatable(1f) }
    val scrollState = rememberScrollState()

    LaunchedEffect(targetNumber) {
        memorizeProgress.snapTo(1f)
        isMemorizing = true
        userInput = ""
        memorizeProgress.animateTo(
            targetValue = 0f,
            animationSpec = tween(4000, easing = LinearEasing)
        )
        isMemorizing = false
    }

    LaunchedEffect(isError) {
        if (isError) {
            shakeOffset.animateTo(
                targetValue = 10f,
                animationSpec = repeatable(3, tween(50, easing = LinearEasing), RepeatMode.Reverse)
            )
            shakeOffset.snapTo(0f)
            delay(500)
            isError = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 24.dp)
        ) {
            Text(
                text = if (isMemorizing) "MEMORIZE" else "RECALL",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- Number Card ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = shakeOffset.value.dp),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isMemorizing) {
                        Text(
                            text = targetNumber,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 6.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = memorizeProgress.value,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            targetNumber.forEachIndexed { index, _ ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 54.dp)
                                        .padding(4.dp)
                                        .background(
                                            if (userInput.length > index) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (userInput.length > index) {
                                        Text(
                                            text = userInput[index].toString(),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Keypad ---
            if (!isMemorizing) {
                val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "X", "0", "DEL")
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    keys.chunked(3).forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowKeys.forEach { key ->
                                Box(modifier = Modifier.weight(1f)) {
                                    MemoryKey(
                                        label = key,
                                        onClick = {
                                            when (key) {
                                                "X" -> {
                                                    targetNumber = (10000..99999).random().toString()
                                                }
                                                "DEL" -> if (userInput.isNotEmpty()) userInput = userInput.dropLast(1)
                                                else -> if (userInput.length < 5) userInput += key
                                            }

                                            if (userInput.length == 5) {
                                                if (userInput == targetNumber) {
                                                    onSuccess()
                                                } else {
                                                    isError = true
                                                    userInput = ""
                                                    targetNumber = (10000..99999).random().toString()
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Remember the number above...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onFailure) {
                Text("GIVE UP", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
fun MemoryKey(label: String, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

    Surface(
        modifier = Modifier
            .aspectRatio(1.3f)
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (label == "DEL") {
                Icon(Icons.Default.Backspace, contentDescription = null, modifier = Modifier.size(24.dp))
            } else if (label == "X") {
                Icon(Icons.Default.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
