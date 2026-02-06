package com.smartwake.alarm.AlarmChallages

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun QuickReactionTapScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit,
    targetHits: Int = 5
) {
    var hits by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var x by remember { mutableFloatStateOf(0.5f) }
    var y by remember { mutableFloatStateOf(0.5f) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    fun moveTarget() {
        x = Random.nextFloat() * 0.7f + 0.15f
        y = Random.nextFloat() * 0.7f + 0.15f
    }

    LaunchedEffect(Unit) {
        moveTarget()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val maxWidth = maxWidth
        val maxHeight = maxHeight

        // ❌ Background tap = Reset progress
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (hits > 0) {
                        failed = true
                        hits = 0
                        moveTarget()
                    }
                }
        )

        // --- Premium HUD ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "REFLEX TEST",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..targetHits).forEach { index ->
                    val active = index <= hits
                    Box(
                        modifier = Modifier
                            .size(if (active) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                            .then(
                                if (active) Modifier.border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                else Modifier
                            )
                    )
                }
            }
        }

        if (failed) {
            LaunchedEffect(failed) {
                delay(1500)
                failed = false
            }
            Text(
                text = "MISSED!",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // --- Animated Target ---
        Box(
            modifier = Modifier
                .offset(
                    x = maxWidth * x - 40.dp,
                    y = maxHeight * y - 40.dp
                )
                .size(80.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    )
                )
                .clickable {
                    hits++
                    failed = false
                    if (hits >= targetHits) {
                        onSuccess()
                    } else {
                        moveTarget()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Target Glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(20.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            )
            
            Surface(
                modifier = Modifier.size(24.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.8f)
            ) {}
        }

        // Give up button
        TextButton(
            onClick = onFailure,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        ) {
            Text(
                "GIVE UP", 
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
