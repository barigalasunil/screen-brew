package com.sunilbarigala.screenbrew

import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Tiny on-device log so problems can be read without adb/logcat.
object DiagLog {
    private fun prefs(c: Context) =
        c.applicationContext.getSharedPreferences("diag", Context.MODE_PRIVATE)

    private fun now() = SimpleDateFormat("HH:mm:ss dd MMM", Locale.US).format(Date())

    fun note(c: Context, key: String, value: String = "") {
        try { prefs(c).edit().putString(key, "${now()} $value".trim()).apply() } catch (_: Throwable) {}
    }

    fun error(c: Context, where: String, t: Throwable) {
        Log.e("ScreenBrew", where, t)
        try {
            prefs(c).edit()
                .putString("error", "${now()} [$where]\n${Log.getStackTraceString(t)}")
                .commit()
        } catch (_: Throwable) {}
    }

    fun get(c: Context, key: String): String? = prefs(c).getString(key, null)

    fun clear(c: Context) { prefs(c).edit().clear().commit() }
}
