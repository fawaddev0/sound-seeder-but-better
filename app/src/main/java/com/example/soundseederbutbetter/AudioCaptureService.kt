package com.example.soundseederbutbetter

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.telephony.mbms.StreamingService
import android.util.Log

class AudioCaptureService: Service() {

    private var mediaProjection: MediaProjection? = null
    private var audioRecord: AudioRecord? = null
    private var isCapturing = false
    private var audioFileWriter: AudioFileWriter? = null;

    private var streamServer: SocketStreamServer? = null;

    override fun onBind(p0: Intent?): IBinder? {
        return null;
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START_CAPTURE" -> {
                val resultCode = intent.getIntExtra("resultCode", -1);
                val data = intent.getParcelableExtra<Intent>("data");
                Log.d("AudioCaptureService", resultCode.toString());
                if (data != null) startCapture(resultCode, data)
            }
            "STOP_CAPTURE" -> stopCapture()
        }

        return START_STICKY;
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        Log.d("AudioCaptureService", "Initializing...");

        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Log.d("AudioCaptureService", "Mic permission not granted")
        }

        // Initialize streaming server
        streamServer = SocketStreamServer();
        streamServer?.initStreamingServer();

        // foreground service needs a notification — required by Android
        startForeground(NotificationHelper.NOTIFICATION_ID, NotificationHelper.createNotification(this));

        // get MediaProjection from the permission result
        val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = projectionManager.getMediaProjection(resultCode, data)

        // build the capture config
        val config = AudioPlaybackCaptureConfiguration.Builder(mediaProjection!!)
            .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
            .addMatchingUsage(AudioAttributes.USAGE_GAME)
            .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
            .build()

        val bufferSize = AudioRecord.getMinBufferSize(
            44100,
            AudioFormat.CHANNEL_IN_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioRecord = AudioRecord.Builder()
            .setAudioPlaybackCaptureConfig(config)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(44100)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .build()

        audioRecord?.startRecording()
//        audioFileWriter = AudioFileWriter(this)
//        audioFileWriter?.start()
        isCapturing = true
        Log.d("AudioCaptureService", "Started audio capture")

        // read loop on a background thread
        Thread {
            val buffer = ByteArray(bufferSize)
            while (isCapturing) {
                val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (bytesRead > 0) {
                    // TODO: send buffer over WebSocket
                    val isAllZeros = buffer.all { it == 0.toByte() }
                    Log.d("AudioCaptureService", "Read $bytesRead bytes | silence: $isAllZeros")
                    if (!isAllZeros) {
                        streamServer?.sendAudioChunks(buffer, bytesRead);
                    }
                }
            }
        }.start()
    }

    private fun stopCapture() {
        Log.d("AudioCaptureService", "Stopped audio capture");
        isCapturing = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        mediaProjection?.stop()
        mediaProjection = null
        audioFileWriter?.stop()
        audioFileWriter = null
        streamServer?.stop();
        streamServer = null;
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        Log.d("AudioCaptureService", "Stopped audio capture")
    }
}