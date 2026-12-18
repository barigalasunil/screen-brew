package com.sunilbarigala.screenbrew

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class AwakeTileService : TileService() {

    // Minutes; 0 = until turned off. Tap cycles through these, then turns off.
    private val steps = intArrayOf(5, 15, 30, 60, 0)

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
            if (!AwakeService.isActive()) {
                start(steps.first())
            } else {
                val i = steps.indexOf(AwakeService.minutes)
                if (i == -1 || i == steps.lastIndex) stop() else start(steps[i + 1])
            }
        } catch (t: Throwable) {
            AwakeService.end()
            DiagLog.error(this, "tile click", t)
            Toast.makeText(this, "Screen Brew error: ${t.javaClass.simpleName}",
                Toast.LENGTH_LONG).show()
        }
        startTicker()
    }

    private fun start(minutes: Int) {
        AwakeService.begin(minutes)
        startForegroundService(
            Intent(this, AwakeService::class.java).putExtra(AwakeService.EXTRA_MINUTES, minutes)
        )
    }

    private fun stop() {
        AwakeService.end()
        startService(Intent(this, AwakeService::class.java).setAction(AwakeService.ACTION_STOP))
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
                    tile.subtitle = "Off"
                }
                AwakeService.minutes == 0 -> {
                    tile.label = "Screen on"
                    tile.subtitle = "Until off"
                }
                else -> {
                    tile.label = "${formatLeft(AwakeService.endAt - System.currentTimeMillis())} left"
                    tile.subtitle = "Screen Brew"
                }
            }
            tile.updateTile()

            val now = System.currentTimeMillis()
            if (now - lastTextLog > 10_000) {
                lastTextLog = now
                DiagLog.note(this, "tile_text", "${tile.label} | ${tile.subtitle}")
            }
        } catch (t: Throwable) {
            DiagLog.error(this, "tile refresh", t)
        }
    }

    private fun formatLeft(ms: Long): String {
        val total = (ms / 1000).coerceAtLeast(0)
        val h = total / 3600
        val m = (total % 3600) / 60
        val sec = total % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
    }
}
