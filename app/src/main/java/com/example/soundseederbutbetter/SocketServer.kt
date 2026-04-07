package com.example.soundseederbutbetter

import android.util.Log
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer

/**
 * A socket server that streams audio chunks to the connected devices
 * - Maintains a list of connected clients
 * - Exports necessary functions to stream audio chunks from AudioCaptureService.kt
 */
class SocketServer {
    private var client: Socket? = null;
    private var server: ServerSocket? = null;
    private var outputStream: OutputStream? = null;
    private var hasSentTimestamp = false

    /**
     * Initializes socket server and handles client connections on separate thread
     */
    fun initStreamingServer(
        onClientConnected: () -> Unit,
        onClientDisconnected: () -> Unit
    ) {
        Thread {
            try {
                server = ServerSocket(1234);
                Log.d("StreamingServer", "Initialized the server");

                // Accept incoming connections
                client = server!!.accept();
                client!!.tcpNoDelay = true;
                outputStream = client!!.getOutputStream();

                // Send current timestamp for sync
                val startTime = System.currentTimeMillis()
                val timeBytes = ByteBuffer.allocate(8).putLong(startTime).array()
                outputStream?.write(timeBytes)
                outputStream?.flush()
                hasSentTimestamp = true
                Log.d("StreamingServer", "Sent starting timestamp: $startTime")
                Log.d("StreamingServer", "Client connected: ${client!!.inetAddress}");

                // Update UI that a client has connected
                onClientConnected();
            } catch (e: Exception) {
                Log.d("StreamingServer", e.message.toString());
            }
        }.start();
    }

    fun sendAudioChunks(buffer: ByteArray, bytesRead: Int) {
        try {
            outputStream?.write(buffer, 0, bytesRead)
            outputStream?.flush()
        } catch (e: Exception) {
            Log.e("SocketStreamer", "Send error: ${e.message}")
        }
    }

    fun stop() {
        outputStream?.close()
        client?.close()
        server?.close()
        outputStream = null
        client = null
        server = null
    }
}