package com.smartwake.alarm

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.smartwake.alarm.ui.navigation.BottomBar
import com.smartwake.alarm.ui.navigation.NavGraph
import com.smartwake.alarm.ui.theme.SmartWakeAlarmTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()
        requestExactAlarmPermissionIfNeeded()
        requestIgnoreBatteryOptimizationsIfNeeded()

        setContent {

            /* ---------- GLOBAL THEME STATE ---------- */

            var darkTheme by remember { mutableStateOf(false) }

            SmartWakeAlarmTheme(darkTheme = darkTheme) {

                val navController = rememberNavController()

                Scaffold(
                    bottomBar = {
                        BottomBar(navController)
                    }
                ) { padding ->

                    Box(modifier = Modifier.padding(padding)) {

                        NavGraph(
                            navController = navController,
                            darkTheme = darkTheme,
                            onThemeChange = { darkTheme = it }
                        )
                    }
                }
            }
        }
    }

    /* ---------- PERMISSIONS ---------- */

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    private fun requestExactAlarmPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        val prefs = getSharedPreferences("smartwake_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("exact_alarm_asked", false)) return

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        if (!alarmManager.canScheduleExactAlarms()) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            } catch (_: Exception) { }
        }

        prefs.edit().putBoolean("exact_alarm_asked", true).apply()
    }

    private fun requestIgnoreBatteryOptimizationsIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return

        val prefs = getSharedPreferences("smartwake_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("battery_opt_asked", false)) return

        val powerManager = getSystemService(POWER_SERVICE) as PowerManager

        if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } catch (_: Exception) { }
        }

        prefs.edit().putBoolean("battery_opt_asked", true).apply()
    }
}
