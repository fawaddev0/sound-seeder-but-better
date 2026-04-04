package com.example.soundseederbutbetter

import android.util.Log
import java.io.InputStream
import java.net.Socket

/**
 * A socket client that receives audio chunks from the SocketStreamServer
 */
class SocketClient {
    private var socket: Socket? = null
    private var inputStream: InputStream? = null
    private var isRunning = false

    /**
     * Connects to the server and starts listening for data on a background thread
     */
    fun startClient() {
        Thread {
            try {
                Log.d("StreamClient", "Connecting...")
                socket = Socket("192.168.100.8", 1234)
                inputStream = socket!!.getInputStream()
                isRunning = true
                Log.d("StreamClient", "Connected to server!")

                receiveAudio()
            } catch (e: Exception) {
                Log.e("StreamClient", "Connection error: ${e.message}")
            }
        }.start()
    }

    private fun receiveAudio() {
        val buffer = ByteArray(4096) // Match this to your server's buffer size if possible
        try {
            while (isRunning && inputStream != null) {
                val bytesRead = inputStream!!.read(buffer)
                if (bytesRead == -1) break // Server closed the connection

                // PROCESS DATA HERE
                // You would typically pass 'buffer' to an AudioTrack for playback
//                handleAudioData(buffer, bytesRead)
                Log.d("SteamingClient", "Received audio chunks $bytesRead")
            }
        } catch (e: Exception) {
            Log.e("StreamClient", "Read error: ${e.message}")
        } finally {
            stopClient()
        }
    }

    private fun handleAudioData(buffer: ByteArray, length: Int) {
        // Log.d("StreamClient", "Received $length bytes")
        // Implementation: audioTrack.write(buffer, 0, length)
    }

    fun stopClient() {
        isRunning = false
        try {
            inputStream?.close()
            socket?.close()
        } catch (e: Exception) {
            Log.e("StreamClient", "Close error: ${e.message}")
        }
        inputStream = null
        socket = null
        Log.d("StreamClient", "Client stopped")
    }
}