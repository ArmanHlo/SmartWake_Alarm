package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartwake.alarm.alarm.AlarmScheduler
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.viewmodel.AlarmViewModel
import com.smartwake.alarm.viewmodel.AlarmViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen() {

    /* ---------- VIEWMODEL ---------- */

    val context = LocalContext.current.applicationContext

    val viewModel: AlarmViewModel = viewModel(
        factory = AlarmViewModelFactory(context)
    )

    val alarms by viewModel.alarms.collectAsStateWithLifecycle()

    /* ---------- UI STATE ---------- */

    var showAddAlarm by rememberSaveable { mutableStateOf(false) }
    var editAlarm by rememberSaveable { mutableStateOf<AlarmEntity?>(null) }

    /* ---------- ADD / EDIT SHEET ---------- */

    if (showAddAlarm || editAlarm != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showAddAlarm = false
                editAlarm = null
            },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AddAlarmScreen(
                alarm = editAlarm,
                onCancel = {
                    showAddAlarm = false
                    editAlarm = null
                },
                onSave = { hour, minute, repeatDays, label, snooze ->

                    if (editAlarm == null) {
                        viewModel.addAlarm(
                            hour = hour,
                            minute = minute,
                            repeatDays = repeatDays,
                            label = label,
                            snooze = snooze
                        )
                    } else {
                        viewModel.updateAlarm(
                            editAlarm!!.copy(
                                hour = hour,
                                minute = minute,
                                repeatDays = repeatDays,
                                label = label,
                                snooze = snooze
                            )
                        )
                    }

                    showAddAlarm = false
                    editAlarm = null
                }
            )
        }
    }

    /* ---------- MAIN UI ---------- */

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddAlarm = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Alarm")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Alarm",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (alarms.isEmpty()) {
                Text(
                    text = "No alarms",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn {
                    items(
                        items = alarms,
                        key = { it.id } // 🔥 IMPORTANT
                    ) { alarm ->
                        AlarmCard(
                            alarm = alarm,
                            onToggle = { enabled ->
                                viewModel.toggle(alarm, enabled)
                            },
                            onClick = {
                                editAlarm = alarm
                            }
                        )
                    }
                }
            }
        }
    }
}

/* ---------------- ALARM CARD ---------------- */

@Composable
private fun AlarmCard(
    alarm: AlarmEntity,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(modifier = Modifier.weight(1f)) {

                // ⏰ TIME
                Text(
                    text = "%02d:%02d".format(alarm.hour, alarm.minute),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Light
                )

                // 🔁 REPEAT DAYS (Sun, Mon instead of numbers)
                Text(
                    text = AlarmScheduler.repeatDaysToText(alarm.repeatDays),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggle
            )
        }
    }
}
