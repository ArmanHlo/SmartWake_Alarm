package com.smartwake.alarm.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.AlarmChallages.MissionType
import java.time.LocalTime
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun AddAlarmScreen(
    alarm: AlarmEntity? = null,
    onCancel: () -> Unit,
    onSave: (Int, Int, String, String, Boolean, Int, Int, MissionType) -> Unit
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("smartwake_prefs", Context.MODE_PRIVATE)
    val is24HourPref = prefs.getBoolean("format24h", false)

    val now = LocalTime.now()
    val initialHour24 = alarm?.hour ?: now.hour
    val initialMinute = alarm?.minute ?: now.minute

    var hour24 by remember(alarm?.id) { mutableStateOf(initialHour24) }
    var minute by remember(alarm?.id) { mutableStateOf(initialMinute) }
    
    var displayHour12 by remember(hour24) { 
        mutableStateOf(if (hour24 == 0) 12 else if (hour24 > 12) hour24 - 12 else hour24) 
    }
    var isAm by remember(hour24) { mutableStateOf(hour24 < 12) }

    var label by remember(alarm?.id) { mutableStateOf(alarm?.label ?: "") }
    var snoozeEnabled by remember(alarm?.id) { mutableStateOf(alarm?.snooze ?: true) }
    var snoozeMinutes by remember(alarm?.id) { mutableStateOf(alarm?.snoozeTime ?: 5) }
    var snoozeLimit by remember(alarm?.id) { mutableStateOf(alarm?.snoozeLimit ?: 3) }

    var mission by remember(alarm?.id) {
        mutableStateOf(alarm?.mission?.let { try { MissionType.valueOf(it) } catch(e:Exception) { MissionType.NONE } } ?: MissionType.NONE)
    }
    
    var previewMission by remember { mutableStateOf<MissionType?>(null) }

    val selectedDays = remember(alarm?.id) {
        mutableStateListOf<Int>().apply {
            alarm?.repeatDays?.split(",")?.mapNotNull { it.toIntOrNull() }?.let { addAll(it) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCancel) { 
                    Text("Cancel", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) 
                }
                Text(
                    text = if (alarm == null) "New Alarm" else "Edit Alarm", 
                    style = MaterialTheme.typography.titleLarge, 
                    fontWeight = FontWeight.Black
                )
                Button(
                    onClick = {
                        onSave(hour24, minute, selectedDays.sorted().joinToString(","), label, snoozeEnabled, snoozeMinutes, snoozeLimit, mission)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(60.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            ) { }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!is24HourPref) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (is24HourPref) {
                                        LoopWheel(0..23, hour24, "%02d") { hour24 = it }
                                    } else {
                                        LoopWheel(1..12, displayHour12) { selected12h ->
                                            displayHour12 = selected12h
                                            hour24 = when {
                                                isAm && selected12h == 12 -> 0
                                                !isAm && selected12h == 12 -> 12
                                                isAm -> selected12h
                                                else -> selected12h + 12
                                            }
                                        }
                                    }
                                    
                                    Text(":", style = MaterialTheme.typography.displayMedium, modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Light)
                                    
                                    LoopWheel(0..59, minute, "%02d") { minute = it }
                                }
                                
                                if (!is24HourPref) {
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Row {
                                            Spacer(Modifier.width(20.dp))
                                            AmPmWheelPremium(isAm) { am ->
                                                isAm = am
                                                hour24 = when {
                                                    am && displayHour12 == 12 -> 0
                                                    !am && displayHour12 == 12 -> 12
                                                    am -> displayHour12
                                                    else -> displayHour12 + 12
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { RepeatDaysRowPremium(selectedDays) }
                
                item { 
                    PremiumInputRow(label = "Alarm Label") {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            placeholder = { Text("e.g. Morning Jog", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                            )
                        )
                    }
                }

                item { SnoozeRowPremium(snoozeEnabled, snoozeMinutes, snoozeLimit) { e, m, l -> snoozeEnabled = e; snoozeMinutes = m; snoozeLimit = l } }
                
                item { 
                    MissionRowPremium(
                        selected = mission, 
                        onPreview = { previewMission = it },
                        onChange = { mission = it }
                    ) 
                }

                item { Spacer(Modifier.height(40.dp)) }
            }
        }

        if (previewMission != null) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).clickable(enabled = false) {}) {
                MissionRunnerScreen(
                    mission = previewMission!!,
                    startedInitial = true,
                    isPreview = true,
                    onStart = {},
                    onSolved = { previewMission = null },
                    onFailed = { previewMission = null }
                )
                IconButton(
                    onClick = { previewMission = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).statusBarsPadding()
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Preview", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun LoopWheel(range: IntRange, value: Int, format: String = "%d", onChange: (Int) -> Unit) {
    val items = range.toList()
    val infinite = 1000
    val startIndex = infinite / 2 - (infinite / 2 % items.size) + items.indexOf(value)
    val state = rememberLazyListState(startIndex)
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = state,
        modifier = Modifier.height(180.dp).width(75.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 60.dp)
    ) {
        items(infinite) { i ->
            val item = items[i % items.size]
            val isSelected = item == value
            
            Text(
                text = String.format(format, item),
                style = if (isSelected) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .clickable {
                        onChange(item)
                        scope.launch { state.animateScrollToItem(i) }
                    }
            )
        }
    }
}

@Composable
fun AmPmWheelPremium(isAm: Boolean, onChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.height(88.dp), contentAlignment = Alignment.Center) {
            Column(modifier = Modifier.padding(4.dp)) {
                listOf(true, false).forEach { am ->
                    val label = if (am) "AM" else "PM"
                    val selected = isAm == am
                    Surface(
                        modifier = Modifier
                            .size(width = 56.dp, height = 40.dp)
                            .clickable { onChange(am) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumInputRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
        content()
    }
}

@Composable
fun RepeatDaysRowPremium(selected: SnapshotStateList<Int>) {
    val days = listOf("S","M","T","W","T","F","S")
    PremiumInputRow(label = "Repeat") {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEachIndexed { index, day ->
                val calendarDay = index + 1
                val isSelected = selected.contains(calendarDay)
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable {
                            if (isSelected) selected.remove(calendarDay)
                            else selected.add(calendarDay)
                        },
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(day, fontWeight = FontWeight.Black, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun SnoozeRowPremium(enabled: Boolean, minutes: Int, limit: Int, onChange: (Boolean, Int, Int) -> Unit) {
    PremiumInputRow(label = "Snooze Settings") {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Snooze Enabled", fontWeight = FontWeight.Bold)
                        Text("Allow extra time to wake up", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = enabled, 
                        onCheckedChange = { onChange(it, minutes, limit) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
                
                if (enabled) {
                    HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    
                    Text("Snooze Interval", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 30).forEach { min ->
                            val selected = minutes == min
                            Surface(
                                modifier = Modifier.weight(1f).height(40.dp).clickable { onChange(true, min, limit) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                border = if (!selected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${min}m", style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Black else FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    
                    Text("Snooze Limit", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 10, 0).forEach { lim ->
                            val selected = limit == lim
                            val label = if (lim == 0) "No Limit" else "$lim times"
                            Surface(
                                modifier = Modifier.weight(1f).height(40.dp).clickable { onChange(true, minutes, lim) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                border = if (!selected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Black else FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionRowPremium(selected: MissionType, onPreview: (MissionType) -> Unit, onChange: (MissionType) -> Unit) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val cardWidth = (screenWidth - 64.dp) / 2.2f 

    PremiumInputRow(label = "Wake Up Mission") {
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 24.dp)
        ) {
            items(MissionType.values()) { type ->
                val isSelected = selected == type
                Surface(
                    modifier = Modifier.width(cardWidth).height(200.dp).clickable { onChange(type) },
                    shape = RoundedCornerShape(28.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when(type) {
                                        MissionType.MATH -> "∑"
                                        MissionType.MEMORY -> "🧠"
                                        MissionType.PATTERN -> "🔢"
                                        MissionType.REACTION -> "⚡"
                                        else -> "🔔"
                                    },
                                    fontSize = 28.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = type.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when(type) {
                                    MissionType.MATH -> "Solve math"
                                    MissionType.MEMORY -> "Match numbers"
                                    MissionType.PATTERN -> "Follow logic"
                                    MissionType.REACTION -> "Tap fast"
                                    else -> "Instant stop"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }

                        if (type != MissionType.NONE) {
                            Button(
                                onClick = { onPreview(type) },
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Preview", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        } else {
                            Spacer(Modifier.height(36.dp))
                        }
                    }
                }
            }
        }
    }
}
