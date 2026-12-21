package com.autostop.remote

import kotlinx.coroutines.*
import java.io.*
import java.net.*

class AuthorServer(
    private val scope: CoroutineScope,
    private val pin: String,
    private val onConnected: (String) -> Unit,
    private val onDisconnected: () -> Unit
) {
    private var server: ServerSocket? = null
    private var writer: BufferedWriter? = null
    private var socket: Socket? = null

    fun start() {
        scope.launch(Dispatchers.IO) {
            try {
                server = ServerSocket(Protocol.TCP_PORT)
                while (isActive) {
                    val s = try { server?.accept() } catch (_: Exception) { null } ?: continue
                    handle(s)
                }
            } catch (_: Exception) {}
        }
    }

    private fun handle(s: Socket) = scope.launch(Dispatchers.IO) {
        val r = s.getInputStream().bufferedReader()
        val w = s.getOutputStream().bufferedWriter()
        val line = r.readLine() ?: run { s.close(); return@launch }
        val parts = line.split("|")
        if (parts.size < 2 || parts[1] != pin) {
            try { w.write("${Protocol.AUTH_FAIL}\n"); w.flush() } catch (_: Exception) {}
            s.close(); return@launch
        }
        try { w.write("${Protocol.AUTH_OK}\n"); w.flush() } catch (_: Exception) {}
        writer = w; socket = s
        withContext(Dispatchers.Main) { onConnected(s.inetAddress.hostAddress ?: "") }
        try {
            while (isActive) { if (r.readLine() == null) break }
        } catch (_: Exception) {}
        writer = null; socket = null
        withContext(Dispatchers.Main) { onDisconnected() }
        try { s.close() } catch (_: Exception) {}
    }

    fun sendOff(): Boolean {
        val w = writer ?: return false
        return try {
            w.write("${Protocol.CMD_OFF}\n"); w.flush(); true
        } catch (_: Exception) { false }
    }

    fun stop() {
        try { socket?.close() } catch (_: Exception) {}
        try { server?.close() } catch (_: Exception) {}
    }
}
