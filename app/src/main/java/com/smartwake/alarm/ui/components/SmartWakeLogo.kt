package com.smartwake.alarm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SmartWakeLogo(
    size: Dp = 100.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer Glow / Ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFF6200EE),
                            Color(0xFF03DAC6),
                            Color(0xFF6200EE)
                        )
                    )
                )
                .padding(4.dp)
        ) {
            // Inner Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF121212))
            )
        }

        // Icon and Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                modifier = Modifier.size(size * 0.45f),
                tint = Color.White
            )
            Text(
                text = "SMART",
                color = Color.White,
                fontSize = (size.value * 0.12f).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = "WAKE",
                color = Color(0xFF03DAC6),
                fontSize = (size.value * 0.12f).sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
        
        // Premium Badge
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (size * 0.05f), y = -(size * 0.05f)),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFFFD700), // Gold
            tonalElevation = 8.dp
        ) {
            Text(
                text = "PRO",
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                color = Color.Black,
                fontSize = (size.value * 0.1f).sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
