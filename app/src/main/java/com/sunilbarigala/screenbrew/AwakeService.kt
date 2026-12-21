package com.sunilbarigala.screenbrew

import android.app.*
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.*
import android.widget.RemoteViews
import android.service.quicksettings.TileService

@Suppress("DEPRECATION")
class AwakeService : Service() {

    companion object {
        const val ACTION_STOP = "com.sunilbarigala.screenbrew.STOP"
        const val EXTRA_MINUTES = "minutes"   // 0 = until turned off
        private const val CHANNEL = "screenbrew_timer"  // new id: old "awake" channel was LOW importance
        private const val NOTIF_ID = 1

        @Volatile var endAt = 0L        // 0 = off, Long.MAX_VALUE = indefinite
        @Volatile var minutes = 0
        @Volatile var running = false   // true only once the service really started

        fun isActive() = endAt == Long.MAX_VALUE || endAt > System.currentTimeMillis()

        fun begin(minutes: Int) {
            this.minutes = minutes
            endAt = if (minutes <= 0) Long.MAX_VALUE
            else System.currentTimeMillis() + minutes * 60_000L
        }

        fun end() { endAt = 0L; minutes = 0 }
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stopRunnable = Runnable { stopAwake() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAwake()
            return START_NOT_STICKY
        }
        val mins = intent?.getIntExtra(EXTRA_MINUTES, 5) ?: 5
        try {
            begin(mins)
            startAwake(mins)
            DiagLog.note(this, "service_start", "minutes=$mins")
        } catch (t: Throwable) {
            DiagLog.error(this, "service start", t)
            end()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startAwake(mins: Int) {
        // Must call startForeground quickly after startForegroundService().
        createChannel()
        val note = buildNotification(mins)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, note)
        }

        running = true
        try { getSystemService(NotificationManager::class.java).cancel(2) } catch (_: Throwable) {}

        handler.removeCallbacks(stopRunnable)
        wakeLock?.let { if (it.isHeld) it.release() }

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, "ScreenBrew:screen").apply {
            if (mins > 0) acquire(mins * 60_000L) else acquire()
        }
        DiagLog.note(this, "wakelock", "held=${wakeLock?.isHeld}")
        if (mins > 0) handler.postDelayed(stopRunnable, mins * 60_000L)
    }

    private fun stopAwake() {
        handler.removeCallbacks(stopRunnable)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        running = false
        end()
        try { stopForeground(STOP_FOREGROUND_REMOVE) } catch (_: Throwable) {}
        stopSelf()
        try {
            TileService.requestListeningState(
                this, ComponentName(this, AwakeTileService::class.java))
        } catch (_: Throwable) {}
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(stopRunnable)
        wakeLock?.let { if (it.isHeld) it.release() }
        end()
        super.onDestroy()
    }

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        // Remove the old low-importance channel from earlier versions (ignored if in use).
        try { nm.deleteNotificationChannel("awake") } catch (_: Throwable) {}
        val channel = NotificationChannel(
            CHANNEL, "Screen Brew timer", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Shows the screen-awake countdown while Screen Brew is on"
            setSound(null, null)          // no sound
            enableVibration(false)        // no buzz
            enableLights(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(mins: Int): Notification {
        val stopIntent = PendingIntent.getService(
            this, 0,
            Intent(this, AwakeService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Custom layout so the countdown sits on its own line and looks the
        // same on every phone (vendors place the default timer differently).
        val rv = RemoteViews(packageName, R.layout.notification_timer)
        val nowElapsed = SystemClock.elapsedRealtime()
        if (mins > 0) {
            val remaining = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
            rv.setChronometerCountDown(R.id.timer, true)
            rv.setChronometer(R.id.timer, nowElapsed + remaining, "%s left", true)
        } else {
            rv.setChronometerCountDown(R.id.timer, false)
            rv.setChronometer(R.id.timer, nowElapsed, "%s awake", true)
        }

        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_brew)
            .setContentTitle("Screen is staying awake")
            .setContentText(if (mins > 0) "Timer running" else "Until you turn it off")
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setStyle(Notification.DecoratedCustomViewStyle())
            .setCustomContentView(rv)
            .setShowWhen(false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(Notification.Action.Builder(null, "Turn off", stopIntent).build())
            .build()
    }
}
