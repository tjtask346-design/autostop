package com.autostop.remote

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.autostop.remote.service.ClientService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = ctx.getSharedPreferences("autostop", Context.MODE_PRIVATE)

        // SameNet (local WiFi) client
        if (prefs.getBoolean("is_client", false)) {
            val pin = prefs.getString("pin", "") ?: ""
            if (pin.length == 4) {
                val i = Intent(ctx, ClientService::class.java)
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
            }
        }

        // DifNet (cloud) listener
        if (prefs.getBoolean("difnet_listener", false)) {
            val i = Intent(ctx, com.autostop.remote.service.FirebaseCommandListenerService::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        }
    }
}
