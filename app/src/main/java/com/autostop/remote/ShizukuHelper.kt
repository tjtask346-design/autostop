package com.autostop.remote

import android.app.Activity
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess

object ShizukuHelper {
    const val REQ_CODE = 1001

    fun isReady(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) { false }

    fun requestPermission(activity: Activity) {
        if (isReady()) return
        try { Shizuku.requestPermission(REQ_CODE) } catch (_: Exception) {}
    }

    fun runShell(cmd: String): String = try {
        val clazz = Class.forName("rikka.shizuku.Shizuku")
        val method = clazz.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        val proc = method.invoke(
            null, arrayOf("sh", "-c", cmd), null, null
        ) as ShizukuRemoteProcess

        val out = proc.inputStream.bufferedReader().use { it.readText() }
        val err = proc.errorStream.bufferedReader().use { it.readText() }
        proc.destroy()

        if (out.isBlank()) err else out
    } catch (e: Exception) {
        "Exception: ${e.message}"
    }
}
