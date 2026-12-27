package com.example.engine

import com.example.model.ControlLayoutMode
import com.example.model.VrControllerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class UdpInputBridge {
    @Volatile
    private var socket: DatagramSocket? = null

    @Volatile
    var packetsSent: Long = 0L
        private set

    @Volatile
    var lastError: String? = null
        private set

    suspend fun sendState(
        host: String,
        port: Int,
        mode: ControlLayoutMode,
        state: VrControllerState,
        packageName: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (host.isBlank() || port !in 1..65535) {
            lastError = "Endereço IP ou porta inválidos."
            return@withContext false
        }
        runCatching {
            val activeSocket = socket ?: DatagramSocket().also { socket = it }
            val json = JSONObject().apply {
                put("protocol", "flatvr-openxr-v1")
                put("pkg", packageName)
                put("mode", mode.storageKey)
                put("ts", System.currentTimeMillis())
                put("left", JSONObject().apply {
                    put("stickX", state.leftStickX)
                    put("stickY", state.leftStickY)
                    put("posX", state.leftHandPos.x)
                    put("posY", state.leftHandPos.y)
                    put("posZ", state.leftHandPos.z)
                    put("trigger", state.leftTrigger)
                    put("grip", state.leftGrip)
                    put("x", state.btnX)
                    put("y", state.btnY)
                    put("click", state.btnL3)
                    put("menu", state.btnMenu)
                })
                put("right", JSONObject().apply {
                    put("stickX", state.rightStickX)
                    put("stickY", state.rightStickY)
                    put("posX", state.rightHandPos.x)
                    put("posY", state.rightHandPos.y)
                    put("posZ", state.rightHandPos.z)
                    put("trigger", state.rightTrigger)
                    put("grip", state.rightGrip)
                    put("a", state.btnA)
                    put("b", state.btnB)
                    put("click", state.btnR3)
                    put("system", state.btnSystem)
                })
                put("head", JSONObject().apply {
                    put("posX", state.playerPos.x)
                    put("posY", state.playerPos.y)
                    put("posZ", state.playerPos.z)
                    put("yaw", state.headYawDeg)
                    put("pitch", state.headPitchDeg)
                    put("roll", state.headRollDeg)
                })
            }
            val bytes = json.toString().toByteArray(Charsets.UTF_8)
            val address = InetAddress.getByName(host.trim())
            val packet = DatagramPacket(bytes, bytes.size, address, port)
            activeSocket.send(packet)
            packetsSent++
            lastError = null
            true
        }.getOrElse { err ->
            lastError = err.message ?: "Falha no envio UDP"
            false
        }
    }

    fun close() {
        runCatching { socket?.close() }
        socket = null
    }
}
