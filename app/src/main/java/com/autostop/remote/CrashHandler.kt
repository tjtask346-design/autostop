package com.autostop.remote

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

object CrashHandler {

    fun install(context: Context) {
        val appCtx = context.applicationContext
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val stackTrace = sw.toString()

                // ফাইলে সেভ
                try {
                    val dir = File(appCtx.getExternalFilesDir(null), "crash_logs")
                    dir.mkdirs()
                    File(dir, "crash_${System.currentTimeMillis()}.txt").writeText(stackTrace)
                } catch (_: Exception) {}

                // UI থ্রেডে ডায়ালগ
                Handler(Looper.getMainLooper()).post {
                    try { showCrashDialog(appCtx, stackTrace) } catch (_: Exception) {}
                }
            } catch (_: Exception) {}

            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun showCrashDialog(context: Context, stackTrace: String) {
        val clip = context.getSystemService(ClipboardManager::class.java)
        AlertDialog.Builder(context)
            .setTitle("AutoStop Error")
            .setMessage(stackTrace.take(2000))
            .setPositiveButton("Copy") { _, _ ->
                clip?.setPrimaryClip(ClipData.newPlainText("AutoStop Crash", stackTrace))
            }
            .setNegativeButton("Close", null)
            .setCancelable(false)
            .show()
    }
}
