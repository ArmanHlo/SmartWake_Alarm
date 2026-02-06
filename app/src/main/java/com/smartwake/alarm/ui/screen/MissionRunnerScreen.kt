package com.smartwake.alarm.ui.screen

import android.util.Log
import androidx.compose.animation.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.AlarmChallages.MathChallengeScreen
import com.smartwake.alarm.AlarmChallages.MemoryChallengeScreen
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.AlarmChallages.PatternMatchScreen
import com.smartwake.alarm.AlarmChallages.QuickReactionTapScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun MissionRunnerScreen(
    mission: MissionType,
    startedInitial: Boolean = false,
    isPreview: Boolean = false,
    showSnooze: Boolean = true,
    onStart: () -> Unit,
    onSolved: () -> Unit,
    onFailed: () -> Unit,
    onSnooze: () -> Unit = {}
) {
    var started by remember(startedInitial) { mutableStateOf(startedInitial) }
    var solvedCount by remember { mutableStateOf(0) }
    val totalQuestions = if (isPreview) 1 else 3

    var timeLeft by remember { mutableStateOf(60) }
    var animatingSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(started, solvedCount, animatingSuccess) {
        if (started && !isPreview && !animatingSuccess) {
            timeLeft = 60
            while (timeLeft > 0) {
                delay(1000)
                if (!isActive) break
                timeLeft--
            }

            if (isActive && timeLeft == 0) {
                onFailed()
            }
        }
    }

    if (!started) {
        StartChallengeScreen(
            onStart = {
                onStart()
                started = true
                solvedCount = 0
            },
            onSnooze = onSnooze,
            showSnooze = showSnooze
        )
    } else {
        val handleSuccess = {
            animatingSuccess = true
            Unit
        }

        val handleFailure = {
            if (!isPreview) {
                onFailed()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question: ${solvedCount + 1}/$totalQuestions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (!isPreview) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = timeLeft / 60f,
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 3.dp,
                                color = if (timeLeft < 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "$timeLeft",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (timeLeft < 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Text(
                            text = "PREVIEW MODE",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    key(solvedCount) {
                        when (mission) {
                            MissionType.MATH -> MathChallengeScreen(
                                onSuccess = handleSuccess,
                                onFailure = handleFailure
                            )
                            MissionType.MEMORY -> MemoryChallengeScreen(
                                onSuccess = handleSuccess,
                                onFailure = handleFailure
                            )
                            MissionType.PATTERN -> PatternMatchScreen(
                                onSuccess = handleSuccess,
                                onFailure = handleFailure
                            )
                            MissionType.REACTION -> QuickReactionTapScreen(
                                onSuccess = handleSuccess,
                                onFailure = handleFailure
                            )
                            MissionType.NONE -> {
                                LaunchedEffect(Unit) {
                                    onFailed()
                                }
                            }
                        }
                    }
                }
            }

            if (animatingSuccess) {
                PremiumSuccessAnimation(
                    onFinished = {
                        animatingSuccess = false
                        if (solvedCount + 1 >= totalQuestions) {
                            onSolved()
                        } else {
                            solvedCount++
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PremiumSuccessAnimation(onFinished: () -> Unit) {
    val scope = rememberCoroutineScope()
    var showConfetti by remember { mutableStateOf(false) }
    var showCheck by remember { mutableStateOf(false) }
    
    val checkScale = remember { Animatable(0f) }
    val checkAlpha = remember { Animatable(0f) }
    val textYOffset = remember { Animatable(20f) }

    LaunchedEffect(Unit) {
        showCheck = true
        launch {
            checkAlpha.animateTo(1f, tween(300))
        }
        launch {
            checkScale.animateTo(1.2f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
            checkScale.animateTo(1f, spring())
        }
        
        delay(200)
        showConfetti = true
        textYOffset.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
        
        delay(1500)
        launch { checkAlpha.animateTo(0f, tween(300)) }
        launch { checkScale.animateTo(1.5f, tween(300)) }
        delay(300)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        if (showConfetti) {
            ConfettiEffect()
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(checkAlpha.value).scale(checkScale.value)
        ) {
            Surface(
                modifier = Modifier.size(140.dp),
                shape = CircleShape,
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(4.dp, Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(90.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "EXCELLENT!",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 4.sp,
                modifier = Modifier.offset(y = textYOffset.value.dp)
            )
        }
    }
}

@Composable
fun ConfettiEffect() {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    
    val particles = remember {
        List(50) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.5f,
                color = listOf(Color(0xFF2196F3), Color(0xFFFFEB3B), Color(0xFF4CAF50), Color(0xFFE91E63), Color(0xFF9C27B0)).random(),
                size = Random.nextFloat() * 10f + 10f,
                speed = Random.nextFloat() * 0.01f + 0.005f,
                rotation = Random.nextFloat() * 360f
            )
        }
    }

    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(2000, easing = LinearEasing)
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        particles.forEach { particle ->
            val currentY = (particle.y + progress.value * (1f + particle.speed * 100)) * height
            val currentX = particle.x * width + (kotlin.math.sin(progress.value * 10 + particle.rotation) * 50)
            
            if (currentY < height) {
                rotate(particle.rotation + progress.value * 360) {
                    drawRect(
                        color = particle.color,
                        topLeft = Offset(currentX, currentY),
                        size = androidx.compose.ui.geometry.Size(particle.size, particle.size / 2)
                    )
                }
            }
        }
    }
}

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val speed: Float,
    val rotation: Float
)
