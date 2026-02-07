package com.smartwake.alarm.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartwake.alarm.alarm.AlarmScheduler
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.viewmodel.AlarmViewModel
import com.smartwake.alarm.viewmodel.AlarmViewModelFactory
import kotlinx.coroutines.delay
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen() {
    val context = LocalContext.current.applicationContext
    val prefs = context.getSharedPreferences("smartwake_prefs", Context.MODE_PRIVATE)
    val is24Hour = prefs.getBoolean("format24h", false)

    val viewModel: AlarmViewModel = viewModel(factory = AlarmViewModelFactory(context))
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()

    var showAddAlarm by rememberSaveable { mutableStateOf(false) }
    var editAlarm by remember { mutableStateOf<AlarmEntity?>(null) }
    var showPreviewMission by remember { mutableStateOf<MissionType?>(null) }

    val sortedEnabledAlarms = alarms.filter { it.enabled }
        .sortedBy { AlarmScheduler.calculateNextTriggerTime(it.hour, it.minute, it.repeatDays) }
    val disabledAlarms = alarms.filter { !it.enabled }
        .sortedBy { String.format("%02d:%02d", it.hour, it.minute) }
    
    val finalAlarms = sortedEnabledAlarms + disabledAlarms
    val nextAlarm = sortedEnabledAlarms.firstOrNull()

    if (showAddAlarm || editAlarm != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showAddAlarm = false
                editAlarm = null
            },
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            AddAlarmScreen(
                alarm = editAlarm,
                onCancel = {
                    showAddAlarm = false
                    editAlarm = null
                },
                onSave = { h, m, days, label, snooze, snoozeTime, snoozeLimit, mission ->
                    if (editAlarm == null) {
                        viewModel.addAlarm(h, m, days, label, snooze, mission)
                    } else {
                        viewModel.updateAlarm(editAlarm!!.copy(
                            hour = h, 
                            minute = m, 
                            repeatDays = days, 
                            label = label, 
                            snooze = snooze, 
                            snoozeTime = snoozeTime,
                            snoozeLimit = snoozeLimit,
                            mission = mission.name, 
                            enabled = true
                        ))
                    }
                    showAddAlarm = false
                    editAlarm = null
                }
            )
        }
    }

    if (showPreviewMission != null) {
        ModalBottomSheet(
            onDismissRequest = { showPreviewMission = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Box(Modifier.fillMaxSize()) {
                MissionRunnerScreen(
                    mission = showPreviewMission!!,
                    startedInitial = true,
                    onStart = {},
                    onSolved = { showPreviewMission = null },
                    onFailed = { showPreviewMission = null }
                )
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddAlarm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier.padding(bottom = 100.dp) 
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(32.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(56.dp)) // Added more space to avoid status bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "SmartWake", 
                            style = MaterialTheme.typography.displaySmall, 
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Your personal sleep assistant", 
                            style = MaterialTheme.typography.bodyMedium, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (nextAlarm != null) {
                item {
                    NextAlarmCountdownCard(nextAlarm)
                }
            }

            item {
                Text(
                    "Missions", 
                    style = MaterialTheme.typography.titleLarge, 
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MissionTryCardSmall("Math", Icons.Default.Functions, Modifier.weight(1f)) { showPreviewMission = MissionType.MATH }
                        MissionTryCardSmall("Memory", Icons.Default.Psychology, Modifier.weight(1f)) { showPreviewMission = MissionType.MEMORY }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MissionTryCardSmall("Logic", Icons.Default.Extension, Modifier.weight(1f)) { showPreviewMission = MissionType.PATTERN }
                        MissionTryCardSmall("Reaction", Icons.Default.FlashOn, Modifier.weight(1f)) { showPreviewMission = MissionType.REACTION }
                    }
                }
            }

            item {
                Text(
                    "Your Alarms", 
                    style = MaterialTheme.typography.titleLarge, 
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (finalAlarms.isEmpty()) {
                item {
                    EmptyAlarmsState()
                }
            } else {
                items(items = finalAlarms, key = { it.id }) { alarm ->
                    AlarmCardPremium(
                        alarm = alarm,
                        is24Hour = is24Hour,
                        onToggle = { enabled -> viewModel.toggle(alarm, enabled) },
                        onClick = { editAlarm = alarm },
                        onDelete = { viewModel.deleteAlarm(alarm) }
                    )
                }
            }
            item { Spacer(Modifier.height(140.dp)) }
        }
    }
}

@Composable
fun NextAlarmCountdownCard(alarm: AlarmEntity) {
    var timeLeft by remember(alarm) { mutableStateOf("") }

    LaunchedEffect(alarm) {
        while (true) {
            val diff = AlarmScheduler.calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.repeatDays) - System.currentTimeMillis()
            
            if (diff <= 0) {
                timeLeft = "Now"
            } else {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(diff) % 60

                timeLeft = when {
                    hours > 0 -> "${hours}h ${minutes}m"
                    minutes > 0 -> "${minutes}m ${seconds}s"
                    else -> "${seconds}s"
                }
            }
            delay(1000)
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Next alarm in", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(timeLeft, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun MissionTryCardSmall(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(90.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AlarmCardPremium(
    alarm: AlarmEntity,
    is24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = if (alarm.enabled) MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth(),
        border = if (alarm.enabled) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) else null
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    val timeText = if (is24Hour) {
                        "%02d:%02d".format(alarm.hour, alarm.minute)
                    } else {
                        val h = if (alarm.hour == 0) 12 else if (alarm.hour > 12) alarm.hour - 12 else alarm.hour
                        "%d:%02d".format(h, alarm.minute)
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            timeText, 
                            fontSize = 40.sp, 
                            fontWeight = FontWeight.Black, 
                            color = if (alarm.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            lineHeight = 40.sp
                        )
                        if (!is24Hour) {
                            Text(
                                text = if (alarm.hour < 12) " AM" else " PM", 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = if (alarm.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        }
                    }
                    Text(
                        AlarmScheduler.repeatDaysToText(alarm.repeatDays, alarm.hour, alarm.minute),
                        color = if (alarm.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Switch(
                        checked = alarm.enabled, 
                        onCheckedChange = onToggle,
                        modifier = Modifier.scale(0.9f),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    IconButton(onClick = { expanded = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { onDelete(); expanded = false },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }
            
            if (alarm.enabled) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            @Suppress("DEPRECATION")
                            Text(formatMission(alarm.mission), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (alarm.label.isNotBlank()) {
                        Spacer(Modifier.width(12.dp))
                        Text(alarm.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyAlarmsState() {
    Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Your morning starts here", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Add an alarm to begin", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
    }
}

private fun formatMission(mission: String): String {
    return try {
        val type = MissionType.valueOf(mission)
        type.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    } catch (e: Exception) {
        "None"
    }
}

@Preview(showBackground = true)
@Composable
fun AlarmScreenPreview() {
    MaterialTheme {
        Scaffold { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(Modifier.height(56.dp))
                    Column {
                        Text("SmartWake", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Text("Your personal sleep assistant", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item {
                    NextAlarmCountdownCard(AlarmEntity(hour = 7, minute = 30, enabled = true, repeatDays = "2,3,4,5,6"))
                }
                item {
                    Text("Missions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MissionTryCardSmall("Math", Icons.Default.Functions, Modifier.weight(1f)) {}
                            MissionTryCardSmall("Memory", Icons.Default.Psychology, Modifier.weight(1f)) {}
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MissionTryCardSmall("Logic", Icons.Default.Extension, Modifier.weight(1f)) {}
                            MissionTryCardSmall("Reaction", Icons.Default.FlashOn, Modifier.weight(1f)) {}
                        }
                    }
                }
                item {
                    Text("Your Alarms", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                }
                item {
                    AlarmCardPremium(
                        alarm = AlarmEntity(hour = 8, minute = 0, enabled = true, label = "Work", mission = "MATH"),
                        is24Hour = false,
                        onToggle = {},
                        onClick = {},
                        onDelete = {}
                    )
                }
            }
        }
    }
}
