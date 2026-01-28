package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.data.AlarmEntity

@Composable
fun AddAlarmScreen(
    alarm: AlarmEntity? = null,
    onCancel: () -> Unit,
    onSave: (
        hour: Int,
        minute: Int,
        repeatDays: String,
        label: String,
        snooze: Boolean
    ) -> Unit
) {

    /* ---------- STATE ---------- */

    val initialHour24 = alarm?.hour ?: 6

    var hour by remember {
        mutableStateOf(
            when {
                initialHour24 == 0 -> 12
                initialHour24 > 12 -> initialHour24 - 12
                else -> initialHour24
            }
        )
    }

    var minute by remember { mutableStateOf(alarm?.minute ?: 30) }

    var isAm by remember {
        mutableStateOf(initialHour24 < 12)
    }

    var label by remember { mutableStateOf(alarm?.label ?: "Alarm") }
    var snooze by remember { mutableStateOf(alarm?.snooze ?: true) }

    val selectedDays = remember {
        mutableStateListOf<Int>().apply {
            alarm?.repeatDays
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.let { addAll(it) }
        }
    }

    /* ---------- UI ---------- */

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {

        /* ---------- TOP BAR ---------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onCancel) {
                Text("Cancel", color = Color(0xFFFFA000))
            }

            Text(
                text = if (alarm == null) "Add Alarm" else "Edit Alarm",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            TextButton(
                onClick = {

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
                        label.trim(),
                        snooze
                    )
                }
            ) {
                Text("Save", color = Color(0xFFFFA000))
            }
        }

        /* ---------- TIME PICKER ---------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TimeWheel(
                range = 1..12,
                value = hour,
                onValueChange = { hour = it }
            )

            Spacer(modifier = Modifier.width(24.dp))

            TimeWheel(
                range = 0..59,
                value = minute,
                format = "%02d",
                onValueChange = { minute = it }
            )

            Spacer(modifier = Modifier.width(24.dp))

            AmPmWheel(
                isAm = isAm,
                onChange = { isAm = it }
            )
        }

        /* ---------- OPTIONS ---------- */

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            item { RepeatDaysRow(selectedDays) }
            item { LabelRow(label, onChange = { label = it }) }
            item { SnoozeRow(snooze, onToggle = { snooze = it }) }
        }
    }
}

/* ---------------- TIME WHEEL ---------------- */

@Composable
private fun TimeWheel(
    range: IntRange,
    value: Int,
    format: String = "%d",
    onValueChange: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.height(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(range.toList()) { item ->
            Text(
                text = String.format(format, item),
                fontSize = if (item == value) 36.sp else 20.sp,
                fontWeight = if (item == value) FontWeight.Bold else FontWeight.Normal,
                color = if (item == value) Color.White else Color.Gray,
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .clickable { onValueChange(item) }
            )
        }
    }
}

/* ---------------- AM / PM ---------------- */

@Composable
private fun AmPmWheel(
    isAm: Boolean,
    onChange: (Boolean) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "AM",
            fontSize = if (isAm) 28.sp else 20.sp,
            fontWeight = if (isAm) FontWeight.Bold else FontWeight.Normal,
            color = if (isAm) Color.White else Color.Gray,
            modifier = Modifier
                .padding(8.dp)
                .clickable { onChange(true) }
        )

        Text(
            text = "PM",
            fontSize = if (!isAm) 28.sp else 20.sp,
            fontWeight = if (!isAm) FontWeight.Bold else FontWeight.Normal,
            color = if (!isAm) Color.White else Color.Gray,
            modifier = Modifier
                .padding(8.dp)
                .clickable { onChange(false) }
        )
    }
}

/* ---------------- REPEAT DAYS ---------------- */

@Composable
private fun RepeatDaysRow(selectedDays: MutableList<Int>) {
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text("Repeat", color = Color.White)

        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEachIndexed { index, day ->
                val dayIndex = index + 1
                val selected = selectedDays.contains(dayIndex)

                Text(
                    text = day,
                    color = if (selected) Color.Black else Color.White,
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFFFFA000)
                            else Color(0xFF1E1E1E),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clickable {
                            if (selected) selectedDays.remove(dayIndex)
                            else selectedDays.add(dayIndex)
                        }
                )
            }
        }
    }
}

/* ---------------- LABEL ---------------- */

@Composable
private fun LabelRow(
    label: String,
    onChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text("Label", color = Color.White)

        OutlinedTextField(
            value = label,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/* ---------------- SNOOZE ---------------- */

@Composable
private fun SnoozeRow(
    snooze: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1E1E1E),
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Snooze", color = Color.White)
            Switch(checked = snooze, onCheckedChange = onToggle)
        }
    }
}
