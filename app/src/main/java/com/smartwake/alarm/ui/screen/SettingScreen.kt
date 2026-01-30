package com.smartwake.alarm.ui.screen

import android.content.Context
import android.content.Intent
import android.media.*
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("smartwake_settings", Context.MODE_PRIVATE)

    val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    val vibrator =
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)

    /* ---------- STATE ---------- */

    var vibration by remember { mutableStateOf(prefs.getBoolean("vibration", true)) }
    var format24h by remember { mutableStateOf(prefs.getBoolean("format24h", false)) }
    var fadeIn by remember { mutableStateOf(prefs.getBoolean("fadein", false)) }
    var nightMode by remember { mutableStateOf(prefs.getBoolean("night", false)) }

    var profile by remember {
        mutableStateOf(prefs.getString("profile", "Work") ?: "Work")
    }

    var volume by remember {
        mutableStateOf(audioManager.getStreamVolume(AudioManager.STREAM_ALARM).toFloat())
    }

    var defaultSnooze by remember {
        mutableStateOf(prefs.getFloat("snooze", 5f))
    }

    var ringtoneUri by remember {
        mutableStateOf(
            prefs.getString("ringtone", Settings.System.DEFAULT_ALARM_ALERT_URI.toString())!!
        )
    }

    var player: MediaPlayer? by remember { mutableStateOf(null) }

    /* ---------- RINGTONE PICKER ---------- */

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
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(context, Uri.parse(ringtoneUri))
            setAudioStreamType(AudioManager.STREAM_ALARM)
            prepare()
            start()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item { Title("Appearance") }

        item {
            SwitchRow("Dark Theme", darkTheme, onThemeChange)
        }

        item { Title("Alarm Behavior") }

        item {
            SwitchRow("Vibration", vibration) {
                vibration = it
                prefs.edit().putBoolean("vibration", it).apply()

                if (it) {
                    if (Build.VERSION.SDK_INT >= 26)
                        vibrator.vibrate(VibrationEffect.createOneShot(200, 100))
                    else vibrator.vibrate(200)
                }
            }
        }

        item {
            SwitchRow("24 Hour Format", format24h) {
                format24h = it
                prefs.edit().putBoolean("format24h", it).apply()
            }
        }

        item {
            SwitchRow("Fade-in Alarm", fadeIn) {
                fadeIn = it
                prefs.edit().putBoolean("fadein", it).apply()
            }
        }

        item {
            SwitchRow("Night Mode Alarms", nightMode) {
                nightMode = it
                prefs.edit().putBoolean("night", it).apply()
            }
        }

        /* ---------- VOLUME ---------- */

        item {
            Column {
                Text("Alarm Volume: ${(volume / maxVolume * 100).toInt()}%")

                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        audioManager.setStreamVolume(
                            AudioManager.STREAM_ALARM,
                            it.toInt(),
                            0
                        )
                    },
                    valueRange = 0f..maxVolume.toFloat()
                )
            }
        }

        /* ---------- RINGTONE ---------- */

        item {
            Column {
                Text("Ringtone")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_TYPE,
                                RingtoneManager.TYPE_ALARM
                            )
                        }
                        ringtoneLauncher.launch(intent)
                    }) {
                        Text("Choose")
                    }

                    OutlinedButton(onClick = { playPreview() }) {
                        Text("Preview")
                    }
                }
            }
        }

        /* ---------- SNOOZE ---------- */

        item {
            SliderRow("Default Snooze (min)", defaultSnooze, 1f..30f) {
                defaultSnooze = it
                prefs.edit().putFloat("snooze", it).apply()
            }
        }

        /* ---------- PROFILE ---------- */

        item {
            ProfileRow(profile) {
                profile = it
                prefs.edit().putString("profile", it).apply()
            }
        }

        item { Title("About") }

        item {
            Text("SmartWake Alarm v1.0\nPro Clock System")
        }
    }
}

/* ---------- UI COMPONENTS ---------- */

@Composable fun Title(text: String) = Text(text, style = MaterialTheme.typography.titleMedium)

@Composable
fun SwitchRow(title: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(title)
        Switch(checked, onToggle)
    }
}

@Composable
fun SliderRow(title: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Text("$title: ${value.toInt()}")
        Slider(value, onChange, valueRange = range)
    }
}

@Composable
fun ProfileRow(selected: String, onChange: (String) -> Unit) {

    val options = listOf("Work", "Weekend", "Custom")
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text("Alarm Profile")

        Box {
            Text(
                selected,
                modifier = Modifier.fillMaxWidth().padding(12.dp).clickable { expanded = true }
            )

            DropdownMenu(expanded, { expanded = false }) {
                options.forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = {
                        onChange(it)
                        expanded = false
                    })
                }
            }
        }
    }
}
