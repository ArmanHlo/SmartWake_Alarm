package com.smartwake.alarm.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.ui.components.SmartWakeLogo
import kotlin.math.roundToInt

@Composable
fun DismissSnoozeScreen(
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    showSnooze: Boolean = true
) {
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var containerWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Animated Glow Aura
        Box(
            modifier = Modifier
                .size(300.dp)
                .scale(auraScale)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00F2FE).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp)
        ) {
            SmartWakeLogo(size = 130.dp)

            Spacer(Modifier.height(48.dp))

            Text(
                text = "Wake Up!",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Swipe to silence the alarm",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(80.dp))

            // Premium Glass Dual-Action Slider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .onGloballyPositioned { containerWidth = it.size.width }
                    .clip(RoundedCornerShape(42.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF5F6D).copy(alpha = 0.3f), // Dismiss Red
                                Color.Transparent,
                                if (showSnooze) Color(0xFF00F2FE).copy(alpha = 0.3f) else Color.Transparent // Snooze Cyan
                            )
                        ),
                        RoundedCornerShape(42.dp)
                    )
                    .pointerInput(showSnooze, containerWidth) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                val maxDragPossible = (containerWidth / 2f) - with(density) { 35.dp.toPx() }
                                val threshold = maxDragPossible * 0.4f // LOWERED THRESHOLD FOR BETTER RESPONSE
                                
                                when {
                                    dragOffset < -threshold -> onDismiss()
                                    showSnooze && dragOffset > threshold -> onSnooze()
                                }
                                dragOffset = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                val maxDrag = (containerWidth / 2f) - with(density) { 35.dp.toPx() }
                                dragOffset = (dragOffset + dragAmount).coerceIn(
                                    -maxDrag, 
                                    if (showSnooze) maxDrag else 0f
                                )
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DISMISS", color = Color(0xFFFF5F6D).copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFFF5F6D).copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                    }
                    
                    if (showSnooze) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SNOOZE", color = Color(0xFF00F2FE).copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                            Icon(Icons.Default.Snooze, contentDescription = null, tint = Color(0xFF00F2FE).copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .offset { IntOffset(dragOffset.roundToInt(), 0) }
                        .size(70.dp),
                    shape = CircleShape,
                    color = Color.White,
                    tonalElevation = 8.dp,
                    shadowElevation = 12.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = Color(0xFF0F2027),
                            modifier = Modifier.size(30.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            when {
                                                dragOffset < -20f -> Color(0xFFFF5F6D).copy(alpha = 0.3f)
                                                dragOffset > 20f -> Color(0xFF00F2FE).copy(alpha = 0.3f)
                                                else -> Color.Transparent
                                            },
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(60.dp))
            
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Text(
                    text = "SWIPE LEFT TO DISMISS" + if (showSnooze) " OR RIGHT TO SNOOZE" else "",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
