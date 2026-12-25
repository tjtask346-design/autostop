package com.autostop.remote

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

class ShowAppReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_SHOW_APP = "com.autostop.remote.SHOW_APP"
        const val HIDDEN_NOTIF_ID = 9001
        const val CHANNEL_ID = "autostop_hidden"
        const val PREFS = "autostop_hidden"
        const val KEY_HIDDEN = "is_hidden"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SHOW_APP) return
        try {
            val pm = context.packageManager
            val comp = ComponentName(context, MainActivity::class.java)
            pm.setComponentEnabledSetting(
                comp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_HIDDEN, false).apply()
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(HIDDEN_NOTIF_ID)
            val launch = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(launch)
        } catch (_: Exception) {}
    }
}
