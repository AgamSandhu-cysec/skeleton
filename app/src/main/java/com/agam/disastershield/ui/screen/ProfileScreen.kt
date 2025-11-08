package com.agam.disastershield.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.agam.disastershield.R
import com.agam.disastershield.data.model.UserRole
import com.agam.disastershield.util.SecurityHelper
import com.agam.disastershield.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = SecurityHelper.getUserId(context)
    val userRole = SecurityHelper.getUserRole(context)
    val coroutineScope = rememberCoroutineScope()
    
    var showEditDialog by remember { mutableStateOf(false) }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    var editedName by remember { mutableStateOf("") }
    var editedPhone by remember { mutableStateOf("") }
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { profileImageUri = it }
    }
    
    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Image saved to profileImageUri
        }
    }
    
    // Initialize with current user data
    LaunchedEffect(currentUser) {
        editedName = currentUser?.name ?: ""
        editedPhone = currentUser?.phoneNumber ?: ""
        // Load profile image URI if exists
        currentUser?.profileImageUri?.let {
            try {
                profileImageUri = android.net.Uri.parse(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(context.getString(R.string.profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = context.getString(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Picture with upload option
            Box {
                Surface(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .clickable {
                            // Show options: Camera or Gallery
                            showEditDialog = true
                        },
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    val imageUri = profileImageUri ?: currentUser?.profileImageUri?.let { 
                        try { android.net.Uri.parse(it) } catch (e: Exception) { null }
                    }
                    if (imageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(context)
                                    .data(imageUri)
                                    .build()
                            ),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                // Edit icon overlay
                FloatingActionButton(
                    onClick = {
                        // Show image picker options
                        showEditDialog = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Change Photo", modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // User Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoRow(
                        label = context.getString(R.string.name),
                        value = currentUser?.name ?: context.getString(R.string.not_available)
                    )
                    Divider()
                    InfoRow(
                        label = context.getString(R.string.email),
                        value = currentUser?.email ?: SecurityHelper.getUserId(context) ?: context.getString(R.string.not_available)
                    )
                    Divider()
                    InfoRow(
                        label = context.getString(R.string.role),
                        value = userRole?.toString() ?: "USER"
                    )
                    currentUser?.phoneNumber?.let { phone ->
                        Divider()
                        InfoRow(
                            label = context.getString(R.string.phone),
                            value = phone
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Action Buttons
            Button(
                onClick = {
                    editedName = currentUser?.name ?: ""
                    editedPhone = currentUser?.phoneNumber ?: ""
                    showEditDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(context.getString(R.string.edit_profile))
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    authViewModel.logout(context)
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(context.getString(R.string.logout))
            }
        }
    }
    
    // Edit Profile Dialog
    if (showEditDialog) {
        var showImageOptions by remember { mutableStateOf(false) }
        
        if (showImageOptions) {
            // Image source selection dialog
            AlertDialog(
                onDismissRequest = { showImageOptions = false },
                title = { Text(context.getString(R.string.select_image_source)) },
                text = {
                    Column {
                        TextButton(onClick = {
                            // Open camera
                            val uri = android.content.ContentValues().apply {
                                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, "profile_${System.currentTimeMillis()}.jpg")
                            }.let { values ->
                                context.contentResolver.insert(
                                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                    values
                                )
                            }
                            uri?.let {
                                profileImageUri = it
                                cameraLauncher.launch(it)
                            }
                            showImageOptions = false
                        }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(context.getString(R.string.camera))
                        }
                        TextButton(onClick = {
                            imagePickerLauncher.launch("image/*")
                            showImageOptions = false
                        }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(context.getString(R.string.gallery))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showImageOptions = false }) {
                        Text(context.getString(R.string.cancel))
                    }
                }
            )
        } else {
            // Edit profile dialog
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text(context.getString(R.string.edit_profile)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text(context.getString(R.string.name)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editedPhone,
                            onValueChange = { editedPhone = it },
                            label = { Text(context.getString(R.string.phone)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { showImageOptions = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(context.getString(R.string.change_profile_picture))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        coroutineScope.launch {
                            authViewModel.updateProfile(editedName, editedPhone, profileImageUri)
                            showEditDialog = false
                        }
                    }) {
                        Text(context.getString(R.string.save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text(context.getString(R.string.cancel))
                    }
                }
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
