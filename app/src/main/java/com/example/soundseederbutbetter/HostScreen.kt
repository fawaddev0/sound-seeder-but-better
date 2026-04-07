package com.example.soundseederbutbetter

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import java.net.Inet4Address
import java.net.NetworkInterface

@Composable
fun HostScreen() {
    val hostIp = remember { getLocalIpAddress() }
    var connectedSpeakers by remember { mutableIntStateOf(0) }
    var server = remember { SocketServer() }

    LaunchedEffect(Unit) {
        server.initStreamingServer(
            onClientConnected = { connectedSpeakers += 1 },
            onClientDisconnected = { connectedSpeakers -= 1 }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Host", style = MaterialTheme.typography.headlineMedium)

        IpCard(hostIp = hostIp)

        SpeakerCountCard(
            count = connectedSpeakers,
//            onDisconnectAll = { connectedSpeakers = emptyList() }, // TODO: implement a real disconnectAll
        )
    }
}

@Composable
private fun IpCard(hostIp: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Your IP Address",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )
            Text(
                text = hostIp,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = "Share this with your speakers",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
            )
        }
    }
}

@Composable
private fun SpeakerCountCard(
    count: Int,
//    onDisconnectAll: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column {
                    Text(
                        text = "$count Speaker(s) Connected",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (count == 0) {
                        Text(
                            text = "Waiting for speakers to join…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        )
                    }
                }
            }

//            if (count > 0) {
//                TextButton(
//                    onClick = onDisconnectAll,
//                    colors = ButtonDefaults.textButtonColors(
//                        contentColor = MaterialTheme.colorScheme.error,
//                    ),
//                ) {
//                    Text("Disconnect All")
//                }
//            }
        }
    }
}

private fun getLocalIpAddress(): String {
    return NetworkInterface.getNetworkInterfaces()
        ?.toList()
        ?.flatMap { it.inetAddresses.toList() }
        ?.firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
        ?.hostAddress ?: "Unavailable"
}