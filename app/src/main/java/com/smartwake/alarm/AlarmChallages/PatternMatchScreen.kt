package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun PatternMatchScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    // 🔢 Generate 5 random unique numbers for the challenge
    var numbers by remember { 
        mutableStateOf((1..99).shuffled().take(5)) 
    }
    
    val sortedNumbers = remember(numbers) { numbers.sorted() }
    var nextToTapIndex by remember { mutableStateOf(0) }
    var tappedIndices by remember { mutableStateOf(setOf<Int>()) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Tap numbers in Order",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "Smallest to Largest",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(40.dp))

        // 🔘 Grid of Numbers
        Box(modifier = Modifier.height(300.dp)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(numbers) { number ->
                    val isTapped = tappedIndices.contains(number)
                    
                    Surface(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clickable(enabled = !isTapped) {
                                if (number == sortedNumbers[nextToTapIndex]) {
                                    tappedIndices = tappedIndices + number
                                    nextToTapIndex++
                                    isError = false
                                    
                                    if (nextToTapIndex == numbers.size) {
                                        onSuccess()
                                    }
                                } else {
                                    isError = true
                                    // Reset on error to make it a real challenge
                                    tappedIndices = emptySet()
                                    nextToTapIndex = 0
                                    numbers = (1..99).shuffled().take(5)
                                }
                            },
                        shape = CircleShape,
                        color = when {
                            isTapped -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        tonalElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = number.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isTapped) Color.Gray else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (isError) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Wrong order! Numbers shuffled.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(40.dp))

        TextButton(onClick = onFailure) {
            Text("Give up (Resumes Alarm)")
        }
    }
}
