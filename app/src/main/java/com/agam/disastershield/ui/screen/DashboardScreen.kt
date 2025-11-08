package com.agam.disastershield.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.agam.disastershield.R
import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.model.AlertSeverity
import com.agam.disastershield.data.model.EmergencyContact
import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.ui.viewmodel.DashboardViewModel
import com.agam.disastershield.util.LocationHelper
import com.agam.disastershield.util.SafetyStatusManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt
import java.text.SimpleDateFormat
import java.util.*
import android.location.Address
import android.location.Geocoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAdmin: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToMap: () -> Unit,
    onSOSClick: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToCreateReport: () -> Unit = {},
    onNavigateToAffectedZones: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    viewModel: DashboardViewModel
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val alerts by viewModel.alerts.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val safeZones by viewModel.safeZones.collectAsState()
    val nearestSafeZone by viewModel.nearestSafeZone.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val safetyStatus by viewModel.safetyStatus.collectAsState()
    val safetyStatusLocation by viewModel.safetyStatusLocation.collectAsState()
    
    var showSafetyStatusDialog by remember { mutableStateOf(false) }
    var currentLocationAddress by remember { mutableStateOf<String?>(null) }
    
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    
    // Get current location address
    LaunchedEffect(Unit) {
        try {
            val locationTask = LocationHelper.getCurrentLocation(context)
            locationTask?.addOnSuccessListener { location ->
                if (location != null) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses: List<Address>? = geocoder.getFromLocation(
                            location.latitude,
                            location.longitude,
                            1
                        )
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0]
                            val addressString = StringBuilder()
                            if (address.getAddressLine(0) != null) {
                                addressString.append(address.getAddressLine(0))
                            } else {
                                if (address.locality != null) addressString.append(address.locality)
                                if (address.adminArea != null) {
                                    if (addressString.isNotEmpty()) addressString.append(", ")
                                    addressString.append(address.adminArea)
                                }
                            }
                            currentLocationAddress = addressString.toString()
                        } else {
                            currentLocationAddress = "${location.latitude}, ${location.longitude}"
                        }
                    } catch (e: Exception) {
                        currentLocationAddress = "${location.latitude}, ${location.longitude}"
                    }
                } else {
                    currentLocationAddress = context.getString(R.string.location_not_available)
                }
            }?.addOnFailureListener {
                currentLocationAddress = context.getString(R.string.location_not_available)
            }
        } catch (e: Exception) {
            currentLocationAddress = context.getString(R.string.location_not_available)
        }
    }
    
    // Draggable chatbot button position (in pixels, relative to Box)
    var chatbotPositionX by remember { mutableStateOf<Float?>(null) }
    var chatbotPositionY by remember { mutableStateOf<Float?>(null) }
    val chatbotSize = 56.dp
    val padding = 16.dp
    
    // Initialize to bottom-right if not set
    LaunchedEffect(Unit) {
        if (chatbotPositionX == null || chatbotPositionY == null) {
            val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
            val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
            val chatbotSizePx = with(density) { chatbotSize.toPx() }
            val paddingPx = with(density) { padding.toPx() }
            chatbotPositionX = screenWidthPx - chatbotSizePx - paddingPx
            chatbotPositionY = screenHeightPx - chatbotSizePx - paddingPx
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = context.getString(R.string.disaster_shield),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            Icons.Default.Person, 
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            Icons.Default.Settings, 
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Safety Status Card
                item {
                    val statusText = when (safetyStatus) {
                        SafetyStatusManager.SafetyStatus.SAFE -> context.getString(R.string.you_are_marked_safe)
                        SafetyStatusManager.SafetyStatus.UNSAFE -> context.getString(R.string.safety_status_unsafe)
                        SafetyStatusManager.SafetyStatus.NEED_HELP -> context.getString(R.string.safety_status_need_help)
                        SafetyStatusManager.SafetyStatus.EVACUATING -> context.getString(R.string.safety_status_evacuating)
                        null -> context.getString(R.string.you_are_marked_safe)
                    }
                    SafetyStatusCard(
                        location = currentLocationAddress ?: safetyStatusLocation ?: context.getString(R.string.location_not_available),
                        status = statusText,
                        onUpdate = { showSafetyStatusDialog = true }
                    )
                }

                // Quick Actions Grid
                item {
                    Text(
                        text = context.getString(R.string.quick_actions),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            title = context.getString(R.string.emergency_alerts),
                            icon = Icons.Default.Warning,
                            iconColor = Color(0xFFE53935),
                            modifier = Modifier.weight(1f),
                            onClick = { /* TODO */ }
                        )
                        QuickActionCard(
                            title = context.getString(R.string.weather_alerts),
                            icon = Icons.Default.WbSunny,
                            iconColor = Color(0xFF42A5F5),
                            modifier = Modifier.weight(1f),
                            onClick = { /* TODO */ }
                        )
                    }
                }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            title = context.getString(R.string.my_reports),
                            icon = Icons.Default.Description,
                            iconColor = Color(0xFF66BB6A),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToReports
                        )
                        QuickActionCard(
                            title = context.getString(R.string.volunteer_hub),
                            icon = Icons.Default.Favorite,
                            iconColor = Color(0xFFFF9800),
                            modifier = Modifier.weight(1f),
                            onClick = { /* TODO */ }
                        )
                    }
                }

                // Emergency Contacts Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.emergency_contacts),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onNavigateToContacts) {
                            Text(
                                text = context.getString(R.string.view_all),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (contacts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            text = context.getString(R.string.no_emergency_contacts_added),
                            actionText = context.getString(R.string.add_contact),
                            onClick = onNavigateToContacts
                        )
                    }
                } else {
                    items(contacts.take(3)) { contact ->
                        ModernContactCard(contact = contact, onCall = {
                            com.agam.disastershield.util.SOSHelper.callEmergency(context, contact.phoneNumber)
                        })
                    }
                }

                // Affected Zones Section
                item {
                    ModernAffectedZoneCard(
                        onClick = onNavigateToAffectedZones
                    )
                }

                // Safe Zones Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.nearby_safe_zones),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onNavigateToMap) {
                            Text(
                                text = context.getString(R.string.view_map),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                nearestSafeZone?.let { zone ->
                    item {
                        ModernSafeZoneCard(zone = zone)
                    }
                }

                if (safeZones.isEmpty()) {
                    item {
                        EmptyStateCard(
                            text = context.getString(R.string.no_safe_zones_nearby),
                            actionText = context.getString(R.string.view_map),
                            onClick = onNavigateToMap
                        )
                    }
                }
            }
            
            // Draggable Chatbot Button - positioned absolutely in Box
            chatbotPositionX?.let { posX ->
                chatbotPositionY?.let { posY ->
                    DraggableChatbotButton(
                        onClick = onNavigateToChatbot,
                        positionX = posX,
                        positionY = posY,
                        onPositionChange = { x, y ->
                            val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
                            val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
                            val chatbotSizePx = with(density) { chatbotSize.toPx() }
                            val paddingPx = with(density) { padding.toPx() }
                            // Constrain to screen bounds
                            chatbotPositionX = x.coerceIn(paddingPx, screenWidthPx - chatbotSizePx - paddingPx)
                            chatbotPositionY = y.coerceIn(paddingPx, screenHeightPx - chatbotSizePx - paddingPx)
                        },
                        buttonSize = chatbotSize
                    )
                }
            }
        }
    }
}

@Composable
fun SafetyStatusCard(
    location: String,
    status: String,
    onUpdate: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onUpdate)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = context.getString(R.string.tap_to_update_safety_status),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable(onClick = onClick)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun ModernContactCard(
    contact: EmergencyContact,
    onCall: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = contact.phoneNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onCall,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE53935), CircleShape)
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "Call",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ModernAffectedZoneCard(
    onClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = context.getString(R.string.view_affected_zones),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = context.getString(R.string.areas_to_avoid),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "View",
                tint = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ModernSafeZoneCard(zone: SafeZone) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = zone.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = zone.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = context.getString(R.string.status_open),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = context.getString(R.string.capacity_label, zone.currentOccupancy, zone.capacity),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    text: String,
    actionText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            TextButton(onClick = onClick) {
                Text(
                    text = actionText,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DraggableChatbotButton(
    onClick: () -> Unit,
    positionX: Float,
    positionY: Float,
    onPositionChange: (Float, Float) -> Unit,
    buttonSize: androidx.compose.ui.unit.Dp
) {
    var isDragging by remember { mutableStateOf(false) }
    var currentPositionX by remember { mutableStateOf(positionX) }
    var currentPositionY by remember { mutableStateOf(positionY) }
    
    // Update position when prop changes
    LaunchedEffect(positionX, positionY) {
        currentPositionX = positionX
        currentPositionY = positionY
    }
    
    FloatingActionButton(
        onClick = { 
            if (!isDragging) {
                onClick()
            }
        },
        modifier = Modifier
            .size(buttonSize)
            .offset {
                IntOffset(
                    currentPositionX.roundToInt(),
                    currentPositionY.roundToInt()
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { 
                        isDragging = true 
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newX = currentPositionX + dragAmount.x
                        val newY = currentPositionY + dragAmount.y
                        currentPositionX = newX
                        currentPositionY = newY
                        onPositionChange(newX, newY)
                    },
                    onDragEnd = { 
                        isDragging = false 
                    }
                )
            },
        containerColor = MaterialTheme.colorScheme.primary,
        shape = CircleShape
    ) {
        Icon(
            Icons.Default.SmartToy,
            contentDescription = "AI Chatbot",
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.onPrimary
        )
    }
}
