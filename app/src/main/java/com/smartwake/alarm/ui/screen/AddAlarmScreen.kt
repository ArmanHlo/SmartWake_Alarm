package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.AlarmChallages.MissionType
import java.time.LocalTime
import kotlinx.coroutines.launch

/* ============================================================
   MAIN SCREEN
   ============================================================ */

@Composable
fun AddAlarmScreen(
    alarm: AlarmEntity? = null,
    onCancel: () -> Unit,
    onSave: (Int, Int, String, String, Boolean, MissionType) -> Unit
) {

    val now = LocalTime.now()

    val initialHour24 = alarm?.hour ?: now.hour
    val initialMinute = alarm?.minute ?: now.minute

    var hour by remember(alarm?.id) {
        mutableStateOf(
            if (initialHour24 == 0) 12
            else if (initialHour24 > 12) initialHour24 - 12
            else initialHour24
        )
    }

    var minute by remember(alarm?.id) { mutableStateOf(initialMinute) }
    var isAm by remember(alarm?.id) { mutableStateOf(initialHour24 < 12) }

    var label by remember(alarm?.id) { mutableStateOf(alarm?.label ?: "Alarm") }
    var snoozeEnabled by remember(alarm?.id) { mutableStateOf(alarm?.snooze ?: true) }
    var snoozeMinutes by remember(alarm?.id) { mutableStateOf(5) }

    var mission by remember(alarm?.id) {
        mutableStateOf(
            alarm?.mission?.let { MissionType.valueOf(it) }
                ?: MissionType.NONE
        )
    }

    val selectedDays = remember(alarm?.id) {
        mutableStateListOf<Int>().apply {
            alarm?.repeatDays
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.let { addAll(it) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(horizontal = 16.dp)
    ) {

        /* ---------- TOP BAR ---------- */

        item {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(onClick = onCancel) {
                    Text("Cancel", color = Color(0xFFFFA000))
                }

                Text(
                    if (alarm == null) "Add Alarm" else "Edit Alarm",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = {

                    val finalHour24 = when {
                        isAm && hour == 12 -> 0
                        !isAm && hour == 12 -> 12
                        isAm -> hour
                        else -> hour + 12
                    }

                    onSave(
                        finalHour24,
                        minute,
                        selectedDays.sorted().joinToString(","),
                        label,
                        snoozeEnabled,
                        mission
                    )

                }) {
                    Text("Save", color = Color(0xFFFFA000))
                }
            }
        }

        /* ---------- TIME PICKER ---------- */

        item {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoopWheel(1..12, hour) { hour = it }
                Spacer(Modifier.width(12.dp))
                LoopWheel(0..59, minute, "%02d") { minute = it }
                Spacer(Modifier.width(12.dp))
                AmPmWheel(isAm) { isAm = it }
            }
        }

        item { RepeatDaysRow(selectedDays) }
        item { LabelRow(label) { label = it } }
        item { SnoozeRow(snoozeEnabled, snoozeMinutes) { e, m -> snoozeEnabled = e; snoozeMinutes = m } }
        item { MissionRow(mission) { mission = it } }

        item { Spacer(Modifier.height(40.dp)) }
    }
}

/* ============================================================
   LOOP WHEEL
   ============================================================ */

@Composable
fun LoopWheel(range: IntRange, value: Int, format: String = "%d", onChange: (Int) -> Unit) {

    val items = range.toList()
    val infinite = 10000
    val startIndex = infinite / 2 - (infinite / 2 % items.size) + items.indexOf(value)

    val state = rememberLazyListState(startIndex)
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = state,
        modifier = Modifier.height(150.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(infinite) { i ->
            val item = items[i % items.size]

            Text(
                String.format(format, item),
                fontSize = if (item == value) 34.sp else 18.sp,
                fontWeight = if (item == value) FontWeight.Bold else FontWeight.Normal,
                color = if (item == value) Color.White else Color.Gray,
                modifier = Modifier.padding(6.dp).clickable {
                    onChange(item)
                    scope.launch { state.animateScrollToItem(i) }
                }
            )
        }
    }
}

/* ============================================================
   AM PM
   ============================================================ */

@Composable
fun AmPmWheel(isAm: Boolean, onChange: (Boolean) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text("AM",
            fontSize = if (isAm) 26.sp else 18.sp,
            color = if (isAm) Color.White else Color.Gray,
            modifier = Modifier.padding(6.dp).clickable { onChange(true) })

        Text("PM",
            fontSize = if (!isAm) 26.sp else 18.sp,
            color = if (!isAm) Color.White else Color.Gray,
            modifier = Modifier.padding(6.dp).clickable { onChange(false) })
    }
}

/* ============================================================
   REPEAT DAYS
   ============================================================ */

@Composable
fun RepeatDaysRow(selected: SnapshotStateList<Int>) {

    val days = listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")

    Column(Modifier.padding(vertical = 8.dp)) {

        Text("Repeat", color = Color.White)

        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            itemsIndexed(days) { index, day ->

                val calendarDay = index + 1
                val isSelected = selected.contains(calendarDay)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color(0xFFFFA000) else Color(0xFF1E1E1E),
                    modifier = Modifier.clickable {
                        if (isSelected) selected.remove(calendarDay)
                        else selected.add(calendarDay)
                    }
                ) {
                    Text(
                        day,
                        color = if (isSelected) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/* ============================================================
   LABEL
   ============================================================ */

@Composable
fun LabelRow(label: String, onChange: (String) -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text("Label", color = Color.White)
        OutlinedTextField(label, onChange, modifier = Modifier.fillMaxWidth())
    }
}

/* ============================================================
   SNOOZE
   ============================================================ */

@Composable
fun SnoozeRow(enabled: Boolean, minutes: Int, onChange: (Boolean, Int) -> Unit) {

    val options = listOf(5, 10, 15, 20, 30)

    Column(Modifier.padding(vertical = 8.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Snooze", color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = { onChange(it, minutes) })
        }

        if (enabled) {

            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                items(options) { option ->

                    val selected = option == minutes

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color(0xFFFFA000) else Color(0xFF1E1E1E),
                        modifier = Modifier.clickable { onChange(true, option) }
                    ) {
                        Text(
                            "$option min",
                            color = if (selected) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================
   MISSION WITH PREVIEW
   ============================================================ */

@Composable
fun MissionRow(selected: MissionType, onChange: (MissionType) -> Unit) {

    val options = MissionType.values().toList()
    var expanded by remember { mutableStateOf(false) }

    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(Modifier.weight(1f)) {

            Text("Mission", color = Color.White)

            Box {
                Text(
                    selected.name,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                        .clickable { expanded = true }
                )

                DropdownMenu(expanded, { expanded = false }) {
                    options.forEach {
                        DropdownMenuItem(
                            text = { Text(it.name) },
                            onClick = {
                                onChange(it)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.weight(1f).height(110.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1E1E1E)
        ) {
            MissionPreview(selected)
        }
    }
}

/* ============================================================
   MISSION PREVIEW
   ============================================================ */

@Composable
fun MissionPreview(type: MissionType) {

    Box(
        Modifier.fillMaxSize().padding(12.dp),
        contentAlignment = Alignment.Center
    ) {

        when (type) {

            MissionType.MATH ->
                Text("3 + 7 = ?", color = Color.White, fontSize = 20.sp)

            MissionType.MEMORY ->
                Text("4 9 2 7", color = Color.White, fontSize = 20.sp)

            MissionType.PATTERN ->
                Text("🔴 🔵 🟢", fontSize = 20.sp)

            MissionType.REACTION ->
                Text("⚡ TAP FAST!", fontSize = 20.sp)

            MissionType.NONE ->
                Text("No challenge", color = Color.Gray)
        }
    }
}
