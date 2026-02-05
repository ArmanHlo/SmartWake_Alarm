package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MemoryChallengeScreen(
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    // 🔢 Generate a random 5-digit sequence
    var targetNumber by remember { mutableStateOf((10000..99999).random().toString()) }
    
    var userInput by remember { mutableStateOf("") }
    var showingNumber by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    var showRetry by remember { mutableStateOf(false) }

    // 🔹 Show number for 3 seconds, then hide it
    LaunchedEffect(targetNumber) {
        showingNumber = true
        isError = false
        showRetry = false
        userInput = ""
        delay(3000)
        showingNumber = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (showingNumber) "Memorize this number" else "Enter the number",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(32.dp))

        if (showingNumber) {
            // 🔹 Display the number to memorize
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = targetNumber,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 8.sp
                )
            }
        } else {
            // 🔹 Input field for the user (Fixed alignment)
            OutlinedTextField(
                value = userInput,
                onValueChange = {
                    if (it.length <= 5) userInput = it
                    isError = false
                },
                label = { Text("Remembered Number") },
                textStyle = MaterialTheme.typography.headlineMedium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = isError,
                singleLine = true,
                enabled = !showRetry
            )

            Spacer(Modifier.height(24.dp))

            if (!showRetry) {
                Button(
                    onClick = {
                        if (userInput == targetNumber) {
                            onSuccess()
                        } else {
                            isError = true
                            showRetry = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Submit")
                }
            } else {
                // 🔹 Retry Option
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Incorrect! Try again with a new number.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            targetNumber = (10000..99999).random().toString()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        TextButton(onClick = onFailure) {
            Text("Give up (Resumes Alarm)")
        }
    }
}
