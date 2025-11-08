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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agam.disastershield.data.model.AlertSeverity
import com.agam.disastershield.data.model.Resource
import com.agam.disastershield.data.model.ResourceType
import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AdminViewModel,
    onNavigateToVictimTracker: () -> Unit = {}
) {
    var showAlertDialog by remember { mutableStateOf(false) }
    var showSafeZoneDialog by remember { mutableStateOf(false) }
    var showResourceDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val safeZones by viewModel.safeZones.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Alerts") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Safe Zones") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Resources") }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { 
                        selectedTab = 3
                        onNavigateToVictimTracker()
                    },
                    text = { Text("Victim Tracker") }
                )
            }

            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Button(
                            onClick = { showAlertDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Push New Alert")
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Button(
                                onClick = { showSafeZoneDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add Safe Zone")
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                        items(safeZones) { zone ->
                            SafeZoneAdminCard(zone = zone) {
                                viewModel.deleteSafeZone(zone.id)
                            }
                        }
                    }
                }
                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Button(
                                onClick = { showResourceDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add Resource")
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                        items(resources) { resource ->
                            ResourceAdminCard(resource = resource) {
                                viewModel.deleteResource(resource.id)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAlertDialog) {
        PushAlertDialog(
            onDismiss = { showAlertDialog = false },
            onConfirm = { title, message, severity ->
                viewModel.pushAlert(title, message, severity)
                showAlertDialog = false
            }
        )
    }

    if (showSafeZoneDialog) {
        AddSafeZoneDialog(
            onDismiss = { showSafeZoneDialog = false },
            onConfirm = { safeZone ->
                viewModel.addSafeZone(safeZone)
                showSafeZoneDialog = false
            }
        )
    }

    if (showResourceDialog) {
        AddResourceDialog(
            onDismiss = { showResourceDialog = false },
            onConfirm = { resource ->
                viewModel.addResource(resource)
                showResourceDialog = false
            }
        )
    }
}

@Composable
fun PushAlertDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, AlertSeverity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(AlertSeverity.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Push Alert") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Text("Severity:")
                AlertSeverity.values().forEach { sev ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = severity == sev,
                            onClick = { severity = sev }
                        )
                        Text(sev.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(title, message, severity) },
                enabled = title.isNotBlank() && message.isNotBlank()
            ) {
                Text("Push")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddSafeZoneDialog(
    onDismiss: () -> Unit,
    onConfirm: (SafeZone) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Safe Zone") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    label = { Text("Latitude") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    label = { Text("Longitude") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacity,
                    onValueChange = { capacity = it },
                    label = { Text("Capacity") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        SafeZone(
                            id = System.currentTimeMillis().toString(),
                            name = name,
                            address = address,
                            latitude = latitude.toDoubleOrNull() ?: 0.0,
                            longitude = longitude.toDoubleOrNull() ?: 0.0,
                            capacity = capacity.toIntOrNull() ?: 0
                        )
                    )
                },
                enabled = name.isNotBlank() && address.isNotBlank() &&
                        latitude.toDoubleOrNull() != null &&
                        longitude.toDoubleOrNull() != null &&
                        capacity.toIntOrNull() != null
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddResourceDialog(
    onDismiss: () -> Unit,
    onConfirm: (Resource) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ResourceType.OTHER) }
    var quantity by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Resource") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Type:")
                ResourceType.values().forEach { resType ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = type == resType,
                            onClick = { type = resType }
                        )
                        Text(resType.name)
                    }
                }
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    label = { Text("Latitude") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    label = { Text("Longitude") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        Resource(
                            id = System.currentTimeMillis().toString(),
                            name = name,
                            type = type,
                            quantity = quantity.toIntOrNull() ?: 0,
                            location = location,
                            latitude = latitude.toDoubleOrNull() ?: 0.0,
                            longitude = longitude.toDoubleOrNull() ?: 0.0
                        )
                    )
                },
                enabled = name.isNotBlank() && location.isNotBlank() &&
                        quantity.toIntOrNull() != null &&
                        latitude.toDoubleOrNull() != null &&
                        longitude.toDoubleOrNull() != null
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SafeZoneAdminCard(zone: SafeZone, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = zone.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = zone.address)
            Text(text = "Capacity: ${zone.currentOccupancy}/${zone.capacity}")
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDelete) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ResourceAdminCard(resource: Resource, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = resource.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = "Type: ${resource.type.name}")
            Text(text = "Quantity: ${resource.quantity}")
            Text(text = "Location: ${resource.location}")
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDelete) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

