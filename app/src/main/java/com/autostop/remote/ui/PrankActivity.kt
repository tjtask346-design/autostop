package com.autostop.remote.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private const val W = 1536f
private const val H = 691f

data class PrankDeviceInfo(
    val model: String = Build.MODEL ?: "Unknown",
    val androidInfo: String = "${Build.VERSION.RELEASE} // SDK_${Build.VERSION.SDK_INT}",
    val batteryPct: String = "67%",
    val networkName: String = "WiFi",
    val ipAddress: String = "0.0.0.0"
)

class PrankActivity : ComponentActivity() {

    private val closeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_CLOSE) finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableImmersive()

        ContextCompat.registerReceiver(
            this,
            closeReceiver,
            IntentFilter(ACTION_CLOSE),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val info = readDeviceInfo(this)
        setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF000C02)),
                contentAlignment = Alignment.Center
            ) {
                EncryptedSessionScreen(info = info)
            }
        }
    }

    override fun onDestroy() {
        try { unregisterReceiver(closeReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }

    private fun enableImmersive() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun readDeviceInfo(ctx: Context): PrankDeviceInfo {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val bat = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }?.let { "$it%" } ?: "67%"

        val ip = try {
            val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val raw = wm?.connectionInfo?.ipAddress ?: 0
            if (raw != 0) {
                "${raw and 0xff}.${raw shr 8 and 0xff}.${raw shr 16 and 0xff}.${raw shr 24 and 0xff}"
            } else "192.168.0.104"
        } catch (_: Exception) { "192.168.0.104" }

        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val netLabel = if (cm?.activeNetwork != null) "ActiveNet" else "Offline"

        return PrankDeviceInfo(batteryPct = bat, networkName = netLabel, ipAddress = ip)
    }

    companion object {
        const val ACTION_CLOSE = "com.autostop.remote.ACTION_CLOSE_PRANK"

        fun launch(ctx: Context) {
            val i = Intent(ctx, PrankActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            ctx.startActivity(i)
        }

        fun close(ctx: Context) {
            ctx.sendBroadcast(Intent(ACTION_CLOSE).setPackage(ctx.packageName))
        }
    }
}

@Composable
fun EncryptedSessionScreen(
    info: PrankDeviceInfo = PrankDeviceInfo(),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(W / H)) {
        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            val save = canvas.save()
            canvas.scale(size.width / W, size.height / H)

            val green = android.graphics.Color.rgb(48, 255, 45)
            val bright = android.graphics.Color.rgb(100, 255, 105)
            val pale = android.graphics.Color.rgb(160, 255, 170)
            val dark = android.graphics.Color.rgb(0, 12, 2)
            val grid = android.graphics.Color.rgb(10, 38, 17)

            fun paint(color: Int, stroke: Float = 0f, style: Paint.Style = Paint.Style.FILL, textSize: Float = 20f, bold: Boolean = false, glow: Float = 0f) =
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = color
                    strokeWidth = stroke
                    this.style = style
                    this.textSize = textSize
                    typeface = Typeface.create("monospace", if (bold) Typeface.BOLD else Typeface.NORMAL)
                    if (glow > 0f) setShadowLayer(glow, 0f, 0f, color)
                }

            fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int, width: Float = 1f, glow: Float = 0f) =
                canvas.drawLine(x1, y1, x2, y2, paint(color, width, glow = glow))

            fun text(value: String, x: Float, y: Float, color: Int = pale, size: Float = 23f, bold: Boolean = false, glow: Float = 0f) =
                canvas.drawText(value, x, y, paint(color, textSize = size, bold = bold, glow = glow))

            fun rect(left: Float, top: Float, right: Float, bottom: Float, color: Int, radius: Float = 0f, stroke: Float = 0f, glow: Float = 0f) =
                canvas.drawRoundRect(RectF(left, top, right, bottom), radius, radius, paint(color, stroke, if (stroke > 0f) Paint.Style.STROKE else Paint.Style.FILL, glow = glow))

            fun circle(x: Float, y: Float, radius: Float, color: Int, stroke: Float = 0f, glow: Float = 0f) =
                canvas.drawCircle(x, y, radius, paint(color, stroke, if (stroke > 0f) Paint.Style.STROKE else Paint.Style.FILL, glow = glow))

            canvas.drawColor(dark)
            for (x in 35..1535 step 38) line(x.toFloat(), 44f, x.toFloat(), 648f, grid, 0.7f)
            for (y in 46..648 step 38) line(0f, y.toFloat(), W, y.toFloat(), grid, 0.7f)

            circle(36f, 23f, 8f, green, glow = 12f)
            circle(36f, 23f, 3.5f, pale)
            text("ENCRYPTED SESSION", 60f, 31f, bright, 21f, true, 5f)
            text("AES-256 // TLS 1.3", 1284f, 31f, bright, 21f, true, 4f)
            line(0f, 44f, W, 44f, green, 1.2f, 4f)

            val cx = 330f; val cy = 345f; val rx = 215f; val ry = 211f
            circle(cx, cy, 211f, bright, 3f, 5f)
            for (factor in listOf(0.25f, 0.52f, 0.76f)) {
                val r = rx * factor
                canvas.drawOval(RectF(cx - r, cy - ry, cx + r, cy + ry), paint(green, 1.8f, Paint.Style.STROKE, glow = 3f))
            }
            for (factor in listOf(-0.75f, -0.48f, -0.22f, 0.22f, 0.48f, 0.75f)) {
                val y = cy + ry * factor
                val halfWidth = rx * kotlin.math.sqrt(1f - factor * factor)
                canvas.drawOval(RectF(cx - halfWidth, y - 13f, cx + halfWidth, y + 13f), paint(green, 1.7f, Paint.Style.STROKE, glow = 2f))
            }
            canvas.drawOval(RectF(cx - rx, cy - 35f, cx + rx, cy + 35f), paint(bright, 1.6f, Paint.Style.STROKE, glow = 3f))
            line(cx, cy - ry, cx, cy + ry, green, 1.7f, 3f)

            val d1 = Path().apply { moveTo(190f, 156f); cubicTo(275f, 100f, 385f, 100f, 476f, 160f) }
            val d2 = Path().apply { moveTo(130f, 448f); cubicTo(220f, 535f, 420f, 555f, 530f, 450f) }
            val orb = Path().apply { moveTo(55f, 320f); cubicTo(120f, 230f, 470f, 225f, 604f, 320f); cubicTo(625f, 340f, 570f, 352f, 550f, 355f) }
            canvas.drawPath(d1, paint(green, 2f, Paint.Style.STROKE, glow = 3f))
            canvas.drawPath(d2, paint(green, 2f, Paint.Style.STROKE, glow = 3f))
            canvas.drawPath(orb, paint(bright, 3f, Paint.Style.STROKE, glow = 5f))

            listOf(240f to 267f, 421f to 384f, 319f to 486f).forEach { (x, y) ->
                circle(x, y, 21f, green, 2.5f, 5f)
                circle(x, y, 12f, bright, glow = 5f)
                circle(x, y, 6f, pale)
            }
            text("NODE: BD-DHK-04", 238f, 615f, bright, 22f, true, 3f)
            line(625f, 68f, 625f, 623f, green, 3f, 5f)
            text("DEVICE IDENTIFIED", 665f, 101f, bright, 27f, true, 5f)
            line(952f, 103f, 1332f, 103f, green, 1.5f, 3f)

            listOf(
                "MODEL" to info.model,
                "ANDROID" to info.androidInfo,
                "BATTERY" to info.batteryPct,
                "NETWORK" to info.networkName,
                "IP" to info.ipAddress
            ).forEachIndexed { idx, (k, v) ->
                val y = 143f + idx * 34f
                text(k, 666f, y, pale, 21f, true)
                text(":", 878f, y, bright, 22f, true)
                text(v, 910f, y, pale, 22f, true)
            }

            rect(663f, 306f, 1507f, 523f, green, radius = 13f, stroke = 2.5f, glow = 5f)
            listOf(
                "> handshake ............ OK",
                "> session established .. OK",
                "> syncing device profile",
                "> waiting operation: input_"
            ).forEachIndexed { idx, lineTxt ->
                text(lineTxt, 689f, 354f + idx * 37f, pale, 23f, true, if (idx < 2) 2f else 0f)
            }

            text("TRANSFER", 666f, 570f, bright, 21f, true, 3f)
            rect(662f, 583f, 1412f, 611f, green, radius = 8f, stroke = 2.5f, glow = 5f)
            rect(667f, 588f, 1014f, 606f, bright, radius = 6f, glow = 7f)
            text("46%", 1457f, 606f, bright, 27f, true, 5f)
            canvas.restoreToCount(save)
        }
    }
}
