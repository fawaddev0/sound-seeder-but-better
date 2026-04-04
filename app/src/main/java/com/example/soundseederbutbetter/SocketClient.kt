package com.example.soundseederbutbetter

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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

    // 1. Audio Configuration Constants (Must match Server)
    private val SAMPLE_RATE = 44100
    private val CHANNEL_CONFIG = AudioFormat.CHANNEL_OUT_STEREO
    private val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT

    private var audioTrack: AudioTrack? = null

    /**
     * Connects to the server and starts listening for data on a background thread
     */
    fun startClient() {
        Thread {
            try {
                val minBufferSize = AudioTrack.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AUDIO_FORMAT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(CHANNEL_CONFIG)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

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
        val buffer = ByteArray(8192) // Match this to your server's buffer size if possible
        try {
            audioTrack?.play()

            while (isRunning && inputStream != null) {
                val bytesRead = inputStream!!.read(buffer)
                if (bytesRead == -1) break // Server closed the connection

                // PROCESS DATA HERE
                // You would typically pass 'buffer' to an AudioTrack for playback
//                handleAudioData(buffer, bytesRead)
                if (bytesRead > 0) {
                    // This sends the bytes to the speaker
                    audioTrack?.write(buffer, 0, bytesRead)
                }
                Log.d("SteamingClient", "Received audio chunks $bytesRead")
            }
        } catch (e: Exception) {
            Log.e("StreamClient", "Read error: ${e.message}")
        } finally {
            stopClient()
        }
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