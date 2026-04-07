package com.example.soundseederbutbetter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import android.widget.Toast
import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

//    private lateinit var mediaProjectionManager: MediaProjectionManager
//    private lateinit var projectionLauncher: ActivityResultLauncher<Intent>
//
//    private lateinit var clientSocket: SocketClient;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }

//        // Get media projection service
//        mediaProjectionManager =
//            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;
//
//        // registers the permission dialog callback
//        projectionLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            // If permission granted, then start the service with the result
//            if (result.resultCode == RESULT_OK && result.data != null) {
//                val intent = Intent(this, AudioCaptureService::class.java).apply {
//                    action = "START_CAPTURE"
//                    putExtra("resultCode", result.resultCode)
//                    putExtra("data", result.data)
//                }
//                startForegroundService(intent)
//            }
//        }
    }

//    private fun start() {
//        // Trigger the permission dialogue
//        projectionLauncher.launch(mediaProjectionManager.createScreenCaptureIntent())
//    }
//
//    private fun stop() {
//        val intent = Intent(this, AudioCaptureService::class.java).apply {
//            action = "STOP_CAPTURE"
//        }
//        startService(intent)
//    }
//
//    private fun startClient() {
//        clientSocket = SocketClient();
//        clientSocket.startClient();
//    }
}

@Composable
fun MainScreen() {
//    RolePickerScreen(start, stop, startClient)

    var role by remember { mutableStateOf<String?>(null) } // "host" or "client"

    Surface(modifier = Modifier.fillMaxSize()) {
        when (role) {
            null -> RolePickerScreen(pickRole = { role = it })
            "host" -> HostScreen()
            "speaker" -> SpeakerScreen()
        }
    }
}

@Composable
fun RolePickerScreen(pickRole: (role: String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SoundSeeder", fontSize = 28.sp)
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { pickRole("host") },
            modifier = Modifier.width(200.dp)
        ) {
            Text("Host")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { pickRole("speaker") },
            modifier = Modifier.width(200.dp)
        ) {
            Text("Speaker")
        }
    }
}