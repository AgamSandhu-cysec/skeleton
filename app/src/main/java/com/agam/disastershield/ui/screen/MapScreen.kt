package com.agam.disastershield.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    userLat: Double? = null,
    userLon: Double? = null,
    viewModel: DashboardViewModel
) {
    val safeZones by viewModel.safeZones.collectAsState()
    val nearestSafeZone by viewModel.nearestSafeZone.collectAsState()

    val defaultLocation = LatLng(28.6139, 77.2090) // Default to Delhi
    val userLocation = if (userLat != null && userLon != null) {
        LatLng(userLat, userLon)
    } else {
        defaultLocation
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLocation, 12f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Safe Zones Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                // User location marker
                if (userLat != null && userLon != null) {
                    Marker(
                        state = MarkerState(position = userLocation),
                        title = "Your Location"
                    )
                }

                // Safe zone markers
                safeZones.forEach { zone ->
                    Marker(
                        state = MarkerState(
                            position = LatLng(zone.latitude, zone.longitude)
                        ),
                        title = zone.name,
                        snippet = "${zone.currentOccupancy}/${zone.capacity} capacity"
                    )
                }

                // Nearest safe zone circle
                nearestSafeZone?.let { zone ->
                    Circle(
                        center = LatLng(zone.latitude, zone.longitude),
                        radius = 500.0,
                        fillColor = androidx.compose.ui.graphics.Color(0x3300FF00),
                        strokeColor = androidx.compose.ui.graphics.Color(0xFF00FF00)
                    )
                }
            }

            // Info card for nearest safe zone
            nearestSafeZone?.let { zone ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Nearest Safe Zone",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = zone.name)
                        Text(text = zone.address)
                        Text(text = "Capacity: ${zone.currentOccupancy}/${zone.capacity}")
                    }
                }
            }
        }
    }
}
