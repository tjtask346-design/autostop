package com.autostop.remote.operator

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import java.net.Inet4Address
import java.net.NetworkInterface

data class LocalDeviceProfile(
    val model: String,
    val androidRelease: String,
    val batteryPercent: Int,
    val wifiName: String,
    val localIp: String
)

object OperatorDeviceHelper {
    fun collectProfile(context: Context): LocalDeviceProfile {
        val model = Build.MODEL ?: "DEVICE"
        val release = Build.VERSION.RELEASE ?: ""
        val battery = readBatteryPercent(context)
        val ip = readLocalIpv4()
        val wifi = readWifiSsidIfPermitted(context)
        return LocalDeviceProfile(
            model = model,
            androidRelease = release,
            batteryPercent = battery,
            wifiName = wifi,
            localIp = ip
        )
    }

    private fun readBatteryPercent(context: Context): Int {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level < 0 || scale <= 0) return -1
        return ((level * 100f) / scale).toInt().coerceIn(0, 100)
    }

    private fun readLocalIpv4(): String = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return "0.0.0.0"
        for (intf in interfaces) {
            if (!intf.isUp || intf.isLoopback) continue
            for (addr in intf.inetAddresses) {
                if (!addr.isLoopbackAddress && addr is Inet4Address) {
                    return addr.hostAddress ?: "0.0.0.0"
                }
            }
        }
        "0.0.0.0"
    }.getOrDefault("0.0.0.0")

    private fun readWifiSsidIfPermitted(context: Context): String {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine) return "SSID_RESTRICTED"
        return runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val raw = wm?.connectionInfo?.ssid.orEmpty().removePrefix("\"").removeSuffix("\"")
            if (raw.isBlank() || raw == "<unknown ssid>") "CONNECTED" else raw
        }.getOrDefault("CONNECTED")
    }

    fun vibrate(context: Context, durationMs: Long) {
        if (durationMs <= 0L) return
        val hasVib = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.VIBRATE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasVib) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(durationMs)
                }
            }
        }
    }

    fun playShortBeep() {
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
            tg.release()
        }
    }
}
