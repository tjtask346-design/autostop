package com.autostop.remote

import android.app.Application

class AutoStopApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
        CrashHandler.cleanupOldLogs(this)
    }
}
