package com.example.soundseederbutbetter

import android.util.Log
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketAddress

/**
 * A socket server that streams audio chunks to the connected devices
 * - Maintains a list of connected clients
 * - Exports necessary functions to stream audio chunks from AudioCaptureService.kt
 */
class SocketStreamServer {
    private var client: Socket? = null;
    private var server: ServerSocket? = null;
    private var outputStream: OutputStream? = null;

    /**
     * Initializes socket server and handles client connections on separate thread
     */
    fun initStreamingServer() {
        Thread {
            try {
                server = ServerSocket(1234);
                Log.d("StreamingServer", "Initialized the server");
                client = server!!.accept();
                outputStream = client!!.getOutputStream();
                Log.d("StreamingServer", "Client connected: ${client!!.inetAddress}");
            } catch (e: Exception) {
                Log.d("StreamingServer", e.message.toString());
            }
        }.start();
    }

    fun sendAudioChunks(buffer: ByteArray, bytesRead: Int) {
        try {
            Log.d("StreamingServer", "Sending audio chunks")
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