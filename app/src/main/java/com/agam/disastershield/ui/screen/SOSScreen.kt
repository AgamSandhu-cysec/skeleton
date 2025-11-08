package com.agam.disastershield.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agam.disastershield.ui.viewmodel.DashboardViewModel
import com.agam.disastershield.util.LocationHelper
import com.agam.disastershield.util.SOSHelper
import com.agam.disastershield.util.SecurityHelper
import android.location.Location
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SOSScreen(
    onBack: () -> Unit,
    viewModel: DashboardViewModel
) {
    val context = LocalContext.current
    var isSending by remember { mutableStateOf(false) }
    var messageSent by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    val contacts by viewModel.contacts.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        // Get current location
        LocationHelper.getCurrentLocation(context)?.addOnSuccessListener { location ->
            currentLocation = location
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOS Emergency") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (messageSent) {
                Text(
                    text = "SOS Alert Sent!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Text("Your emergency contacts have been notified.")
                Spacer(Modifier.height(32.dp))
                Button(onClick = onBack) {
                    Text("Back to Dashboard")
                }
            } else {
                Text(
                    text = "EMERGENCY SOS",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(32.dp))
                Text(
                    text = "Press the button below to send an emergency alert to all your emergency contacts.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(48.dp))
                
                if (contacts.isEmpty()) {
                    Text(
                        text = "No emergency contacts found. Please add contacts first.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text("This will notify ${contacts.size} contact(s)")
                    Spacer(Modifier.height(32.dp))
                    
                    Button(
                        onClick = {
                            isSending = true
                            coroutineScope.launch {
                                val userId = SecurityHelper.getUserId(context) ?: ""
                                SOSHelper.sendSOSMessage(
                                    context,
                                    contacts,
                                    currentLocation,
                                    userId
                                )
                                messageSent = true
                                isSending = false
                            }
                        },
                        enabled = !isSending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .size(200.dp)
                    ) {
                        if (isSending) {
                            CircularProgressIndicator()
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Send Alert")
                            }
                        }
                    }
                }
            }
        }
    }
}

