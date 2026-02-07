package com.smartwake.alarm.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.random.Random

@Composable
fun ChallengeSuccessScreen(onFinished: () -> Unit) {
    val checkScale = remember { Animatable(0f) }
    val checkAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textYOffset = remember { Animatable(40f) }
    
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning!"
            in 12..16 -> "Good Afternoon!"
            in 17..20 -> "Good Evening!"
            else -> "Sweet Dreams!"
        }
    }

    // Split greeting into words for stacked centered layout
    val greetingWords = greeting.split(" ")

    LaunchedEffect(Unit) {
        launch {
            checkAlpha.animateTo(1f, tween(400))
        }
        checkScale.animateTo(1.2f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
        checkScale.animateTo(1f, spring())
        
        launch {
            textAlpha.animateTo(1f, tween(600))
        }
        textYOffset.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
        
        delay(3500)
        
        launch { checkAlpha.animateTo(0f, tween(500)) }
        launch { textAlpha.animateTo(0f, tween(500)) }
        delay(500)
        onFinished()
    }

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
        SuccessConfetti()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(160.dp)
                    .scale(checkScale.value)
                    .alpha(checkAlpha.value),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(
                    3.dp, 
                    Brush.linearGradient(listOf(Color(0xFF00F2FE), Color(0xFF4FACFE), Color(0xFF7028E4)))
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color.White,
                        modifier = Modifier.size(90.dp)
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            // Vertically stacked and horizontally centered greeting words
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                greetingWords.forEach { word ->
                    Text(
                        text = word.uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 6.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .alpha(textAlpha.value)
                            .offset(y = textYOffset.value.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "ALARM DISMISSED",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = (textYOffset.value * 0.5f).dp)
            )
            
            Spacer(Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(Color(0xFF00F2FE).copy(alpha = 0.3f))
                    .alpha(textAlpha.value)
            )
        }
    }
}

@Composable
fun SuccessConfetti() {
    val configuration = LocalConfiguration.current
    val particles = remember {
        List(60) {
            ConfettiData(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.2f,
                color = listOf(
                    Color(0xFF00F2FE), 
                    Color(0xFF4FACFE), 
                    Color(0xFF7028E4),
                    Color(0xFFFFFFFF),
                    Color(0xFFFFD700)
                ).random(),
                size = Random.nextFloat() * 12f + 8f,
                speed = Random.nextFloat() * 0.008f + 0.004f,
                rotation = Random.nextFloat() * 360f,
                delay = Random.nextInt(0, 1000)
            )
        }
    }

    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(4000, easing = LinearOutSlowInEasing)
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        particles.forEach { particle ->
            val adjustedProgress = (progress.value - (particle.delay / 4000f)).coerceIn(0f, 1f)
            if (adjustedProgress > 0) {
                val currentY = (particle.y + adjustedProgress * (1.2f + particle.speed * 100)) * height
                val currentX = particle.x * width + (kotlin.math.sin(adjustedProgress * 8 + particle.rotation) * 60)
                
                if (currentY < height) {
                    rotate(particle.rotation + adjustedProgress * 720) {
                        drawRect(
                            color = particle.color.copy(alpha = 1f - adjustedProgress * 0.5f),
                            topLeft = Offset(currentX, currentY),
                            size = androidx.compose.ui.geometry.Size(particle.size, particle.size / 2)
                        )
                    }
                }
            }
        }
    }
}

data class ConfettiData(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val speed: Float,
    val rotation: Float,
    val delay: Int
)
