package com.smartwake.alarm.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Alarm : BottomNavItem("alarm", "Alarm", Icons.Default.Alarm)
    object Timer : BottomNavItem("timer", "Timer", Icons.Default.Timer)
    object Stopwatch : BottomNavItem("stopwatch", "Stopwatch", Icons.Default.Schedule)
    object Setting : BottomNavItem("setting", "Setting", Icons.Default.Settings)
}
