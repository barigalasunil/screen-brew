package com.sunilbarigala.screenbrew

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

// Opens from the app ("Customize durations") and from a long-press on the tile.
class SettingsActivity : Activity() {

    private val brown = Color.parseColor("#6B4226")
    private val cream = Color.parseColor("#F6F1EA")
    private val ink = Color.parseColor("#2B2118")
    private val match = ViewGroup.LayoutParams.MATCH_PARENT
    private val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Screen Brew durations"
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.WHITE) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(32))
        }
        scroll.addView(content)
        setContentView(scroll)
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun bg(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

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

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun render() {
        content.removeAllViews()
        val list = DurationPrefs.minutes(this)

        content.addView(tv("Tile durations", 26f, true))
        content.addView(tv(
            "Each tap on the tile picks the next time in this list. " +
                "Up to ${DurationPrefs.MAX_COUNT} times, from 1 minute to 12 hours.",
            14f, false, Color.GRAY, 6))

        // preview of the tap order
        val preview = card()
        preview.addView(tv("Tap order", 13f, true, Color.GRAY))
        preview.addView(tv(DurationPrefs.cycleText(this) + " → Off", 16f, true, brown, 4))

        // current list
        val listCard = card()
        listCard.addView(tv("Your durations", 18f, true))
        list.forEach { m ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(6), 0, dp(6))
            }
            row.addView(tv(DurationPrefs.label(m), 17f).apply {
                layoutParams = LinearLayout.LayoutParams(0, wrap, 1f)
            })
            row.addView(tv("Remove", 15f, true, brown).apply {
                setPadding(dp(14), dp(10), dp(14), dp(10))
                setOnClickListener {
                    if (list.size <= 1) toast("Keep at least one duration")
                    else { DurationPrefs.save(this@SettingsActivity, list - m); render() }
                }
            })
            listCard.addView(row)
        }

        // add a duration
        val addCard = card()
        addCard.addView(tv("Add a duration", 18f, true))
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Minutes (1 to ${DurationPrefs.MAX_MINUTES})"
            setSingleLine()
            filters = arrayOf(InputFilter.LengthFilter(3))
        }
        addCard.addView(input)
        addCard.addView(Button(this).apply {
            text = "Add"
            setOnClickListener {
                val m = input.text.toString().trim().toIntOrNull()
                if (m == null) toast("Enter a number of minutes") else addMinutes(m)
            }
        })
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(10, 20, 45, 90, 120, 180).filter { it !in list }.forEach { p ->
            presets.addView(Button(this).apply {
                text = DurationPrefs.label(p)
                setOnClickListener { addMinutes(p) }
            })
        }
        if (presets.childCount > 0) {
            addCard.addView(tv("Quick add", 13f, true, Color.GRAY, 8))
            addCard.addView(HorizontalScrollView(this).apply { addView(presets) })
        }

        // until off toggle
        val offCard = card()
        offCard.addView(Switch(this).apply {
            text = "Include \"Until off\" as the last step"
            textSize = 16f
            isChecked = DurationPrefs.untilOff(this@SettingsActivity)
            setOnCheckedChangeListener { _, on ->
                DurationPrefs.setUntilOff(this@SettingsActivity, on)
                render()
            }
        })

        content.addView(Button(this).apply {
            text = "Reset to defaults"
            setOnClickListener { DurationPrefs.reset(this@SettingsActivity); render() }
        })
    }

    private fun addMinutes(m: Int) {
        val list = DurationPrefs.minutes(this)
        when {
            m !in 1..DurationPrefs.MAX_MINUTES ->
                toast("Enter 1 to ${DurationPrefs.MAX_MINUTES} minutes")
            m in list -> toast("${DurationPrefs.label(m)} is already in the list")
            list.size >= DurationPrefs.MAX_COUNT ->
                toast("Up to ${DurationPrefs.MAX_COUNT} durations. Remove one first.")
            else -> { DurationPrefs.save(this, list + m); render() }
        }
    }
}
