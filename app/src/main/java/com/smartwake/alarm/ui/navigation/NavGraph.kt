package com.smartwake.alarm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.smartwake.alarm.ui.screen.AlarmScreen
import com.smartwake.alarm.ui.screen.TimerScreen
import com.smartwake.alarm.ui.screen.StopwatchScreen
import com.smartwake.alarm.ui.screen.SettingScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Alarm.route
    ) {

        composable(BottomNavItem.Alarm.route) {
            AlarmScreen()
        }

        // ✅ FIXED TIMER ROUTE
        composable(BottomNavItem.Timer.route) { backStackEntry ->
            TimerScreen(backStackEntry = backStackEntry)
        }

        composable(BottomNavItem.Stopwatch.route) {
            StopwatchScreen()
        }

        composable(BottomNavItem.Setting.route) {
            SettingScreen(
                darkTheme = darkTheme,
                onThemeChange = onThemeChange
            )
        }
    }
}
