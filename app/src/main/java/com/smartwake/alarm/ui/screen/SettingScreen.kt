package com.smartwake.alarm.ui.screen

import android.content.Context
import android.content.Intent
import android.media.*
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("smartwake_prefs", Context.MODE_PRIVATE)
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)

    /* ---------- STATE ---------- */
    var vibration by remember { mutableStateOf(prefs.getBoolean("vibration", true)) }
    var format24h by remember { mutableStateOf(prefs.getBoolean("format24h", false)) }
    var fadeIn by remember { mutableStateOf(prefs.getBoolean("fadein", false)) }
    var nightMode by remember { mutableStateOf(prefs.getBoolean("night", false)) }
    var profile by remember { mutableStateOf(prefs.getString("profile", "Work") ?: "Work") }
    var volume by remember { mutableStateOf(audioManager.getStreamVolume(AudioManager.STREAM_ALARM).toFloat()) }
    var ringtoneUri by remember {
        mutableStateOf(prefs.getString("ringtone", Settings.System.DEFAULT_ALARM_ALERT_URI.toString()) ?: "")
    }
    var defaultSnooze by remember { mutableStateOf(prefs.getFloat("snooze", 5f)) }

    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    // Cleanup player on dispose
    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        uri?.let {
            ringtoneUri = it.toString()
            prefs.edit().putString("ringtone", ringtoneUri).apply()
        }
    }

    fun playPreview() {
        try {
            player?.stop()
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(context, Uri.parse(ringtoneUri))
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun doTestVibration() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { SectionHeader("Appearance") }
            item {
                PreferenceSwitch(
                    title = "Dark Mode",
                    subtitle = "Switch between light and dark themes",
                    icon = Icons.Default.Brightness4,
                    checked = darkTheme,
                    onCheckedChange = onThemeChange
                )
            }
            item {
                PreferenceSwitch(
                    title = "24-Hour Format",
                    subtitle = "Use 24-hour time display",
                    icon = Icons.Default.AccessTime,
                    checked = format24h,
                    onCheckedChange = {
                        format24h = it
                        prefs.edit().putBoolean("format24h", it).apply()
                    }
                )
            }

            item { SectionHeader("Alarm Behavior") }
            item {
                PreferenceSwitch(
                    title = "Vibration",
                    subtitle = "Vibrate during alarms",
                    icon = Icons.Default.Vibration,
                    checked = vibration,
                    onCheckedChange = {
                        vibration = it
                        prefs.edit().putBoolean("vibration", it).apply()
                        if (it) doTestVibration()
                    }
                )
            }
            item {
                PreferenceSwitch(
                    title = "Fade-in Alarm",
                    subtitle = "Gradually increase volume",
                    icon = Icons.Default.VolumeUp,
                    checked = fadeIn,
                    onCheckedChange = {
                        fadeIn = it
                        prefs.edit().putBoolean("fadein", it).apply()
                    }
                )
            }
            item {
                PreferenceSwitch(
                    title = "Night Mode",
                    subtitle = "Dim UI during active alarms at night",
                    icon = Icons.Default.NightsStay,
                    checked = nightMode,
                    onCheckedChange = {
                        nightMode = it
                        prefs.edit().putBoolean("night", it).apply()
                    }
                )
            }

            item { SectionHeader("Sound & Snooze") }
            item {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Alarm Volume: ${(volume / maxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyLarge)
                    }
                    Slider(
                        value = volume,
                        onValueChange = {
                            volume = it
                            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, it.toInt(), 0)
                        },
                        valueRange = 0f..maxVolume.toFloat(),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            item {
                PreferenceClickable(
                    title = "Default Ringtone",
                    subtitle = "Tap to change the alarm sound",
                    icon = Icons.Default.MusicNote,
                    onClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(ringtoneUri))
                        }
                        ringtoneLauncher.launch(intent)
                    },
                    trailing = {
                        IconButton(onClick = { playPreview() }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Preview")
                        }
                    }
                )
            }

            item {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Snooze, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Default Snooze: ${defaultSnooze.toInt()} min", style = MaterialTheme.typography.bodyLarge)
                    }
                    Slider(
                        value = defaultSnooze,
                        onValueChange = {
                            defaultSnooze = it
                            prefs.edit().putFloat("snooze", it).apply()
                        },
                        valueRange = 1f..30f,
                        steps = 29,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            item { SectionHeader("Application") }
            item {
                PreferenceClickable(
                    title = "Current Profile",
                    subtitle = profile,
                    icon = Icons.Default.Person,
                    onClick = { /* Could show profile selector dialog */ }
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("SmartWake Alarm Pro", fontWeight = FontWeight.Bold)
                        Text("Version 1.0.4", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("All-in-one professional clock system with intelligent wake-up missions.", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun PreferenceSwitch(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun PreferenceClickable(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}
