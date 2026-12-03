package com.example.llama

import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Minimal Bedrock legacy WebSocket bridge.
 * Binds only to loopback so it is reachable from Minecraft on this same device,
 * not from other devices on the network.
 */
class BedrockBridgeServer(
    private val onStatus: (String) -> Unit,
    private val onPlayerMessage: (String, String) -> Unit
) {
    companion object {
        const val PORT = 6464
        const val CONNECT_COMMAND = "/connect 127.0.0.1:6464"
        private const val WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
    }

    private val running = AtomicBoolean(false)
    @Volatile private var server: ServerSocket? = null
    @Volatile private var client: Socket? = null
    @Volatile private var clientOutput: OutputStream? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return
        thread(name = "Miku-Bedrock-Bridge", isDaemon = true) {
            try {
                val listener = ServerSocket()
                listener.reuseAddress = true
                listener.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT))
                server = listener
                onStatus("Мост запущен на 127.0.0.1:$PORT. Открой Minecraft и введи $CONNECT_COMMAND")
                while (running.get()) {
                    val socket = listener.accept()
                    client = socket
                    socket.tcpNoDelay = true
                    try {
                        handleClient(socket)
                    } catch (error: Exception) {
                        if (running.get()) onStatus("Ошибка WebSocket: ${error.message ?: "соединение прервано"}")
                    } finally {
                        try { socket.close() } catch (_: Exception) {}
                        if (client === socket) {
                            client = null
                            clientOutput = null
                        }
                    }
                }
            } catch (error: Exception) {
                if (running.get()) onStatus("Не удалось запустить мост: ${error.message ?: "ошибка"}")
            } finally {
                running.set(false)
                try { server?.close() } catch (_: Exception) {}
                server = null
            }
        }
    }

    fun stop() {
        running.set(false)
        try { client?.close() } catch (_: Exception) {}
        try { server?.close() } catch (_: Exception) {}
        client = null
        clientOutput = null
        server = null
        onStatus("Мост выключен")
    }

    fun isRunning(): Boolean = running.get()

    fun sendCommand(command: String): Boolean {
        val output = clientOutput ?: return false
        return try {
            val requestId = UUID.randomUUID().toString()
            val packet = JSONObject()
                .put("header", JSONObject()
                    .put("version", 1)
                    .put("requestId", requestId)
                    .put("messageType", "commandRequest")
                    .put("messagePurpose", "commandRequest"))
                .put("body", JSONObject()
                    .put("version", 1)
                    .put("commandLine", command)
                    .put("origin", JSONObject().put("type", "player")))
            writeText(output, packet.toString())
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun handleClient(socket: Socket) {
        val input = BufferedInputStream(socket.getInputStream())
        val output = socket.getOutputStream()
        val headers = readHttpHeaders(input)
        val key = headers.entries.firstOrNull { it.key.equals("sec-websocket-key", true) }?.value
            ?: error("Minecraft не прислал Sec-WebSocket-Key")
        val accept = java.util.Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1")
                .digest((key.trim() + WS_GUID).toByteArray(StandardCharsets.US_ASCII))
        )
        val response = "HTTP/1.1 101 Switching Protocols\r\n" +
            "Upgrade: websocket\r\nConnection: Upgrade\r\n" +
            "Sec-WebSocket-Accept: $accept\r\n\r\n"
        output.write(response.toByteArray(StandardCharsets.US_ASCII))
        output.flush()
        clientOutput = output
        onStatus("Minecraft подключился! Подписываюсь на сообщения чата…")

        subscribe(output, "PlayerMessage")
        onStatus("Связь с Minecraft установлена. Напиши сообщение в игровой чат для проверки.")

        while (running.get() && !socket.isClosed) {
            val frame = readFrame(input) ?: break
            when (frame.first) {
                0x8 -> break
                0x9 -> writeFrame(output, 0xA, frame.second)
                0x1 -> handleText(frame.second.toString(StandardCharsets.UTF_8))
                0x2 -> onStatus("Получен бинарный пакет от Minecraft (игнорирую)")
            }
        }
        onStatus("Minecraft отключился от моста")
    }

    private fun subscribe(output: OutputStream, eventName: String) {
        val packet = JSONObject()
            .put("header", JSONObject()
                .put("version", 1)
                .put("requestId", UUID.randomUUID().toString())
                .put("messageType", "commandRequest")
                .put("messagePurpose", "subscribe"))
            .put("body", JSONObject().put("eventName", eventName))
        writeText(output, packet.toString())
    }

    private fun handleText(text: String) {
        try {
            val root = JSONObject(text)
            val header = root.optJSONObject("header") ?: return
            if (header.optString("messagePurpose") != "event") return
            val body = root.optJSONObject("body") ?: return
            if (body.optString("eventName") != "PlayerMessage") return
            val data = body.optJSONObject("data") ?: body
            val sender = data.optString("sender", "Игрок")
            val message = data.optString("message", "").trim()
            if (message.isNotEmpty()) onPlayerMessage(sender, message)
        } catch (error: Exception) {
            onStatus("Не удалось разобрать событие Minecraft: ${error.message ?: "неизвестный формат"}")
        }
    }

    private fun readHttpHeaders(input: InputStream): Map<String, String> {
        val bytes = ByteArrayOutputStream()
        var matched = 0
        while (bytes.size() < 16384) {
            val value = input.read()
            if (value < 0) error("Minecraft закрыл соединение до WebSocket handshake")
            bytes.write(value)
            matched = when {
                matched == 0 && value == 13 -> 1
                matched == 1 && value == 10 -> 2
                matched == 2 && value == 13 -> 3
                matched == 3 && value == 10 -> 4
                value == 13 -> 1
                else -> 0
            }
            if (matched == 4) break
        }
        val lines = bytes.toString("US-ASCII").split("\r\n")
        return lines.drop(1).mapNotNull { line ->
            val separator = line.indexOf(':')
            if (separator <= 0) null else line.substring(0, separator).trim() to line.substring(separator + 1).trim()
        }.toMap()
    }

    private fun readFrame(input: InputStream): Pair<Int, ByteArray>? {
        val first = input.read()
        if (first < 0) return null
        val second = input.read()
        if (second < 0) return null
        val opcode = first and 0x0F
        val masked = (second and 0x80) != 0
        var length = (second and 0x7F).toLong()
        if (length == 126L) {
            val a = input.read(); val b = input.read()
            if (a < 0 || b < 0) return null
            length = ((a shl 8) or b).toLong()
        } else if (length == 127L) {
            length = 0
            repeat(8) {
                val next = input.read()
                if (next < 0) return null
                length = (length shl 8) or next.toLong()
            }
        }
        require(length <= 1024L * 1024L) { "WebSocket frame слишком большой" }
        val mask = if (masked) ByteArray(4).also { readFully(input, it) } else null
        val payload = ByteArray(length.toInt())
        readFully(input, payload)
        if (mask != null) for (index in payload.indices) {
            payload[index] = (payload[index].toInt() xor mask[index % 4].toInt()).toByte()
        }
        return opcode to payload
    }

    private fun readFully(input: InputStream, target: ByteArray) {
        var offset = 0
        while (offset < target.size) {
            val count = input.read(target, offset, target.size - offset)
            if (count < 0) error("Minecraft закрыл WebSocket")
            offset += count
        }
    }

    private fun writeText(output: OutputStream, text: String) {
        writeFrame(output, 0x1, text.toByteArray(StandardCharsets.UTF_8))
    }

    @Synchronized
    private fun writeFrame(output: OutputStream, opcode: Int, payload: ByteArray) {
        output.write(0x80 or opcode)
        when {
            payload.size < 126 -> output.write(payload.size)
            payload.size <= 65535 -> {
                output.write(126)
                output.write((payload.size ushr 8) and 0xFF)
                output.write(payload.size and 0xFF)
            }
            else -> {
                output.write(127)
                for (shift in 56 downTo 0 step 8) output.write((payload.size.toLong() ushr shift).toInt() and 0xFF)
            }
        }
        output.write(payload)
        output.flush()
    }
}
