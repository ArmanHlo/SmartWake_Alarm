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
import kotlinx.coroutines.launch

@Composable
fun MathChallengeScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    var question by remember { mutableStateOf(MathQuestionGenerator.generate()) }
    var userAnswer by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    
    val shakeOffset = remember { Animatable(0f) }
    val scrollState = rememberScrollState()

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
            // --- Premium Header ---
            Text(
                text = "SOLVE TO DISMISS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- Question Card (Glassmorphic) ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = shakeOffset.value.dp),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, 
                    if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) 
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = if (userAnswer.isEmpty()) "?" else userAnswer,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Custom Premium Numpad ---
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "DEL")
            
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
                                NumpadKey(
                                    label = key,
                                    onClick = {
                                        when (key) {
                                            "C" -> userAnswer = ""
                                            "DEL" -> if (userAnswer.isNotEmpty()) userAnswer = userAnswer.dropLast(1)
                                            else -> if (userAnswer.length < 5) userAnswer += key
                                        }
                                        
                                        // Auto-check for correct answer
                                        if (userAnswer.isNotEmpty() && userAnswer.toIntOrNull() == question.answer) {
                                            onSuccess()
                                        } else if (userAnswer.length >= question.answer.toString().length && userAnswer.toIntOrNull() != question.answer) {
                                            if (userAnswer.length == question.answer.toString().length) {
                                                isError = true
                                                userAnswer = ""
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onFailure) {
                Text(
                    "GIVE UP", 
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun NumpadKey(label: String, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f)

    Surface(
        modifier = Modifier
            .aspectRatio(1.3f)
            .scale(scale)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        color = when (label) {
            "C", "DEL" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        },
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (label == "DEL") {
                Icon(Icons.Default.Backspace, contentDescription = null, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (label == "C") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
