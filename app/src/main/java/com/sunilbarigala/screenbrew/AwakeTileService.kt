package com.sunilbarigala.screenbrew

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class AwakeTileService : TileService() {

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            if (AwakeService.isActive() && AwakeService.minutes > 0) {
                handler.postDelayed(this, 1000)
            }
        }
    }

    private fun startTicker() {
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onTileAdded() {
        DiagLog.note(this, "tile_added")
    }

    override fun onStartListening() {
        DiagLog.note(this, "tile_listening")
        startTicker()
    }

    override fun onStopListening() {
        handler.removeCallbacks(ticker)
    }

    override fun onClick() {
        DiagLog.note(this, "tile_click",
            "active=${AwakeService.isActive()} minutes=${AwakeService.minutes}")
        try {
            // The list comes from the user's settings (default 5, 15, 30, 60, until off).
            val steps = DurationPrefs.steps(this)
            if (!AwakeService.isActive()) {
                start(steps.first())
            } else {
                val next = DurationPrefs.nextAfter(AwakeService.minutes, steps)
                if (next == null) stop() else start(next)
            }
        } catch (t: Throwable) {
            AwakeService.end()
            DiagLog.error(this, "tile click", t)
            Toast.makeText(this, "Screen Brew error: ${t.javaClass.simpleName}",
                Toast.LENGTH_LONG).show()
        }
        startTicker()
    }

    // ---------------------------------------------------------------------
    // Starting. Phone makers handle "start a foreground service from the
    // background" differently, so there are three layers:
    //   1. start the service directly (no flicker)
    //   2. launch an invisible activity from the tile, which may start it
    //   3. post a notification; tapping it is always allowed to start it
    // A watchdog checks that the service really came up, because some phones
    // block it silently without throwing an error.
    // ---------------------------------------------------------------------

    private fun serviceIntent(minutes: Int) =
        Intent(this, AwakeService::class.java).putExtra(AwakeService.EXTRA_MINUTES, minutes)

    private fun start(minutes: Int) {
        AwakeService.begin(minutes)
        var viaActivity = false
        try {
            startForegroundService(serviceIntent(minutes))
        } catch (t: Throwable) {
            DiagLog.note(this, "fgs_blocked", "${t.javaClass.simpleName}: trying activity")
            viaActivity = launchViaActivity(minutes)
            if (!viaActivity) {
                AwakeService.end()
                promptNotification(minutes)
                return
            }
        }
        watchdog(minutes, if (viaActivity) 2 else 1)
    }

    // The Intent overload is only used below Android 14; 14+ uses the PendingIntent overload.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun launchViaActivity(minutes: Int): Boolean {
        return try {
            val intent = Intent(this, StartActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                .putExtra(AwakeService.EXTRA_MINUTES, minutes)
            if (Build.VERSION.SDK_INT >= 34) {
                val pi = PendingIntent.getActivity(
                    this, 0, intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                startActivityAndCollapse(pi)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
            true
        } catch (t: Throwable) {
            DiagLog.error(this, "launch via activity", t)
            false
        }
    }

    private fun watchdog(minutes: Int, stage: Int) {
        handler.postDelayed(Runnable {
            if (!AwakeService.isActive() || AwakeService.running) return@Runnable
            try {
                if (stage == 1) {
                    DiagLog.note(this, "watchdog", "service not running after direct start; trying activity")
                    if (launchViaActivity(minutes)) {
                        watchdog(minutes, 2)
                    } else {
                        giveUp(minutes)
                    }
                } else {
                    giveUp(minutes)
                }
            } catch (t: Throwable) {
                DiagLog.error(this, "watchdog", t)
            }
        }, 2500)
    }

    private fun giveUp(minutes: Int) {
        DiagLog.note(this, "watchdog", "service never started; showing tap-to-start notification")
        AwakeService.end()
        promptNotification(minutes)
        refresh()
    }

    private fun promptNotification(minutes: Int) {
        try {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel("prompt", "Start prompt", NotificationManager.IMPORTANCE_DEFAULT)
            )
            // Tapping a notification is an action Android always lets start a service.
            val pi = PendingIntent.getForegroundService(
                this, 1, serviceIntent(minutes),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val label = if (minutes <= 0) "until you turn it off" else
                if (minutes >= 60) "${minutes / 60} hr" else "$minutes min"
            nm.notify(2, Notification.Builder(this, "prompt")
                .setSmallIcon(R.drawable.ic_brew)
                .setContentTitle("Tap to keep your screen awake")
                .setContentText("Screen Brew · $label")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build())
            DiagLog.note(this, "prompt_shown", "minutes=$minutes")
            Toast.makeText(this, "Tap the Screen Brew notification to start",
                Toast.LENGTH_LONG).show()
        } catch (t: Throwable) {
            DiagLog.error(this, "prompt notification", t)
        }
    }

    private fun stop() {
        AwakeService.end()
        // stopService is allowed from the background; the service releases the
        // wake lock and removes its notification when it is destroyed.
        stopService(Intent(this, AwakeService::class.java))
    }

    private var lastTextLog = 0L

    private fun refresh() {
        try {
            val tile = qsTile ?: return
            val active = AwakeService.isActive()
            tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            // Many phone skins hide the small second line, so the countdown goes
            // in the main title, which is always shown.
            when {
                !active -> {
                    tile.label = "Screen Brew"
                    setSub(tile, "Off")
                }
                AwakeService.minutes == 0 -> {
                    tile.label = "Screen on"
                    setSub(tile, "Until off")
                }
                else -> {
                    tile.label = "${formatLeft(AwakeService.endAt - System.currentTimeMillis())} left"
                    setSub(tile, "Screen Brew")
                }
            }
            tile.updateTile()

            val now = System.currentTimeMillis()
            if (now - lastTextLog > 10_000) {
                lastTextLog = now
                DiagLog.note(this, "tile_text", "${tile.label} | ${subtitleOf(tile)}")
            }
        } catch (t: Throwable) {
            DiagLog.error(this, "tile refresh", t)
        }
    }

    // Tile.setSubtitle / getSubtitle only exist on Android 10 (API 29) and newer.
    private fun setSub(tile: Tile, text: String) {
        if (Build.VERSION.SDK_INT >= 29) tile.subtitle = text
    }

    private fun subtitleOf(tile: Tile): CharSequence? =
        if (Build.VERSION.SDK_INT >= 29) tile.subtitle else null

    private fun formatLeft(ms: Long): String {
        val total = (ms / 1000).coerceAtLeast(0)
        val h = total / 3600
        val m = (total % 3600) / 60
        val sec = total % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
    }
}
