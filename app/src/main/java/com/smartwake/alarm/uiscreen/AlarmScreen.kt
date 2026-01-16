package com.smartwake.alarm.uiscreen

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.smartwake.alarm.alarm.AlarmScheduler
import java.util.Calendar

@Composable
fun AlarmScreen() {
    val context = LocalContext.current

    var alarmText by rememberSaveable { mutableStateOf("No alarm set") }
    var alarmId by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "SmartWake Alarm",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = alarmText,
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = {
                showTimePicker(context) { hour, minute ->

                    // ✅ ALWAYS base on current time
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = System.currentTimeMillis()
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)

                        // ⏰ Move to next day if time passed
                        if (timeInMillis <= System.currentTimeMillis()) {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }

                    // ✅ Safe alarm ID (no overflow)
                    alarmId = (calendar.timeInMillis % Int.MAX_VALUE).toInt()

                    alarmText = String.format(
                        "Alarm set for %02d:%02d",
                        hour,
                        minute
                    )

                    AlarmScheduler.schedule(
                        context = context,
                        triggerAtMillis = calendar.timeInMillis,
                        alarmId = alarmId!!
                    )
                }
            }
        ) {
            Text("Set Alarm")
        }

        if (alarmId != null) {
            OutlinedButton(
                onClick = {
                    AlarmScheduler.cancel(
                        context = context,
                        alarmId = alarmId!!
                    )

                    alarmId = null
                    alarmText = "No alarm set"
                }
            ) {
                Text("Cancel Alarm")
            }
        }
    }
}

private fun showTimePicker(
    context: Context,
    onTimeSelected: (hour: Int, minute: Int) -> Unit
) {
    val calendar = Calendar.getInstance()

    TimePickerDialog(
        context,
        { _, hour, minute ->
            onTimeSelected(hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    ).show()
}
