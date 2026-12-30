package com.autostop.remote.operator

import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

sealed interface OperatorMessage {
    data object Start : OperatorMessage
    data class Msg(val text: String) : OperatorMessage
    data class Typing(val on: Boolean) : OperatorMessage
    data object Glitch : OperatorMessage
    data class Blackout(val on: Boolean) : OperatorMessage
    data object Reveal : OperatorMessage
    data object Stop : OperatorMessage
    data class Status(
        val model: String,
        val battery: Int,
        val android: String,
        val wifi: String = "WIFI",
        val ip: String = "0.0.0.0"
    ) : OperatorMessage
}

object OperatorCodec {
    fun encode(msg: OperatorMessage): String = when (msg) {
        OperatorMessage.Start -> """{"type":"start"}"""
        is OperatorMessage.Msg -> JSONObject().apply {
            put("type", "msg")
            put("text", msg.text)
        }.toString()
        is OperatorMessage.Typing -> JSONObject().apply {
            put("type", "typing")
            put("on", msg.on)
        }.toString()
        OperatorMessage.Glitch -> """{"type":"glitch"}"""
        is OperatorMessage.Blackout -> JSONObject().apply {
            put("type", "blackout")
            put("on", msg.on)
        }.toString()
        OperatorMessage.Reveal -> """{"type":"reveal"}"""
        OperatorMessage.Stop -> """{"type":"stop"}"""
        is OperatorMessage.Status -> JSONObject().apply {
            put("type", "status")
            put("model", msg.model)
            put("battery", msg.battery)
            put("android", msg.android)
            put("wifi", msg.wifi)
            put("ip", msg.ip)
        }.toString()
    }

    fun decode(line: String): OperatorMessage? {
        val trimmed = line.trim()
        if (!trimmed.startsWith("{")) return null
        return runCatching {
            val obj = JSONObject(trimmed)
            when (obj.optString("type")) {
                "start" -> OperatorMessage.Start
                "msg" -> OperatorMessage.Msg(obj.optString("text", ""))
                "typing" -> OperatorMessage.Typing(obj.optBoolean("on", false))
                "glitch" -> OperatorMessage.Glitch
                "blackout" -> OperatorMessage.Blackout(obj.optBoolean("on", false))
                "reveal" -> OperatorMessage.Reveal
                "stop" -> OperatorMessage.Stop
                "status" -> OperatorMessage.Status(
                    model = obj.optString("model", "UNKNOWN"),
                    battery = obj.optInt("battery", -1),
                    android = obj.optString("android", ""),
                    wifi = obj.optString("wifi", "WIFI"),
                    ip = obj.optString("ip", "0.0.0.0")
                )
                else -> null
            }
        }.getOrNull()
    }
}

/**
 * Hooks into AutoStop's existing SameNet socket transport without adding new networking code.
 * Wire your existing SameNet send lambda to `sender` and call `dispatchIncomingLine(line)` on socket read.
 */
object OperatorBridge {
    @Volatile
    var sender: ((String) -> Unit)? = null

    private val listeners = CopyOnWriteArrayList<(OperatorMessage) -> Unit>()

    fun addListener(listener: (OperatorMessage) -> Unit) {
        listeners.addIfAbsent(listener)
    }

    fun removeListener(listener: (OperatorMessage) -> Unit) {
        listeners.remove(listener)
    }

    fun send(message: OperatorMessage): Boolean {
        val fn = sender ?: return false
        val line = OperatorCodec.encode(message).replace("\n", " ")
        fn(line)
        return true
    }

    fun dispatchIncomingLine(line: String) {
        val parsed = OperatorCodec.decode(line) ?: return
        listeners.forEach { it(parsed) }
    }
}
