package com.example.soundseederbutbetter

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class AudioFileWriter(context: Context) {

    private val outputFile = File(context.getExternalFilesDir(null), "capture_test.pcm")
    private var fileOutputStream: FileOutputStream? = null

    fun start() {
        fileOutputStream = FileOutputStream(outputFile)
        Log.d("AudioFileWriter", "Saving to: ${outputFile.absolutePath}")
    }

    fun write(buffer: ByteArray, bytesRead: Int) {
        fileOutputStream?.write(buffer, 0, bytesRead)
    }

    fun stop() {
        fileOutputStream?.flush()
        fileOutputStream?.close()
        fileOutputStream = null
        Log.d("AudioFileWriter", "File saved at: ${outputFile.absolutePath}")
    }
}