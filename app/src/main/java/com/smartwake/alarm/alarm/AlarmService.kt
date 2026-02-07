package com.smartwake.alarm.alarm

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.*
import android.net.Uri
import android.os.*
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.smartwake.alarm.AlarmActivity
import com.smartwake.alarm.R
import com.smartwake.alarm.AlarmChallages.MissionType

class AlarmService : Service() {

    companion object {
        const val CHANNEL_ID = "alarm-active-channel-v2"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_STOP = "STOP_ALARM"
        const val ACTION_PAUSE = "PAUSE_ALARM"
        const val ACTION_RESUME = "RESUME_ALARM"
        const val ACTION_MARK_STARTED = "MARK_STARTED"
        const val ACTION_IS_SNOOZED = "IS_SNOOZED"

        const val EXTRA_MISSION = "extra_mission"
        const val EXTRA_IS_STARTED = "extra_is_started"
        const val EXTRA_ALARM_ID = "ALARM_ID"
        const val EXTRA_SNOOZE_UNTIL = "extra_snooze_until"
        private const val TAG = "AlarmService"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var vibrator: Vibrator? = null
    private lateinit var audioManager: AudioManager
    private lateinit var telephonyManager: TelephonyManager
    
    private var currentMission: MissionType = MissionType.NONE
    private var isMissionStarted: Boolean = false
    private var isSnoozed: Boolean = false
    private var snoozeUntil: Long = 0L
    private var alarmId: Int = -1
    private var fadeHandler = Handler(Looper.getMainLooper())

    private val handler = Handler(Looper.getMainLooper())
    private val relaunchRunnable = object : Runnable {
        override fun run() {
            if (shouldRelaunch()) {
                relaunchActivity()
            }
            handler.postDelayed(this, 3000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        createChannel()
        acquireWakeLock()
        handler.post(relaunchRunnable)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val missionName = intent?.getStringExtra(EXTRA_MISSION) ?: currentMission.name
        currentMission = MissionType.valueOf(missionName)
        
        if (intent?.hasExtra(EXTRA_ALARM_ID) == true) {
            alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        }

        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PAUSE -> {
                pauseAlarm()
                return START_STICKY
            }
            ACTION_RESUME -> {
                isSnoozed = false
                snoozeUntil = 0L
                resumeAlarm()
                return START_STICKY
            }
            ACTION_MARK_STARTED -> {
                isMissionStarted = true
                return START_STICKY
            }
            ACTION_IS_SNOOZED -> {
                isSnoozed = true
                snoozeUntil = intent.getLongExtra(EXTRA_SNOOZE_UNTIL, 0L)
                pauseAlarm()
                return START_STICKY
            }
        }

        startForeground(NOTIFICATION_ID, buildNotification(currentMission))
        startAlarm()

        return START_STICKY
    }

    private fun shouldRelaunch(): Boolean {
        if (currentMission == MissionType.NONE) return false

        val hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            val callState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                telephonyManager.callState
            } else {
                @Suppress("DEPRECATION")
                telephonyManager.callState
            }
            if (callState != TelephonyManager.CALL_STATE_IDLE) return false
        }
        return true
    }

    private fun relaunchActivity() {
        val intent = Intent(this, AlarmActivity::class.java).apply {
            putExtra(EXTRA_MISSION, currentMission.name)
            putExtra(EXTRA_IS_STARTED, isMissionStarted)
            putExtra("ALARM_ID", alarmId)
            if (isSnoozed) {
                putExtra(EXTRA_SNOOZE_UNTIL, snoozeUntil)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun startAlarm() {
        if (mediaPlayer?.isPlaying == true) return

        val prefs = getSharedPreferences("smartwake_prefs", MODE_PRIVATE)
        val ringtoneUriStr = prefs.getString("ringtone", android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI.toString())
        val useVibration = prefs.getBoolean("vibration", true)
        val useFadeIn = prefs.getBoolean("fadein", false)

        try {
            val ringtoneUri = Uri.parse(ringtoneUriStr)
            
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@AlarmService, ringtoneUri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
            }

            if (useFadeIn) {
                mediaPlayer?.setVolume(0.1f, 0.1f)
                startFadeIn()
            }

            mediaPlayer?.start()

            if (useVibration) {
                val pattern = longArrayOf(0, 1000, 1000)
                if (Build.VERSION.SDK_INT >= 26) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to play alarm", e)
        }
    }

    private fun startFadeIn() {
        var currentVol = 0.1f
        val interval = 2000L
        
        val fadeRunnable = object : Runnable {
            override fun run() {
                if (mediaPlayer?.isPlaying == true && currentVol < 1.0f) {
                    currentVol += 0.05f
                    mediaPlayer?.setVolume(currentVol, currentVol)
                    fadeHandler.postDelayed(this, interval)
                }
            }
        }
        fadeHandler.postDelayed(fadeRunnable, interval)
    }

    private fun pauseAlarm() {
        mediaPlayer?.pause()
        vibrator?.cancel()
        fadeHandler.removeCallbacksAndMessages(null)
    }

    private fun resumeAlarm() {
        if (mediaPlayer != null && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            
            val prefs = getSharedPreferences("smartwake_prefs", MODE_PRIVATE)
            if (prefs.getBoolean("vibration", true)) {
                val pattern = longArrayOf(0, 1000, 1000)
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            }
        }
    }

    private fun buildNotification(mission: MissionType): Notification {
        val intent = Intent(this, AlarmActivity::class.java).apply {
            putExtra(EXTRA_MISSION, mission.name)
            putExtra(EXTRA_IS_STARTED, isMissionStarted)
            putExtra("ALARM_ID", alarmId)
            if (isSnoozed) {
                putExtra(EXTRA_SNOOZE_UNTIL, snoozeUntil)
            }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SmartWake Alarm Active")
            .setContentText("Tap to return to your mission.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SmartWake:AlarmServiceLock").apply {
            setReferenceCounted(false)
            acquire(10 * 60 * 1000L)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(relaunchRunnable)
        fadeHandler.removeCallbacksAndMessages(null)
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Active Alarm",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                setShowBadge(false)
                setSound(null, null)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
