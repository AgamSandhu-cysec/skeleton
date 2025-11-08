package com.agam.disastershield.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import java.text.SimpleDateFormat
import java.util.*

data class VictimLocation(
    val userId: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Long,
    val batteryLevel: Int?,
    val alertType: String,
    val phoneNumber: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVictimTrackerScreen(
    onBack: () -> Unit,
    victims: List<VictimLocation> = emptyList() // Would come from ViewModel/Firebase
) {
    val context = LocalContext.current
    var selectedVictim by remember { mutableStateOf<VictimLocation?>(null) }

    // Default camera position
    val defaultLocation = LatLng(28.6139, 77.2090)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            selectedVictim?.let { LatLng(it.latitude, it.longitude) } ?: defaultLocation,
            12f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Victim Tracker") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Map View
            Box(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    victims.forEach { victim ->
                        val pinColor = when (victim.alertType) {
                            "SOS" -> androidx.compose.ui.graphics.Color.Red
                            "PERIODIC_UPDATE" -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
                            else -> androidx.compose.ui.graphics.Color.Green
                        }

                        Marker(
                            state = MarkerState(
                                position = LatLng(victim.latitude, victim.longitude)
                            ),
                            title = victim.name,
                            snippet = "Last update: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(victim.timestamp))}",
                            onClick = {
                                selectedVictim = victim
                                true
                            }
                        )
                    }
                }

                // Selected victim info card
                selectedVictim?.let { victim ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .align(Alignment.BottomCenter),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = victim.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Alert Type: ${victim.alertType}")
                            Text("Accuracy: ${victim.accuracy}m")
                            Text("Battery: ${victim.batteryLevel ?: "N/A"}%")
                            Text("Time: ${SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(victim.timestamp))}")
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (victim.phoneNumber != null) {
                                    Button(
                                        onClick = {
                                            com.agam.disastershield.util.SOSHelper.callEmergency(
                                                context,
                                                victim.phoneNumber
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Call")
                                    }
                                }
                                Button(
                                    onClick = { /* Send message */ },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Message")
                                }
                            }
                        }
                    }
                }
            }

            // Sidebar with victim list
            Surface(
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column {
                    Text(
                        text = "Active Victims (${victims.size})",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(victims) { victim ->
                            VictimListItem(
                                victim = victim,
                                onClick = { selectedVictim = victim },
                                isSelected = selectedVictim?.userId == victim.userId
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VictimListItem(
    victim: VictimLocation,
    onClick: () -> Unit,
    isSelected: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = victim.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = when (victim.alertType) {
                        "SOS" -> MaterialTheme.colorScheme.error
                        "PERIODIC_UPDATE" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.secondary
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = victim.alertType,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError
                    )
                }
            }
            Text(
                text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(victim.timestamp)),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Battery: ${victim.batteryLevel ?: "N/A"}%",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

