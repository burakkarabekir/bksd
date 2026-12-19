package com.bksd.realtime

import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

private const val HANDSHAKE_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
private const val OPCODE_TEXT = 1
private const val OPCODE_BINARY = 2
private const val OPCODE_CLOSE = 8
private const val FINAL_FRAME = 0x80
private const val LENGTH_MASK = 0x7F
private const val OPCODE_MASK = 0x0F
private const val EXTENDED_LENGTH = 126
private const val BYTE_MASK = 0xFF
private const val BITS_PER_BYTE = 8
private const val MASK_SIZE = 4
private const val CLOSE_CODE_SIZE = 2

internal class LocalServer : Closeable {
    class Request(
        val path: String,
        val headers: Map<String, String>,
    )

    private class Frame(
        val opcode: Int,
        val payload: ByteArray,
    )

    private val listener = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
    private val seen = CopyOnWriteArrayList<Request>()
    private val closeCodes = LinkedBlockingQueue<Int>()

    val port: Int get() = listener.localPort
    val requests: List<Request> get() = seen

    init {
        thread(isDaemon = true) { acceptConnections() }
    }

    fun awaitClientCloseCode(): Int? = closeCodes.poll(10, TimeUnit.SECONDS)

    override fun close() {
        listener.close()
    }

    private fun acceptConnections() {
        while (!listener.isClosed) {
            val client =
                try {
                    listener.accept()
                } catch (closed: IOException) {
                    return
                }
            thread(isDaemon = true) { client.use(::serveQuietly) }
        }
    }

    private fun serveQuietly(client: Socket) {
        try {
            serve(client.getInputStream(), client.getOutputStream())
        } catch (dropped: IOException) {
            return
        }
    }

    private fun serve(
        input: InputStream,
        output: OutputStream,
    ) {
        val request = readRequest(input) ?: return
        seen += request
        val segments = request.path.trim('/').split('/')
        when (segments.first()) {
            "status" -> {
                writeStatus(output, segments[1])
            }

            "echo" -> {
                upgrade(request, output)
                echo(input, output)
            }

            "close" -> {
                upgrade(request, output)
                writeClose(output, segments[1].toInt(), "bye")
                awaitClose(input)
            }

            "drop" -> {
                upgrade(request, output)
            }
        }
    }

    private fun readRequest(input: InputStream): Request? {
        val requestLine = readLine(input) ?: return null
        val headers =
            generateSequence { readLine(input)?.takeIf(String::isNotEmpty) }
                .associate { it.substringBefore(':').trim().lowercase() to it.substringAfter(':').trim() }
        return Request(requestLine.split(' ')[1], headers)
    }

    private fun readLine(input: InputStream): String? {
        val line = StringBuilder()
        while (true) {
            val next = input.read()
            if (next < 0) return null
            if (next == '\n'.code) return line.toString().trimEnd('\r')
            line.append(next.toChar())
        }
    }

    private fun writeStatus(
        output: OutputStream,
        status: String,
    ) {
        output.write("HTTP/1.1 $status Status\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
        output.flush()
    }

    private fun upgrade(
        request: Request,
        output: OutputStream,
    ) {
        val key = request.headers.getValue("sec-websocket-key")
        val digest = MessageDigest.getInstance("SHA-1").digest((key + HANDSHAKE_GUID).toByteArray())
        val accept = Base64.getEncoder().encodeToString(digest)
        output.write(
            (
                "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
                    "Sec-WebSocket-Accept: $accept\r\n\r\n"
            ).toByteArray(),
        )
        output.flush()
    }

    private fun echo(
        input: InputStream,
        output: OutputStream,
    ) {
        while (true) {
            val frame = readFrame(input) ?: return
            when (frame.opcode) {
                OPCODE_TEXT, OPCODE_BINARY -> {
                    writeFrame(output, frame.opcode, frame.payload)
                }

                OPCODE_CLOSE -> {
                    closeCodes += closeCode(frame)
                    writeFrame(output, OPCODE_CLOSE, frame.payload)
                    return
                }
            }
        }
    }

    private fun awaitClose(input: InputStream) {
        while (true) {
            val frame = readFrame(input) ?: return
            if (frame.opcode == OPCODE_CLOSE) {
                closeCodes += closeCode(frame)
                return
            }
        }
    }

    private fun closeCode(frame: Frame): Int =
        ((frame.payload[0].toInt() and BYTE_MASK) shl BITS_PER_BYTE) or (frame.payload[1].toInt() and BYTE_MASK)

    private fun writeClose(
        output: OutputStream,
        code: Int,
        reason: String,
    ) {
        val payload = ByteArray(CLOSE_CODE_SIZE) + reason.toByteArray()
        payload[0] = (code shr BITS_PER_BYTE).toByte()
        payload[1] = code.toByte()
        writeFrame(output, OPCODE_CLOSE, payload)
    }

    private fun readFrame(input: InputStream): Frame? {
        val first = input.read()
        val second = input.read()
        if (first < 0 || second < 0) return null
        val shortLength = second and LENGTH_MASK
        val length =
            if (shortLength == EXTENDED_LENGTH) (input.read() shl BITS_PER_BYTE) or input.read() else shortLength
        val mask = input.readNBytes(MASK_SIZE)
        val payload = input.readNBytes(length)
        payload.indices.forEach { payload[it] = (payload[it].toInt() xor mask[it % MASK_SIZE].toInt()).toByte() }
        return Frame(first and OPCODE_MASK, payload)
    }

    private fun writeFrame(
        output: OutputStream,
        opcode: Int,
        payload: ByteArray,
    ) {
        output.write(FINAL_FRAME or opcode)
        if (payload.size < EXTENDED_LENGTH) {
            output.write(payload.size)
        } else {
            output.write(EXTENDED_LENGTH)
            output.write(payload.size shr BITS_PER_BYTE)
            output.write(payload.size and BYTE_MASK)
        }
        output.write(payload)
        output.flush()
    }
}
