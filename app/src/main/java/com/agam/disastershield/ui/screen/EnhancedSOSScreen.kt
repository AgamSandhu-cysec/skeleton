package com.agam.disastershield.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agam.disastershield.R
import com.agam.disastershield.data.model.AlertType
import com.agam.disastershield.ui.viewmodel.DashboardViewModel
import com.agam.disastershield.util.*
import android.location.Location
import kotlinx.coroutines.launch

enum class EmergencyService {
    POLICE, AMBULANCE, PERSONAL_CONTACT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedSOSScreen(
    onBack: () -> Unit,
    viewModel: DashboardViewModel
) {
    val context = LocalContext.current
    var isSending by remember { mutableStateOf(false) }
    var messageSent by remember { mutableStateOf(false) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var showPersonalContactDialog by remember { mutableStateOf(false) }
    var selectedService by remember { mutableStateOf<EmergencyService?>(null) }
    var selectedContact by remember { mutableStateOf<com.agam.disastershield.data.model.EmergencyContact?>(null) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    val contacts by viewModel.contacts.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Animation for pulsing effect
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Start vibration and sound when screen opens
    LaunchedEffect(Unit) {
        VibrationHelper.vibratePattern(
            context,
            longArrayOf(0, 500, 200, 500, 200, 500)
        )
        SoundHelper.playAlertSound(context)
    }

    // Get current location
    LaunchedEffect(Unit) {
        LocationHelper.getCurrentLocation(context)?.addOnSuccessListener { location ->
            currentLocation = location
        }
    }

    // Cleanup on back
    DisposableEffect(Unit) {
        onDispose {
            SoundHelper.stopAlertSound()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(context.getString(R.string.emergency_alert)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                navigationIcon = {
                    IconButton(onClick = {
                        SoundHelper.stopAlertSound()
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = context.getString(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (messageSent) {
                    Text(
                        text = context.getString(R.string.sos_activated),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = context.getString(R.string.location_shared),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = {
                            SoundHelper.stopAlertSound()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(context.getString(R.string.back_to_dashboard))
                    }
                } else {
                    // Animated SOS icon
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "SOS",
                        modifier = Modifier
                            .size((200 * scale).dp)
                            .padding(32.dp),
                        tint = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(32.dp))

                    Text(
                        text = context.getString(R.string.emergency_alert),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = context.getString(R.string.choose_emergency_service),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(48.dp))

                    Button(
                        onClick = {
                            showServiceDialog = true
                        },
                        enabled = !isSending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onError)
                        } else {
                            Text(
                                text = context.getString(R.string.call_emergency),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Emergency Service Selection Dialog
    if (showServiceDialog) {
        AlertDialog(
            onDismissRequest = { showServiceDialog = false },
            title = { Text(context.getString(R.string.select_emergency_service)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Police
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedService = EmergencyService.POLICE
                                showServiceDialog = false
                                callEmergencyService(context, EmergencyService.POLICE, contacts, currentLocation, viewModel, coroutineScope) {
                                    messageSent = true
                                    isSending = false
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(Icons.Default.LocalPolice, contentDescription = null, modifier = Modifier.size(40.dp))
                            Column {
                                Text(context.getString(R.string.police), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(context.getString(R.string.call_police), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    
                    // Ambulance
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedService = EmergencyService.AMBULANCE
                                showServiceDialog = false
                                callEmergencyService(context, EmergencyService.AMBULANCE, contacts, currentLocation, viewModel, coroutineScope) {
                                    messageSent = true
                                    isSending = false
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(40.dp))
                            Column {
                                Text(context.getString(R.string.ambulance), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(context.getString(R.string.call_ambulance), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    
                    // Personal Contact
                    if (contacts.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedService = EmergencyService.PERSONAL_CONTACT
                                    showServiceDialog = false
                                    showPersonalContactDialog = true
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(context.getString(R.string.personal_contact), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(context.getString(R.string.select_personal_contact), style = MaterialTheme.typography.bodySmall)
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null)
                            }
                        }
                    } else {
                        // Show option to add contacts if none exist
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Navigate to contacts screen - this will be handled by parent
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(40.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(context.getString(R.string.personal_contact), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(context.getString(R.string.no_emergency_contacts), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showServiceDialog = false }) {
                    Text(context.getString(R.string.cancel))
                }
            }
        )
    }
    
    // Personal Contact Selection Dialog
    if (showPersonalContactDialog) {
        AlertDialog(
            onDismissRequest = { showPersonalContactDialog = false },
            title = { Text(context.getString(R.string.select_personal_contact)) },
            text = {
                Column {
                    if (contacts.isEmpty()) {
                        Text(context.getString(R.string.no_emergency_contacts))
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = {
                            showPersonalContactDialog = false
                        }) {
                            Text(context.getString(R.string.manage_contacts))
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 400.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(contacts) { contact ->
                                var showEditContactDialog by remember { mutableStateOf(false) }
                                
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = contact.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = contact.phoneNumber,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            if (contact.isPrimary) {
                                                Badge {
                                                    Text("Primary")
                                                }
                                            }
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { showEditContactDialog = true }
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(
                                                onClick = {
                                                    selectedContact = contact
                                                    showPersonalContactDialog = false
                                                    callEmergencyService(
                                                        context,
                                                        EmergencyService.PERSONAL_CONTACT,
                                                        listOf(contact),
                                                        currentLocation,
                                                        viewModel,
                                                        coroutineScope
                                                    ) {
                                                        messageSent = true
                                                        isSending = false
                                                    }
                                                }
                                            ) {
                                                Icon(Icons.Default.Call, contentDescription = "Call")
                                            }
                                        }
                                    }
                                }
                                
                                // Edit Contact Dialog
                                if (showEditContactDialog) {
                                    EditContactDialog(
                                        contact = contact,
                                        onDismiss = { showEditContactDialog = false },
                                        onSave = { updatedContact ->
                                            coroutineScope.launch {
                                                viewModel.updateContact(updatedContact)
                                            }
                                            showEditContactDialog = false
                                        },
                                        onDelete = {
                                            coroutineScope.launch {
                                                viewModel.deleteContact(contact.id)
                                            }
                                            showEditContactDialog = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPersonalContactDialog = false }) {
                    Text(context.getString(R.string.cancel))
                }
            }
        )
    }
}

fun callEmergencyService(
    context: android.content.Context,
    service: EmergencyService,
    contacts: List<com.agam.disastershield.data.model.EmergencyContact>,
    location: Location?,
    viewModel: DashboardViewModel,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onComplete: () -> Unit
) {
    val phoneNumber = when (service) {
        EmergencyService.POLICE -> "100"
        EmergencyService.AMBULANCE -> "102"
        EmergencyService.PERSONAL_CONTACT -> {
            contacts.firstOrNull { it.isPrimary }?.phoneNumber ?: contacts.firstOrNull()?.phoneNumber ?: ""
        }
    }
    
    if (phoneNumber.isNotEmpty()) {
        // Auto-dial the number
        SOSHelper.callEmergency(context, phoneNumber)
        
        // Send SOS message and location update
        coroutineScope.launch {
            val userId = SecurityHelper.getUserId(context) ?: ""
            
            // Trigger immediate location update with SOS type
            if (location != null) {
                LocationHelper.sendImmediateLocationUpdate(
                    context,
                    location,
                    AlertType.SOS
                )
            }
            
            // Send SOS message to all contacts
            if (contacts.isNotEmpty()) {
                SOSHelper.sendSOSMessage(
                    context,
                    contacts,
                    location,
                    userId
                )
            }
            
            onComplete()
            SoundHelper.stopAlertSound()
        }
    } else {
        onComplete()
    }
}
