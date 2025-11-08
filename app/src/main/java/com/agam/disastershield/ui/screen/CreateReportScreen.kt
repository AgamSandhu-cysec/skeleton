package com.agam.disastershield.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agam.disastershield.R
import com.agam.disastershield.data.model.Report
import com.agam.disastershield.data.model.ReportCategory
import com.agam.disastershield.util.LocationHelper
import com.agam.disastershield.util.SecurityHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    onBack: () -> Unit,
    onReportSubmitted: () -> Unit,
    viewModel: com.agam.disastershield.ui.viewmodel.DashboardViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("") }
    var needs by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ReportCategory?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<android.location.Location?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    
    // Get current location
    LaunchedEffect(Unit) {
        LocationHelper.getCurrentLocation(context)?.addOnSuccessListener { location ->
            currentLocation = location
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Report") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Emergency Type Selection
            OutlinedTextField(
                value = selectedCategory?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Emergency Type *") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showCategoryDialog = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select")
                    }
                }
            )
            
            // Condition
            OutlinedTextField(
                value = condition,
                onValueChange = { condition = it },
                label = { Text("Your Condition *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Describe your current condition...") }
            )
            
            // Needs
            OutlinedTextField(
                value = needs,
                onValueChange = { needs = it },
                label = { Text("What You Need *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("e.g., Medicine, Food, Water, Shelter...") }
            )
            
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Brief summary of the situation") }
            )
            
            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Additional Details") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
                placeholder = { Text("Provide more details about the situation...") }
            )
            
            Spacer(Modifier.height(16.dp))
            
            // Submit Button
            Button(
                onClick = {
                    if (selectedCategory != null && condition.isNotBlank() && needs.isNotBlank()) {
                        isSubmitting = true
                        coroutineScope.launch {
                            val userId = SecurityHelper.getUserId(context) ?: ""
                            val report = Report(
                                id = System.currentTimeMillis().toString(),
                                userId = userId,
                                title = title.ifBlank { "Emergency Report" },
                                description = description,
                                category = selectedCategory!!,
                                condition = condition,
                                needs = needs,
                                latitude = currentLocation?.latitude,
                                longitude = currentLocation?.longitude,
                                location = currentLocation?.let { "${it.latitude}, ${it.longitude}" },
                                timestamp = System.currentTimeMillis(),
                                status = com.agam.disastershield.data.model.ReportStatus.PENDING,
                                synced = false
                            )
                            
                            // Save report to database
                            try {
                                val app = context.applicationContext as? com.agam.disastershield.DisasterShieldApplication
                                app?.database?.reportDao()?.insertReport(
                                    com.agam.disastershield.data.local.entity.ReportEntity(
                                        id = report.id,
                                        userId = report.userId,
                                        title = report.title,
                                        description = report.description,
                                        category = report.category,
                                        condition = report.condition,
                                        needs = report.needs,
                                        location = report.location,
                                        latitude = report.latitude,
                                        longitude = report.longitude,
                                        timestamp = report.timestamp,
                                        status = report.status,
                                        synced = report.synced,
                                        attachments = "[]" // Empty JSON array for now
                                    )
                                )
                                
                                // TODO: Sync to Firebase
                                
                                isSubmitting = false
                                onReportSubmitted()
                            } catch (e: Exception) {
                                e.printStackTrace()
                                isSubmitting = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting && selectedCategory != null && condition.isNotBlank() && needs.isNotBlank()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text("Submit Report")
            }
        }
    }
    
    // Category Selection Dialog
    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Select Emergency Type") },
            text = {
                Column {
                    ReportCategory.values().forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = category
                                    showCategoryDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = category.name.replace("_", " ").lowercase().capitalize(),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

