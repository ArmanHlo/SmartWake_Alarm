package com.smartwake.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

class TimerService : Service() {

    private var countDownTimer: CountDownTimer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        mediaPlayer = MediaPlayer.create(this, R.raw.alarm_sound).apply {
            isLooping = true
        }
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM_SOUND) {
            mediaPlayer?.stop()
            vibrator?.cancel()
            stopSelf()
            return START_NOT_STICKY
        }


        val timeInMillis = intent?.getLongExtra(TIME_EXTRA, 0) ?: 0
        if (timeInMillis <= 0) {
            stopSelf()
            return START_NOT_STICKY
        }

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Timer")
            .setContentText("Timer is running.")
            .setSmallIcon(R.drawable.ic_launcher_smartwake)
            .build()

        startForeground(1, notification)

        countDownTimer = object : CountDownTimer(timeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val intentUpdate = Intent(TIMER_UPDATE)
                intentUpdate.putExtra(TIME_EXTRA, millisUntilFinished)
                LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intentUpdate)
            }

            override fun onFinish() {
                mediaPlayer?.start()
                if (vibrator?.hasVibrator() == true) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0))
                }

                val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
                if (!powerManager.isInteractive) {
                    powerManager.newWakeLock(
                        PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                        "SmartWakeAlarm:TimerWakeLock"
                    ).acquire(10000L)
                }

                val alarmIntent = Intent(applicationContext, AlarmActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra("IS_TIMER", true)
                }
                startActivity(alarmIntent)

                val intentUpdate = Intent(TIMER_UPDATE).putExtra(TIME_EXTRA, 0L)
                LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intentUpdate)
            }
        }.start()

        return START_STICKY
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        mediaPlayer?.stop()
        vibrator?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Timer Service Channel", NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val TIMER_UPDATE = "timer_update"
        const val TIME_EXTRA = "time_extra"
        const val CHANNEL_ID = "TimerServiceChannel"
        const val ACTION_STOP_ALARM_SOUND = "action_stop_alarm_sound"
    }
}
