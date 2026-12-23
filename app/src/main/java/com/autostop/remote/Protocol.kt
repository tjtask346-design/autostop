package com.autostop.remote

object Protocol {
    const val UDP_PORT = 9999
    const val TCP_PORT = 9000
    const val MAGIC = "AUTOSTOP_V1"
    const val CMD_OFF = "OFF"
    const val CMD_OFF_RESULT = "OFF_RESULT"
    const val AUTH_OK = "OK"
    const val AUTH_FAIL = "FAIL"
    const val AUTH_BUSY = "BUSY"
    const val PING = "PING"
    const val PONG = "PONG"
}
