package com.example.soundseederbutbetter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.Socket

sealed interface ConnectionStatus {
    data object Idle : ConnectionStatus
    data object Connecting : ConnectionStatus
    data object Connected : ConnectionStatus
    data class Failed(val reason: String) : ConnectionStatus
}

@Composable
fun SpeakerScreen() {
    var ipInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<ConnectionStatus>(ConnectionStatus.Idle) }
    var socket = remember { SocketClient() }

    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val isConnectEnabled = ipInput.isNotBlank() && status !is ConnectionStatus.Connecting

    // Clean up socket if composable leaves composition
    DisposableEffect(Unit) {
        onDispose { socket?.stopClient() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Connect to Host", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = ipInput,
            onValueChange = { ipInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Host IP Address") },
            placeholder = { Text("e.g. 192.168.1.5") },
            singleLine = true,
            enabled = status !is ConnectionStatus.Connected,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    if (isConnectEnabled) {
                        scope.launch {
                            status = ConnectionStatus.Connecting
                            status = try {
                                socket.connect(ipInput.trim());
                                ConnectionStatus.Connected
                            } catch (e: Exception) {
                                ConnectionStatus.Failed(e.message ?: "Unknown error")
                            }
                        }
                    }
                },
            ),
        )

        Button(
            onClick = {
                keyboardController?.hide()
                if (status is ConnectionStatus.Connected) {
                    socket.stopClient()
                    status = ConnectionStatus.Idle
                } else {
                    scope.launch {
                        status = ConnectionStatus.Connecting
                        status = try {
                            socket.connect(ipInput.trim());
                            ConnectionStatus.Connected
                        } catch (e: Exception) {
                            ConnectionStatus.Failed(e.message ?: "Unknown error")
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isConnectEnabled || status is ConnectionStatus.Connected,
            colors = if (status is ConnectionStatus.Connected) {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.buttonColors()
            },
        ) {
            if (status is ConnectionStatus.Connecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.width(8.dp))
                Text("Connecting…")
            } else if (status is ConnectionStatus.Connected) {
                Text("Disconnect")
            } else {
                Text("Connect")
            }
        }

        // Status row
        val (icon, label, color) = when (val s = status) {
            is ConnectionStatus.Idle -> Triple(
                Icons.Default.Warning,
                "Not connected",
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            )
            is ConnectionStatus.Connecting -> return@Column
            is ConnectionStatus.Connected -> Triple(
                Icons.Default.CheckCircle,
                "Connected — receiving audio",
                MaterialTheme.colorScheme.primary,
            )
            is ConnectionStatus.Failed -> Triple(
                Icons.Default.Clear,
                "Failed: ${s.reason}",
                MaterialTheme.colorScheme.error,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = color)
        }
    }
}