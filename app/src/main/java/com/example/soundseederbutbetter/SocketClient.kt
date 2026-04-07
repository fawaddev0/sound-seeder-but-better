package com.example.soundseederbutbetter

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.io.InputStream
import java.net.Socket

class SocketClient {
    private var socket: Socket? = null
    private var inputStream: InputStream? = null
    private var isRunning = false

    private val SAMPLE_RATE = 44100
    private val CHANNEL_CONFIG = AudioFormat.CHANNEL_OUT_STEREO
    private val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT

    private var audioTrack: AudioTrack? = null

    fun connect(ip: String) {
        Thread {
            try {
//                val minBufferSize = AudioTrack.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
//
//                audioTrack = AudioTrack.Builder()
//                    .setAudioAttributes(
//                        AudioAttributes.Builder()
//                            .setUsage(AudioAttributes.USAGE_MEDIA)
//                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
//                            .build()
//                    )
//                    .setAudioFormat(
//                        AudioFormat.Builder()
//                            .setEncoding(AUDIO_FORMAT)
//                            .setSampleRate(SAMPLE_RATE)
//                            .setChannelMask(CHANNEL_CONFIG)
//                            .build()
//                    )
//                    .setBufferSizeInBytes(minBufferSize)
//                    .setTransferMode(AudioTrack.MODE_STREAM)
//                    .build()

                Log.d("SocketClient", "Connecting...")
                socket = Socket(ip, 1234)

                // IMPORTANT: Disable Nagle's algorithm to prevent artificial TCP buffering
                socket!!.tcpNoDelay = true

                inputStream = socket!!.getInputStream()
                isRunning = true
                Log.d("SocketClient", "Connected to server!")

//                receiveAudio()
            } catch (e: Exception) {
                Log.e("SocketClient", "Connection error: ${e.message}")
            }
        }.start()
    }

    private fun receiveAudio() {
        val dataBuffer = ByteArray(7096)
        var isSynced = false
        var bytesToSkip: Long = 0

        try {
            // Start the track so it's ready to receive data immediately
            audioTrack?.play()

            while (isRunning && inputStream != null) {

                // STEP 1: Handle the initial Timestamp
                // STEP 1: Handle the initial Timestamp
                if (!isSynced) {
                    val timeBuffer = ByteArray(8)
                    var totalRead = 0

                    while (totalRead < 8) {
                        val r = inputStream!!.read(timeBuffer, totalRead, 8 - totalRead)
                        if (r == -1) return
                        totalRead += r
                    }

                    val hostStartTime = java.nio.ByteBuffer.wrap(timeBuffer).long
                    val currentTime = System.currentTimeMillis()

                    val lagMs = currentTime - hostStartTime

                    // Safety check: Only apply skip if clocks are mostly synced and lag is reasonable (0 to 5 seconds)
                    if (lagMs > 0 && lagMs < 5000) {
                        // 44.1 frames per ms, and 4 bytes per frame = 176.4 bytes per millisecond
                        var calculatedSkip = (lagMs * 176.4).toLong()

                        // Snap to the nearest 4-byte boundary to prevent splitting an audio frame
                        calculatedSkip -= (calculatedSkip % 4)
                        bytesToSkip = calculatedSkip

                        Log.d("Sync", "Host is ahead by ${lagMs}ms. Catching up by skipping $bytesToSkip bytes.")
                    } else {
                        // If lag is negative, or absurdly huge (clocks are out of sync), don't skip.
                        Log.d("Sync", "Lag calculation out of bounds (${lagMs}ms). Defaulting to 0 skip.")
                        bytesToSkip = 0
                    }

                    isSynced = true
                    continue
                }

                // STEP 2: Read the audio stream
                val bytesRead = inputStream!!.read(dataBuffer)
                if (bytesRead <= 0) break

                // STEP 3: The "Catch-Up" Mechanism (FIXED)
                if (bytesToSkip > 0) {
                    if (bytesToSkip >= bytesRead) {
                        // We need to skip this entire chunk
                        bytesToSkip -= bytesRead
                        continue
                    } else {
                        // We need to skip part of this chunk, and play the rest
                        val skipInt = bytesToSkip.toInt()
                        val bytesToPlay = bytesRead - skipInt

                        // Write starting from the 'skipInt' offset
                        audioTrack?.write(dataBuffer, skipInt, bytesToPlay)
                        bytesToSkip = 0
                        continue
                    }
                }

                // STEP 4: Play the synchronized data (Normal operation)
                audioTrack?.write(dataBuffer, 0, bytesRead)
            }
        } catch (e: Exception) {
            Log.e("Client", "Stream error: ${e.message}")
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
            Log.e("SocketClient", "Close error: ${e.message}")
        }
        inputStream = null
        socket = null
        Log.d("SocketClient", "Client stopped")
    }
}