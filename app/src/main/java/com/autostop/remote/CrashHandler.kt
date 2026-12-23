package com.autostop.remote

import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

object CrashHandler {
    private const val TAG = "AutoStopCrash"

    fun install(context: Context) {
        val appCtx = context.applicationContext
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                Log.e(TAG, "Uncaught exception", throwable)
                try {
                    val dir = File(appCtx.getExternalFilesDir(null), "crash_logs")
                    dir.mkdirs()
                    File(dir, "crash_${System.currentTimeMillis()}.txt").writeText(sw.toString())
                } catch (_: Exception) {}
            } catch (_: Exception) {}
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    fun cleanupOldLogs(context: Context) {
        try {
            val dir = File(context.getExternalFilesDir(null), "crash_logs")
            if (!dir.exists()) return
            val maxAge = 7L * 24 * 60 * 60 * 1000
            val now = System.currentTimeMillis()
            dir.listFiles()?.forEach { f ->
                if (now - f.lastModified() > maxAge) f.delete()
            }
        } catch (_: Exception) {}
    }
}
