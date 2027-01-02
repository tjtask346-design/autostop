package com.autostop.remote.ui

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView

object PrankOverlayManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var wm: WindowManager? = null
    private var overlayView: View? = null
    private var messageView: TextView? = null

    fun isShowing(): Boolean = overlayView != null

    fun show(context: Context, message: String = "SYSTEM LOCKED // NEON OVERRIDE") {
        mainHandler.post {
            val appCtx = context.applicationContext
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(appCtx)) {
                return@post
            }

            val manager = wm ?: (appCtx.getSystemService(Context.WINDOW_SERVICE) as WindowManager).also { wm = it }

            if (overlayView != null) {
                messageView?.text = message
                return@post
            }

            val root = FrameLayout(appCtx).apply {
                setBackgroundColor(Color.parseColor("#04140B"))
                isClickable = true
                isFocusable = true
                isFocusableInTouchMode = true
                setOnTouchListener { _, event ->
                    if (event.action == MotionEvent.ACTION_DOWN) {
                        messageView?.alpha = 0.75f
                        postDelayed({ messageView?.alpha = 1f }, 120L)
                    }
                    true
                }
                setOnKeyListener { _, keyCode, event ->
                    keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_DOWN
                }
            }

            val card = TextView(appCtx).apply {
                text = message
                setTextColor(Color.parseColor("#32FF91"))
                textSize = 20f
                gravity = Gravity.CENTER
                setPadding(48, 36, 48, 36)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#092415"))
                    setStroke(4, Color.parseColor("#32FF91"))
                    cornerRadius = 24f
                }
            }
            messageView = card

            root.addView(
                card,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            )

            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            }

            val flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                flags,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }

            try {
                manager.addView(root, params)
                overlayView = root
            } catch (_: Exception) {
                overlayView = null
                messageView = null
            }
        }
    }

    fun hide() {
        mainHandler.post {
            val manager = wm ?: return@post
            val view = overlayView ?: return@post
            try {
                manager.removeViewImmediate(view)
            } catch (_: Exception) {
                try { manager.removeView(view) } catch (_: Exception) {}
            } finally {
                overlayView = null
                messageView = null
            }
        }
    }
}
