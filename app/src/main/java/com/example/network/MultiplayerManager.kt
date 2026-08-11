package com.example.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.model.HeroColor
import com.example.model.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import org.json.JSONObject

data class LocalRoomInfo(
    val hostIp: String,
    val roomName: String,
    val currentPlayers: Int,
    val maxPlayers: Int,
    val pvpEnabled: Boolean,
    val levelNumber: Int
)

class MultiplayerManager {

    private val netScope = CoroutineScope(Dispatchers.IO)

    var isHost: Boolean = false
    var isConnected: Boolean = false
    var hostRoomInfo: LocalRoomInfo? = null

    private var serverSocket: ServerSocket? = null
    private var udpSocket: DatagramSocket? = null
    private var clientSocket: Socket? = null

    private var broadcastJob: Job? = null
    private var listenJob: Job? = null

    val remotePlayers = mutableMapOf<String, PlayerState>()
    val discoveredRooms = mutableListOf<LocalRoomInfo>()

    // Start hosting local room
    fun startHost(
        roomName: String,
        maxPlayers: Int,
        pvpEnabled: Boolean,
        levelNumber: Int,
        myPlayer: PlayerState
    ) {
        isHost = true
        isConnected = true
        hostRoomInfo = LocalRoomInfo("127.0.0.1", roomName, 1, maxPlayers, pvpEnabled, levelNumber)

        // UDP Broadcast server info
        broadcastJob = netScope.launch {
            try {
                val udp = DatagramSocket()
                udp.broadcast = true
                val port = 8889
                while (isActive) {
                    val msg = "JUMP_HERO_HOST|${myPlayer.id}|$roomName|1|$maxPlayers|${if (pvpEnabled) 1 else 0}|$levelNumber"
                    val bytes = msg.toByteArray()
                    val packet = DatagramPacket(bytes, bytes.size, InetAddress.getByName("255.255.255.255"), port)
                    udp.send(packet)
                    delay(1500)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // TCP Socket Server for incoming joiners
        netScope.launch {
            try {
                serverSocket = ServerSocket(8888)
                while (isActive) {
                    val socket = serverSocket?.accept() ?: break
                    handleClientConnection(socket, pvpEnabled)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun handleClientConnection(socket: Socket, pvpEnabled: Boolean) {
        netScope.launch {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                val writer = PrintWriter(socket.getOutputStream(), true)

                while (isActive && !socket.isClosed) {
                    val line = reader.readLine() ?: break
                    parseAndProcessPacket(line, writer)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Search for nearby host rooms
    fun startSearchingHosts(onRoomsFound: (List<LocalRoomInfo>) -> Unit) {
        discoveredRooms.clear()
        listenJob = netScope.launch {
            try {
                val udp = DatagramSocket(8889)
                udp.soTimeout = 2000
                val buffer = ByteArray(1024)

                while (isActive) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        udp.receive(packet)
                        val msg = String(packet.data, 0, packet.length)
                        if (msg.startsWith("JUMP_HERO_HOST")) {
                            val parts = msg.split("|")
                            if (parts.size >= 7) {
                                val room = LocalRoomInfo(
                                    hostIp = packet.address.hostAddress ?: "",
                                    roomName = parts[2],
                                    currentPlayers = parts[3].toIntOrNull() ?: 1,
                                    maxPlayers = parts[4].toIntOrNull() ?: 4,
                                    pvpEnabled = parts[5] == "1",
                                    levelNumber = parts[6].toIntOrNull() ?: 1
                                )
                                if (discoveredRooms.none { it.hostIp == room.hostIp }) {
                                    discoveredRooms.add(room)
                                    withContext(Dispatchers.Main) {
                                        onRoomsFound(discoveredRooms.toList())
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // socket timeout, loop
                    }
                }
                udp.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Join room
    fun joinRoom(hostIp: String, myPlayer: PlayerState, onConnected: (Boolean) -> Unit) {
        netScope.launch {
            try {
                val socket = Socket(hostIp, 8888)
                clientSocket = socket
                isHost = false
                isConnected = true

                val writer = PrintWriter(socket.getOutputStream(), true)
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))

                // Send my player info packet
                sendPlayerUpdate(myPlayer, writer)

                withContext(Dispatchers.Main) {
                    onConnected(true)
                }

                while (isActive && !socket.isClosed) {
                    val line = reader.readLine() ?: break
                    parseAndProcessPacket(line, null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    onConnected(false)
                }
            }
        }
    }

    fun broadcastPlayerState(myPlayer: PlayerState) {
        if (!isConnected) return
        netScope.launch {
            try {
                clientSocket?.let { socket ->
                    val writer = PrintWriter(socket.getOutputStream(), true)
                    sendPlayerUpdate(myPlayer, writer)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun sendPlayerUpdate(player: PlayerState, writer: PrintWriter) {
        val json = JSONObject().apply {
            put("id", player.id)
            put("name", player.nickname)
            put("x", player.x)
            put("y", player.y)
            put("vx", player.vx)
            put("vy", player.vy)
            put("facingRight", player.isFacingRight)
            put("attacking", player.isAttacking)
            put("dead", player.isDead)
            put("color", player.color.name)

            // Encode custom head bitmap to Base64 thumbnail if available
            player.customHeadBitmap?.let { bmp ->
                val baos = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.PNG, 80, baos)
                val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                put("headB64", b64)
            }
        }
        writer.println(json.toString())
    }

    private fun parseAndProcessPacket(jsonStr: String, replyWriter: PrintWriter?) {
        try {
            val json = JSONObject(jsonStr)
            val id = json.optString("id") ?: return
            val name = json.optString("name", "Player")
            val x = json.optDouble("x", 0.0).toFloat()
            val y = json.optDouble("y", 0.0).toFloat()
            val vx = json.optDouble("vx", 0.0).toFloat()
            val vy = json.optDouble("vy", 0.0).toFloat()
            val facingRight = json.optBoolean("facingRight", true)
            val attacking = json.optBoolean("attacking", false)
            val dead = json.optBoolean("dead", false)
            val colorName = json.optString("color", HeroColor.RED.name)
            val headB64 = json.optString("headB64", null)

            val headBmp = headB64?.let {
                try {
                    val bytes = Base64.decode(it, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (e: Exception) {
                    null
                }
            }

            val pState = remotePlayers.getOrPut(id) {
                PlayerState(id = id, nickname = name)
            }
            pState.x = x
            pState.y = y
            pState.vx = vx
            pState.vy = vy
            pState.isFacingRight = facingRight
            pState.isAttacking = attacking
            pState.isDead = dead
            pState.color = HeroColor.fromName(colorName)
            if (headBmp != null) {
                pState.customHeadBitmap = headBmp
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        broadcastJob?.cancel()
        listenJob?.cancel()
        try {
            serverSocket?.close()
            udpSocket?.close()
            clientSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isConnected = false
        isHost = false
    }
}
