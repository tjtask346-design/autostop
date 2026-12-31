package com.autostop.remote

import kotlinx.coroutines.*
import java.io.*
import java.net.*
import java.util.concurrent.ConcurrentHashMap

class AuthorServer(
    private val scope: CoroutineScope,
    private val pin: String,
    private val onConnected: (String) -> Unit,
    private val onDisconnected: () -> Unit,
    private val onOffResult: (String) -> Unit = {}
) {
    private var server: ServerSocket? = null
    private var writer: BufferedWriter? = null
    private var socket: Socket? = null
    private val lock = Any()
    private val failedAttempts = ConcurrentHashMap<String, MutableList<Long>>()
    private var offResultDeferred: CompletableDeferred<String>? = null
    private var acceptJob: Job? = null

    fun start() {
        acceptJob = scope.launch(Dispatchers.IO) {
            try {
                server = ServerSocket(Protocol.TCP_PORT)
                while (isActive) {
                    val s = try { server?.accept() } catch (_: Exception) { null } ?: continue
                    handle(s)
                }
            } catch (_: Exception) {}
        }
    }

    private fun isRateLimited(ip: String): Boolean = synchronized(lock) {
        val attempts = failedAttempts.getOrPut(ip) { mutableListOf() }
        val now = System.currentTimeMillis()
        attempts.removeAll { now - it > 60_000 }
        attempts.size >= 5
    }

    private fun recordFailure(ip: String) = synchronized(lock) {
        failedAttempts.getOrPut(ip) { mutableListOf() }.add(System.currentTimeMillis())
        if (failedAttempts.size > 100) {
            val cutoff = System.currentTimeMillis() - 60_000
            val stale = failedAttempts.entries.filter { e ->
                e.value.removeAll { it < cutoff }
                e.value.isEmpty()
            }.map { it.key }
            stale.forEach { failedAttempts.remove(it) }
        }
    }

    private fun handle(s: Socket) = scope.launch(Dispatchers.IO) {
        val ip = s.inetAddress?.hostAddress ?: "unknown"
        try { s.soTimeout = 15000 } catch (_: Exception) {}

        val busy = synchronized(lock) {
            val active = socket
            if (active != null && !active.isClosed) true else false
        }
        if (busy) {
            try { s.getOutputStream().bufferedWriter().use { it.write("${Protocol.AUTH_BUSY}\n"); it.flush() } } catch (_: Exception) {}
            try { s.close() } catch (_: Exception) {}
            return@launch
        }

        if (isRateLimited(ip)) {
            try { s.getOutputStream().bufferedWriter().use { it.write("${Protocol.AUTH_FAIL}\n"); it.flush() } } catch (_: Exception) {}
            try { s.close() } catch (_: Exception) {}
            return@launch
        }

        val r: BufferedReader
        val w: BufferedWriter
        try {
            r = s.getInputStream().bufferedReader()
            w = s.getOutputStream().bufferedWriter()
        } catch (_: Exception) { try { s.close() } catch (_: Exception) {}; return@launch }

        val line = try { r.readLine() } catch (_: Exception) { null }
        if (line == null) { try { s.close() } catch (_: Exception) {}; return@launch }

        val parts = line.split("|")
        if (parts.size < 2 || parts[1] != pin) {
            recordFailure(ip)
            try { w.write("${Protocol.AUTH_FAIL}\n"); w.flush() } catch (_: Exception) {}
            try { s.close() } catch (_: Exception) {}
            return@launch
        }

        synchronized(lock) { writer = w; socket = s }
        try { w.write("${Protocol.AUTH_OK}\n"); w.flush() } catch (_: Exception) {}
        try { s.soTimeout = 90000 } catch (_: Exception) {}
        withContext(Dispatchers.Main) { onConnected(ip) }

        try {
            while (isActive) {
                val l = try {
                    r.readLine()
                } catch (_: SocketTimeoutException) {
                    try { w.write("${Protocol.PING}\n"); w.flush() } catch (_: Exception) { break }
                    continue
                } catch (_: Exception) { null } ?: break
                when {
                    l.startsWith("${Protocol.CMD_OFF_RESULT}|") -> {
                        val p = l.split("|", limit = 3)
                        val details = p.getOrNull(2) ?: p.getOrNull(1) ?: ""
                        val d = synchronized(lock) { offResultDeferred }
                        d?.complete(details)
                        withContext(Dispatchers.Main) { onOffResult(details) }
                    }
                    l == Protocol.PING -> {
                        try { w.write("${Protocol.PONG}\n"); w.flush() } catch (_: Exception) {}
                    }
                    l == Protocol.PONG -> { /* keepalive */ }
                }
            }
        } catch (_: Exception) {}

        synchronized(lock) {
            if (socket === s) { writer = null; socket = null }
        }
        withContext(Dispatchers.Main) { onDisconnected() }
        try { s.close() } catch (_: Exception) {}
    }

    fun isClientConnected(): Boolean = synchronized(lock) {
        val s = socket
        writer != null && s != null && !s.isClosed
    }

    suspend fun sendCommand(cmd: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val normalized = cmd.trim()
        if (normalized.isEmpty()) return@withContext Pair(false, "Empty command")
        if (normalized == Protocol.CMD_OFF) return@withContext sendOff()
        synchronized(lock) {
            val w = writer ?: return@withContext Pair(false, "Client not connected")
            try {
                w.write("$normalized\n")
                w.flush()
                Pair(true, "$normalized sent")
            } catch (e: Exception) {
                Pair(false, "Send failed: ${e.message}")
            }
        }
    }

    suspend fun sendOff(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val w = writer ?: return@withContext Pair(false, "Client not connected")
            offResultDeferred = CompletableDeferred()
            try {
                w.write("${Protocol.CMD_OFF}\n"); w.flush()
                Pair(true, "OFF sent")
            } catch (e: Exception) {
                offResultDeferred = null
                Pair(false, "Send failed: ${e.message}")
            }
        }
    }

    suspend fun awaitOffResult(timeoutMs: Long = 30000): String? {
        val d = synchronized(lock) { offResultDeferred } ?: return null
        val result = withTimeoutOrNull(timeoutMs) { d.await() }
        synchronized(lock) { if (offResultDeferred === d) offResultDeferred = null }
        return result
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        synchronized(lock) {
            try { socket?.close() } catch (_: Exception) {}
            try { server?.close() } catch (_: Exception) {}
            socket = null; writer = null; server = null
        }
        offResultDeferred?.cancel()
        offResultDeferred = null
    }
}
