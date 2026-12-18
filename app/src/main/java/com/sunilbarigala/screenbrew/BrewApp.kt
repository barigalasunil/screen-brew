package com.sunilbarigala.screenbrew

import android.app.Application

class BrewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try { DiagLog.error(this, "crash in ${thread.name}", throwable) } catch (_: Throwable) {}
            previous?.uncaughtException(thread, throwable)
        }
    }
}
