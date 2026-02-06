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
import kotlin.random.Random

@Composable
fun PatternMatchScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    var numbers by remember { 
        mutableStateOf((1..99).shuffled().take(6)) 
    }
    
    val sortedNumbers = remember(numbers) { numbers.sorted() }
    var nextToTapIndex by remember { mutableStateOf(0) }
    var tappedNumbers by remember { mutableStateOf(setOf<Int>()) }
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
            Text(
                text = "ASCENDING ORDER",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(8.dp))
            
            Text(
                text = "Tap numbers from smallest to largest",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(Modifier.height(32.dp))

            // --- Premium Grid ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = shakeOffset.value.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    numbers.chunked(3).forEach { rowNumbers ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowNumbers.forEach { number ->
                                val isTapped = tappedNumbers.contains(number)
                                val isNext = !isTapped && number == sortedNumbers[nextToTapIndex]
                                
                                Box(modifier = Modifier.weight(1f)) {
                                    PatternKey(
                                        number = number,
                                        isTapped = isTapped,
                                        isError = isError && !isTapped,
                                        onClick = {
                                            if (number == sortedNumbers[nextToTapIndex]) {
                                                tappedNumbers = tappedNumbers + number
                                                nextToTapIndex++
                                                
                                                if (nextToTapIndex == numbers.size) {
                                                    onSuccess()
                                                }
                                            } else {
                                                isError = true
                                                tappedNumbers = emptySet()
                                                nextToTapIndex = 0
                                                numbers = (1..99).shuffled().take(6)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // --- Progress Dots ---
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                numbers.indices.forEach { index ->
                    val completed = index < nextToTapIndex
                    val active = index == nextToTapIndex
                    
                    Box(
                        modifier = Modifier
                            .size(if (active) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    completed -> MaterialTheme.colorScheme.primary
                                    active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            TextButton(onClick = onFailure) {
                Text("GIVE UP", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
fun PatternKey(
    number: Int,
    isTapped: Boolean,
    isError: Boolean,
    onClick: () -> Unit
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(scale.value)
            .clickable(enabled = !isTapped) {
                scope.launch {
                    scale.animateTo(0.9f, tween(50))
                    scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
                }
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        color = when {
            isTapped -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else -> MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when {
                isTapped -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = when {
                    isTapped -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}
