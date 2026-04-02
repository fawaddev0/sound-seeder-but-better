package com.example.soundseederbutbetter

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat

object NotificationHelper {
    private const val CHANNEL_ID = "audio_capture"
    private const val CHANNEL_NAME = "Audio Capture"
    const val NOTIFICATION_ID = 1

    fun createNotification(context: Context): android.app.Notification {
        createChannel(context)
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("SoundSeeder")
            .setContentText("Capturing audio...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
    }

    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        )
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}