package com.smartwake.alarm.alarm

import android.app.*
import android.content.Intent
import android.media.*
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smartwake.alarm.AlarmActivity
import com.smartwake.alarm.R
import com.smartwake.alarm.AlarmChallages.MissionType

class AlarmService : Service() {

    companion object {
        const val CHANNEL_ID = "alarm-channel"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_STOP = "STOP_ALARM"
        const val ACTION_PAUSE = "PAUSE_ALARM"
        const val ACTION_RESUME = "RESUME_ALARM"

        const val EXTRA_MISSION = "extra_mission"
        private const val TAG = "AlarmService"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var audioManager: AudioManager
    private var previousVolume = 0

    override fun onCreate() {
        super.onCreate()

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        createChannel()
        acquireWakeLock()
        forceMaxVolume()

        Log.d(TAG, "Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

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
                resumeAlarm()
                return START_STICKY
            }
        }

        val missionName =
            intent?.getStringExtra(EXTRA_MISSION) ?: MissionType.NONE.name

        val mission = MissionType.valueOf(missionName)

        startForeground(NOTIFICATION_ID, buildNotification(mission))
        startAlarm()

        Log.d(TAG, "Alarm started with mission=$missionName")

        return START_STICKY
    }

    /* ================= ALARM SOUND ================= */

    private fun startAlarm() {

        if (mediaPlayer?.isPlaying == true) return

        try {

            val alarmUri =
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {

                    setDataSource(this@AlarmService, alarmUri)

                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )

                    isLooping = true
                    prepare()
                }
            }

            mediaPlayer?.start()

        } catch (e: Exception) {
            Log.e(TAG, "Failed to play alarm", e)
        }
    }

    private fun pauseAlarm() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            Log.d(TAG, "Alarm paused")
        }
    }

    private fun resumeAlarm() {
        if (mediaPlayer != null && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            Log.d(TAG, "Alarm resumed")
        }
    }

    private fun forceMaxVolume() {

        previousVolume =
            audioManager.getStreamVolume(AudioManager.STREAM_ALARM)

        audioManager.setStreamVolume(
            AudioManager.STREAM_ALARM,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            0
        )
    }

    private fun restoreVolume() {
        audioManager.setStreamVolume(
            AudioManager.STREAM_ALARM,
            previousVolume,
            0
        )
    }

    /* ================= NOTIFICATION ================= */

    private fun buildNotification(mission: MissionType): Notification {

        val alarmUiIntent = Intent(this, AlarmActivity::class.java).apply {
            putExtra(EXTRA_MISSION, mission.name)
            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val fullScreenIntent = PendingIntent.getActivity(
            this,
            0,
            alarmUiIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationText =
            if (mission == MissionType.NONE) {
                "Tap to dismiss or snooze alarm"
            } else {
                "Complete mission to stop alarm"
            }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SmartWake Alarm")
            .setContentText(notificationText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenIntent, true)
            .build()
    }

    /* ================= WAKE LOCK ================= */

    private fun acquireWakeLock() {

        val pm = getSystemService(POWER_SERVICE) as PowerManager

        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SmartWake:AlarmServiceLock"
        ).apply {
            setReferenceCounted(false)
            acquire(10 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        wakeLock = null
    }

    /* ================= LIFECYCLE ================= */

    override fun onDestroy() {

        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        restoreVolume()
        releaseWakeLock()

        Log.d(TAG, "Service destroyed")

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /* ================= CHANNEL ================= */

    private fun createChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm notifications"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
