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

    fun announce(scope: CoroutineScope, ctx: Context, deviceName: String) {
        scope.launch(Dispatchers.IO) {
            val sock = DatagramSocket().apply { broadcast = true }
            val msg = "${Protocol.MAGIC}|${Protocol.TCP_PORT}|$deviceName".toByteArray()
            try {
                while (isActive) {
                    try {
                        sock.send(DatagramPacket(msg, msg.size,
                            (getSubnetBroadcastAddress(ctx) ?: InetAddress.getByName("255.255.255.255")), Protocol.UDP_PORT))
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

    private fun getSubnetBroadcastAddress(ctx: Context): InetAddress? {
        try {
            val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val ipInt = wm.connectionInfo.ipAddress
            if (ipInt == 0) return null
            val ipBytes = byteArrayOf(
                (ipInt and 0xff).toByte(),
                (ipInt shr 8 and 0xff).toByte(),
                (ipInt shr 16 and 0xff).toByte(),
                (ipInt shr 24 and 0xff).toByte()
            )
            val ip = InetAddress.getByAddress(ipBytes)
            val netmask = wm.connectionInfo.getNetworkMask()
            val maskBytes = byteArrayOf(
                (netmask and 0xff).toByte(),
                (netmask shr 8 and 0xff).toByte(),
                (netmask shr 16 and 0xff).toByte(),
                (netmask shr 24 and 0xff).toByte()
            )
            val broadcast = ByteArray(4) { i -> (ipBytes[i].toInt() or maskBytes[i].toInt().inv()).toByte() }
            return InetAddress.getByAddress(broadcast)
        } catch (_: Exception) { return null }
    }

}
