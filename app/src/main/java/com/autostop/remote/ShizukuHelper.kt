package com.autostop.remote

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.util.concurrent.TimeUnit

object ShizukuHelper {
    const val REQ_CODE = 1001

    data class ShellResult(val ok: Boolean, val stdout: String, val stderr: String)

    fun isBinderAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Exception) { false }

    fun isPermissionGranted(): Boolean = try {
        isBinderAlive() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) { false }

    fun isReady(): Boolean = isBinderAlive() && isPermissionGranted()

    fun requestPermission() {
        if (isPermissionGranted()) return
        try {
            if (!isBinderAlive()) return
            Shizuku.requestPermission(REQ_CODE)
        } catch (_: Exception) {}
    }

    fun runShell(cmd: String, timeoutSec: Long = 15): ShellResult {
        if (!isBinderAlive()) return ShellResult(false, "", "Shizuku binder not available")
        if (!isPermissionGranted()) return ShellResult(false, "", "Shizuku permission not granted")
        return try {
            val clazz = Class.forName("rikka.shizuku.Shizuku")
            val method = clazz.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val proc = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as ShizukuRemoteProcess

            val outBuf = StringBuilder()
            val errBuf = StringBuilder()
            val outT = Thread {
                try { proc.inputStream.bufferedReader().use { outBuf.append(it.readText()) } } catch (_: Exception) {}
            }
            val errT = Thread {
                try { proc.errorStream.bufferedReader().use { errBuf.append(it.readText()) } } catch (_: Exception) {}
            }
            outT.start(); errT.start()

            val finished = proc.waitFor(timeoutSec, TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                outT.join(1000); errT.join(1000)
                return ShellResult(false, outBuf.toString(), "Timeout after ${timeoutSec}s")
            }
            outT.join(2000); errT.join(2000)
            val exit = try { proc.exitValue() } catch (_: Exception) { -1 }
            ShellResult(exit == 0, outBuf.toString(), errBuf.toString())
        } catch (e: Exception) {
            ShellResult(false, "", "Exception: ${e.message}")
        }
    }
}
