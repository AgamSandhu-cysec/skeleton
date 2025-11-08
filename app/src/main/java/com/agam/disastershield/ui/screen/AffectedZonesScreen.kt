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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agam.disastershield.data.model.AffectedZone
import com.agam.disastershield.data.model.ZoneSeverity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AffectedZonesScreen(
    onBack: () -> Unit,
    affectedZones: List<AffectedZone> = emptyList()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Affected Zones - Stay Away") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (affectedZones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "No Affected Zones",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "All areas are currently safe",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚠️ Warning",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "The following areas are affected. Please stay away from these zones for your safety.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                items(affectedZones) { zone ->
                    AffectedZoneCard(zone = zone)
                }
            }
        }
    }
}

@Composable
fun AffectedZoneCard(zone: AffectedZone) {
    val severityColor = when (zone.severity) {
        ZoneSeverity.LOW -> Color(0xFFFFEB3B) // Yellow
        ZoneSeverity.MEDIUM -> Color(0xFFFF9800) // Orange
        ZoneSeverity.HIGH -> Color(0xFFFF5722) // Deep Orange
        ZoneSeverity.CRITICAL -> Color(0xFFF44336) // Red
    }

    val severityText = when (zone.severity) {
        ZoneSeverity.LOW -> "Caution"
        ZoneSeverity.MEDIUM -> "Avoid"
        ZoneSeverity.HIGH -> "Strongly Avoid"
        ZoneSeverity.CRITICAL -> "Do Not Enter"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = zone.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = severityColor,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = severityText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = zone.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Location",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%.4f", zone.latitude)}, ${String.format("%.4f", zone.longitude)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Column {
                    Text(
                        text = "Radius",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${zone.radius.toInt()}m",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "Reported: ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(zone.timestamp))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

