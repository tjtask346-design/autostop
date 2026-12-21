package com.autostop.remote

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

object CrashHandler {

    fun install(context: Context) {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val stackTrace = sw.toString()

                // ফাইলে সেভ
                val dir = File(context.getExternalFilesDir(null), "crash_logs")
                dir.mkdirs()
                val file = File(dir, "crash_${System.currentTimeMillis()}.txt")
                file.writeText(stackTrace)

                // UI থ্রেডে ডায়ালগ দেখানো
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    try {
                        showCrashDialog(context, stackTrace)
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}

            // সিস্টেমের ডিফল্ট হ্যান্ডলারকেও জানানো
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun showCrashDialog(context: Context, stackTrace: String) {
        val clip = ClipboardManager::class.java
            .getSystemService(context, ClipboardManager::class.java)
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
