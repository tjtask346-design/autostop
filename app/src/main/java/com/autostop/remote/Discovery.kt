package com.autostop.remote

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.*
import java.net.*

object Discovery {
    private var multicastLock: WifiManager.MulticastLock? = null

    fun acquireLock(ctx: Context) {
        if (multicastLock?.isHeld == true) return
        val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        multicastLock = wm.createMulticastLock("autostop").apply {
            setReferenceCounted(false)
            acquire()
        }
    }

    fun releaseLock() {
        try { multicastLock?.release() } catch (_: Exception) {}
        multicastLock = null
    }

    // স্ট্যান্ডার্ড API দিয়ে সাবনেট ব্রডকাস্ট ঠিকানা বের করা
    private fun getBroadcastAddress(): InetAddress? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                for (addr in iface.interfaceAddresses) {
                    // IPv4 ব্রডকাস্ট ঠিকানা থাকলে সেটাই ব্যবহার করব
                    val broadcast = addr.broadcast
                    if (broadcast != null && broadcast.address.size == 4) {
                        return broadcast
                    }
                }
            }
        } catch (_: Exception) {}
        return null
    }

    fun announce(scope: CoroutineScope, ctx: Context, deviceName: String) {
        scope.launch(Dispatchers.IO) {
            val sock = DatagramSocket().apply { broadcast = true }
            val msg = "${Protocol.MAGIC}|${Protocol.TCP_PORT}|$deviceName".toByteArray()
            val broadcastAddr = getBroadcastAddress() ?: InetAddress.getByName("255.255.255.255")
            try {
                while (isActive) {
                    try {
                        sock.send(DatagramPacket(msg, msg.size, broadcastAddr, Protocol.UDP_PORT))
                    } catch (_: Exception) {}
                    delay(1500)
                }
            } finally { sock.close() }
        }
    }

    fun discover(
        scope: CoroutineScope,
        ctx: Context,
        onFound: (ip: String) -> Unit
    ): Job = scope.launch(Dispatchers.IO) {
        acquireLock(ctx)
        val sock = DatagramSocket(null).apply {
            reuseAddress = true
            bind(InetSocketAddress(Protocol.UDP_PORT))
            soTimeout = 1500
        }
        val buf = ByteArray(1024)
        try {
            while (isActive) {
                try {
                    val p = DatagramPacket(buf, buf.size)
                    sock.receive(p)
                    val text = String(p.data, 0, p.length)
                    if (text.startsWith(Protocol.MAGIC)) {
                        withContext(Dispatchers.Main) {
                            onFound(p.address.hostAddress ?: return@withContext)
                        }
                        return@launch
                    }
                } catch (_: SocketTimeoutException) {}
            }
        } finally {
            try { sock.close() } catch (_: Exception) {}
            releaseLock()
        }
    }
}
