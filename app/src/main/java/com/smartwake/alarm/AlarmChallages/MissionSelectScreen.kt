package com.smartwake.alarm.AlarmChallages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/* ---------------- SCREEN ---------------- */

@Composable
fun MissionSelectScreen(
    onSelect: (MissionType) -> Unit
) {

    val missions = MissionType.values().toList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(missions) { mission ->
            MissionCard(mission, onSelect)
        }
    }
}

/* ---------------- CARD ---------------- */

@Composable
fun MissionCard(
    mission: MissionType,
    onSelect: (MissionType) -> Unit
) {

    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(mission) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                missionTitle(mission),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(6.dp))

            Text(
                missionDescription(mission),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/* ---------------- TEXT HELPERS ---------------- */

fun missionTitle(m: MissionType) = when (m) {
    MissionType.MEMORY -> "🧠 Memory Challenge"
    MissionType.PATTERN -> "🎨 Pattern Match"
    MissionType.REACTION -> "⚡ Quick Reaction"
    MissionType.MATH -> "➗ Math Challenge"
    MissionType.NONE -> "😴 No Mission"
}

fun missionDescription(m: MissionType) = when (m) {
    MissionType.MEMORY -> "Remember numbers to stop alarm"
    MissionType.PATTERN -> "Repeat flashing color pattern"
    MissionType.REACTION -> "Tap the moving target fast"
    MissionType.MATH -> "Solve math problems to wake up"
    MissionType.NONE -> "Disable alarm instantly"
}

/* ---------------- PREVIEW ---------------- */

@Preview(showBackground = true)
@Composable
fun MissionPreview() {
    MissionSelectScreen(onSelect = {})
}
