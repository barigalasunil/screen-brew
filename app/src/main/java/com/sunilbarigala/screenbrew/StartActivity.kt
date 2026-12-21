package com.sunilbarigala.screenbrew

import android.app.Activity
import android.content.Intent
import android.widget.Toast

// Invisible trampoline. Android blocks starting a foreground service from the
// background (for example when another app is on screen). A Quick Settings tap
// may launch an activity, and an app with a visible activity may start the
// service, so the tile falls back to this when the direct start is refused.
class StartActivity : Activity() {
    private var handled = false

    override fun onResume() {
        super.onResume()
        if (handled) return
        handled = true
        val minutes = intent.getIntExtra(AwakeService.EXTRA_MINUTES, 5)
        try {
            AwakeService.begin(minutes)
            startForegroundService(
                Intent(this, AwakeService::class.java)
                    .putExtra(AwakeService.EXTRA_MINUTES, minutes)
            )
            DiagLog.note(this, "start_via_activity", "minutes=$minutes")
        } catch (t: Throwable) {
            AwakeService.end()
            DiagLog.error(this, "start via activity", t)
            Toast.makeText(this, "Screen Brew error: ${t.javaClass.simpleName}",
                Toast.LENGTH_LONG).show()
        }
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
