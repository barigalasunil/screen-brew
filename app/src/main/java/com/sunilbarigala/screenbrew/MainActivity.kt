package com.sunilbarigala.screenbrew

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.app.StatusBarManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

// The only screen in the app: a short "how to use" guide.
// Everything else happens from the Quick Settings tile.
class MainActivity : Activity() {

    private val brown = Color.parseColor("#6B4226")
    private val amber = Color.parseColor("#F5B83D")
    private val cream = Color.parseColor("#F6F1EA")
    private val ink = Color.parseColor("#2B2118")
    private val green = Color.parseColor("#1D7A4F")

    private val match = ViewGroup.LayoutParams.MATCH_PARENT
    private val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("brew", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DiagLog.note(this, "app_open")
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.WHITE) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)
        content.addView(tv("Screen Brew starting…", 16f))

        // Ask for notifications only after the first screen is on display.
        content.post {
            if (!notifGranted()) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        render()
    }

    // ---------- helpers ----------

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun bg(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun notifGranted() = Build.VERSION.SDK_INT < 33 ||
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun tv(s: String, size: Float = 15f, bold: Boolean = false,
                   color: Int = ink, top: Int = 0) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(top), 0, 0)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = bg(cream, 16)
        setPadding(dp(16), dp(16), dp(16), dp(16))
        layoutParams = LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(12) }
        content.addView(this)
    }

    private fun stepCard(step: Int, title: String): LinearLayout {
        val c = card()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(this).apply {
            text = "$step"
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            background = bg(brown, 14)
            layoutParams = LinearLayout.LayoutParams(dp(28), dp(28))
        })
        row.addView(tv(title, 18f, true).apply { setPadding(dp(12), 0, 0, 0) })
        c.addView(row)
        return c
    }

    private fun tilePill(label: String, sub: String, active: Boolean): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg(if (active) amber else Color.parseColor("#E3DED6"), 22)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, wrap, 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            addView(tv(label, 13f, true))
            addView(tv(sub, 12f))
        }

    private fun tileRow(vararg pills: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(12), 0, dp(4))
        pills.forEach { addView(it) }
    }

    private fun notificationMock(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = bg(Color.WHITE, 14)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        layoutParams = LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(12) }
        addView(ImageView(this@MainActivity).apply {
            setImageResource(R.drawable.ic_brew)
            setColorFilter(brown)
            layoutParams = LinearLayout.LayoutParams(dp(22), dp(22))
        })
        addView(LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, wrap, 1f)
            addView(tv("Screen is staying awake", 14f, true))
            addView(tv("14:32 left", 20f, true, brown))
        })
    }

    // ---------- tile request ----------

    private fun requestTile() {
        if (Build.VERSION.SDK_INT < 33) return
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, AwakeTileService::class.java),
            "Screen Brew",
            Icon.createWithResource(this, R.drawable.ic_brew),
            mainExecutor
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
            ) {
                prefs.edit().putBoolean("tile_added", true).apply()
                render()
            }
        }
    }

    // ---------- screen ----------

    private fun render() {
        content.removeAllViews()
        try {
            renderMain()
        } catch (t: Throwable) {
            DiagLog.error(this, "render", t)
            content.addView(tv("Screen Brew could not draw its guide screen.", 16f, true))
        }
        try {
            renderDiagnostics()
        } catch (t: Throwable) {
            content.addView(tv("Diagnostics failed: $t", 12f, false, Color.GRAY, 16))
        }
    }

    private fun renderDiagnostics() {
        fun last(key: String) = DiagLog.get(this, key) ?: "never"
        val nm = getSystemService(NotificationManager::class.java)
        val pm = getSystemService(PowerManager::class.java)
        val report = listOf(
            "Screen Brew 1.5",
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}",
            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Notification permission: ${notifGranted()}",
            "Notifications enabled in system: ${nm.areNotificationsEnabled()}",
            "Timer channel: ${nm.getNotificationChannel("screenbrew_timer")?.let { "importance=${it.importance}, lockscreen=${it.lockscreenVisibility}" } ?: "not created yet"}",
            "Durations: ${DurationPrefs.cycleText(this)}",
            "Battery unrestricted: ${pm.isIgnoringBatteryOptimizations(packageName)}",
            "Awake active now: ${AwakeService.isActive()}",
            "App opened: ${last("app_open")}",
            "Tile added: ${last("tile_added")}",
            "Tile listening: ${last("tile_listening")}",
            "Tile click: ${last("tile_click")}",
            "Tile text: ${last("tile_text")}",
            "Direct start blocked: ${last("fgs_blocked")}",
            "Start via activity: ${last("start_via_activity")}",
            "Watchdog: ${last("watchdog")}",
            "Tap-to-start prompt: ${last("prompt_shown")}",
            "Service start: ${last("service_start")}",
            "Wake lock: ${last("wakelock")}",
            "Last error: ${DiagLog.get(this, "error") ?: "none"}"
        ).joinToString("\n")

        val c = card()
        c.addView(tv("Diagnostics (for troubleshooting)", 16f, true))
        c.addView(tv(if (report.length > 1500) report.take(1500) + "…" else report,
            12f, false, ink, 8))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(Button(this).apply {
            text = "Copy"
            setOnClickListener {
                getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("Screen Brew diagnostics", report))
                Toast.makeText(this@MainActivity, "Copied", Toast.LENGTH_SHORT).show()
            }
        })
        row.addView(Button(this).apply {
            text = "Clear"
            setOnClickListener { DiagLog.clear(this@MainActivity); render() }
        })
        c.addView(row)
    }

    private fun renderMain() {

        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher_foreground)
            background = bg(brown, 18)
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
        })
        head.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
            addView(tv("Screen Brew", 26f, true))
            addView(tv("Keep your screen on, from Quick Settings", 14f, false, Color.GRAY))
        })
        content.addView(head)

        if (!notifGranted()) {
            val w = card().apply { background = bg(Color.parseColor("#FFE8B3"), 16) }
            w.addView(tv("Allow notifications so you can see the countdown and turn it off.", 15f))
            w.addView(Button(this).apply {
                text = "Allow notifications"
                setOnClickListener {
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                }
            })
        }

        val c1 = stepCard(1, "Add the tile")
        c1.addView(tv(
            "Screen Brew has no buttons inside the app. It lives in the Quick Settings " +
                "panel, the tiles you see when you swipe down.", top = 8))
        c1.addView(tileRow(
            tilePill("Wi-Fi", "On", false),
            tilePill("Screen Brew", "Off", false),
            tilePill("Bluetooth", "Off", false)))
        c1.addView(tv(
            "Swipe down twice from the top, tap the pencil (edit) icon, then drag " +
                "\"Screen Brew\" into your tiles.", 13f, false, Color.GRAY, 4))
        if (prefs.getBoolean("tile_added", false)) {
            c1.addView(tv("✓ Tile added. Swipe down from the top to find it.",
                15f, true, green, 8))
        } else {
            c1.addView(Button(this).apply {
                text = if (Build.VERSION.SDK_INT >= 33) "Add tile to Quick Settings"
                       else "I've added it"
                setOnClickListener {
                    if (Build.VERSION.SDK_INT >= 33) requestTile()
                    else {
                        prefs.edit().putBoolean("tile_added", true).apply()
                        render()
                    }
                }
            })
        }

        val c2 = stepCard(2, "Tap it to set the time")
        c2.addView(tv("Each tap picks the next duration:", top = 8))
        c2.addView(tileRow(
            tilePill("Wi-Fi", "On", false),
            tilePill("Screen Brew", "15 min", true),
            tilePill("Bluetooth", "Off", false)))
        c2.addView(tv(DurationPrefs.cycleText(this), 15f, true, brown, 4))
        c2.addView(tv("The tile counts down the time left. Tap once more after the last step to turn it off.",
            14f, false, Color.GRAY, 6))
        c2.addView(tv("Want different times? Long-press the tile, or:", 14f, false, Color.GRAY, 10))
        c2.addView(Button(this).apply {
            text = "Customize durations"
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        })

        val c3 = stepCard(3, "Watch the countdown")
        c3.addView(tv("While it's on, a notification shows the time left.", top = 8))
        c3.addView(notificationMock())
        c3.addView(tv(
            "Use \"Turn off\" in the notification to stop early. When the time runs out, " +
                "the notification disappears and your screen sleeps normally.",
            top = 8))

        content.addView(tv(
            "Tips: if your phone stops Screen Brew early, set the app's battery usage to " +
                "\"Unrestricted\" in Settings → Apps → Screen Brew. If the tile does nothing " +
                "while another app is open, allow \"Display pop-up windows while running in " +
                "the background\" (or \"Background pop-ups\") for Screen Brew in your phone's " +
                "app permissions.",
            13f, false, Color.GRAY, 16))
    }
}
