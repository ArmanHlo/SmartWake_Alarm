package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.combinedClickable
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
import com.smartwake.alarm.AlarmChallages.MissionType
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen() {

    val context = LocalContext.current.applicationContext

    val viewModel: AlarmViewModel = viewModel(
        factory = AlarmViewModelFactory(context)
    )

    val alarms by viewModel.alarms.collectAsStateWithLifecycle()

    var showAddAlarm by rememberSaveable { mutableStateOf(false) }
    var editAlarm by rememberSaveable { mutableStateOf<AlarmEntity?>(null) }

    /* ================= SORT ALARMS BY NEXT RING TIME ================= */

    val sortedAlarms = alarms.sortedBy {
        nextTriggerTime(it.hour, it.minute)
    }

    /* ================= BOTTOM SHEET ================= */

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
                onSave = { hour, minute, repeatDays, label, snooze, mission ->

                    if (editAlarm == null) {

                        viewModel.addAlarm(
                            hour = hour,
                            minute = minute,
                            repeatDays = repeatDays,
                            label = label,
                            snooze = snooze,
                            mission = mission
                        )

                    } else {

                        viewModel.updateAlarm(
                            editAlarm!!.copy(
                                hour = hour,
                                minute = minute,
                                repeatDays = repeatDays,
                                label = label,
                                snooze = snooze,
                                mission = mission.name
                            )
                        )
                    }

                    showAddAlarm = false
                    editAlarm = null
                }
            )
        }
    }

    /* ================= MAIN UI ================= */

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

            if (sortedAlarms.isEmpty()) {

                EmptyAlarmState()

            } else {

                LazyColumn {
                    items(sortedAlarms, key = { it.id }) { alarm ->

                        AlarmCard(
                            alarm = alarm,
                            onToggle = { enabled ->
                                viewModel.toggle(alarm, enabled)
                            },
                            onEdit = { editAlarm = alarm },
                            onDelete = { viewModel.deleteAlarm(alarm) }
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================
   EMPTY STATE
   ============================================================ */

@Composable
private fun EmptyAlarmState() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No alarms yet",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/* ============================================================
   ALARM CARD
   ============================================================ */

@Composable
private fun AlarmCard(
    alarm: AlarmEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showMenu by remember { mutableStateOf(false) }

    Box {

        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .combinedClickable(
                    onClick = onEdit,
                    onLongClick = { showMenu = true }
                )
        ) {

            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        text = "%02d:%02d".format(alarm.hour, alarm.minute),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = dayLabel(
                            hour = alarm.hour,
                            minute = alarm.minute,
                            repeatDays = alarm.repeatDays
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Mission: ${formatMission(alarm.mission)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = onToggle
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Remove Alarm") },
                onClick = {
                    showMenu = false
                    onDelete()
                }
            )
        }
    }
}

/* ============================================================
   TIME HELPERS
   ============================================================ */

fun nextTriggerTime(hour: Int, minute: Int): Long {
    val now = Calendar.getInstance()

    val alarmTime = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    if (alarmTime.before(now)) {
        alarmTime.add(Calendar.DAY_OF_YEAR, 1)
    }

    return alarmTime.timeInMillis
}

fun dayLabel(
    hour: Int,
    minute: Int,
    repeatDays: String
): String {
    // If alarm repeats → Google Clock does NOT show Today/Tomorrow
    if (repeatDays.isNotEmpty()) {
        return AlarmScheduler.repeatDaysToText(repeatDays)
    }

    val now = Calendar.getInstance()

    val alarmTime = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return if (alarmTime.before(now)) "Tomorrow" else "Today"
}

/* ============================================================
   MISSION FORMATTER
   ============================================================ */

private fun formatMission(value: String): String =
    runCatching { MissionType.valueOf(value) }
        .getOrDefault(MissionType.MATH)
        .name
        .replace("_", " ")
        .lowercase()
        .replaceFirstChar { it.uppercase() }
