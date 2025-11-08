package com.agam.disastershield

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.agam.disastershield.data.local.DisasterShieldDatabase
import com.agam.disastershield.data.repository.*
import com.agam.disastershield.ui.screen.*
import com.agam.disastershield.ui.theme.DisasterShieldTheme
import com.agam.disastershield.ui.viewmodel.*
import com.agam.disastershield.util.LanguageManager
import com.agam.disastershield.util.LocationHelper
import com.agam.disastershield.util.LocationTracker
import com.agam.disastershield.util.SampleDataInitializer
import com.agam.disastershield.util.SecurityHelper
import com.agam.disastershield.util.ThemeManager
import android.content.res.Configuration
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.ui.Alignment

class MainActivity : ComponentActivity() {
    private lateinit var database: DisasterShieldDatabase
    private lateinit var firestore: FirebaseFirestore
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permission results
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as DisasterShieldApplication
        database = app.database
        firestore = app.firestore
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Initialize sample data for offline functionality
        SampleDataInitializer.initializeSampleData(this, database)

        // Request permissions
        if (!LocationHelper.hasLocationPermission(this)) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.CALL_PHONE
                )
            )
        }

        // Get initial language and set locale before setContent
        val initialLanguage = runBlocking {
            LanguageManager.getCurrentLanguage(this@MainActivity).first()
        }
        
        // Set initial locale with proper country code
        val initialLocale = when (initialLanguage) {
            "hi" -> Locale("hi", "IN")
            "kn" -> Locale("kn", "IN")
            "ml" -> Locale("ml", "IN")
            "ta" -> Locale("ta", "IN")
            "mr" -> Locale("mr", "IN")
            else -> Locale("en", "US")
        }
        Locale.setDefault(initialLocale)
        val config = Configuration(resources.configuration)
        config.setLocale(initialLocale)
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
        
        setContent {
            val context = LocalContext.current
            val darkMode by ThemeManager.getDarkMode(context).collectAsState(initial = false)
            val currentLanguage by LanguageManager.getCurrentLanguage(context).collectAsState(initial = initialLanguage)
            
            // Use key() to force recomposition when language changes
            key(currentLanguage) {
                // Update locale when language changes - with proper country codes
                val newLocale = when (currentLanguage) {
                    "hi" -> Locale("hi", "IN")
                    "kn" -> Locale("kn", "IN")
                    "ml" -> Locale("ml", "IN")
                    "ta" -> Locale("ta", "IN")
                    "mr" -> Locale("mr", "IN")
                    else -> Locale("en", "US")
                }
                Locale.setDefault(newLocale)
                val newConfig = Configuration(context.resources.configuration)
                newConfig.setLocale(newLocale)
                @Suppress("DEPRECATION")
                context.resources.updateConfiguration(newConfig, context.resources.displayMetrics)
                
                DisasterShieldTheme(darkTheme = darkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        DisasterShieldApp(
                            database = database,
                            firestore = firestore,
                            fusedLocationClient = fusedLocationClient,
                            languageKey = currentLanguage
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DisasterShieldApp(
    database: DisasterShieldDatabase,
    firestore: FirebaseFirestore,
    fusedLocationClient: FusedLocationProviderClient,
    languageKey: String = "en"
) {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current

    // Create repositories
    val alertRepository = remember {
        AlertRepository(database.alertDao(), firestore)
    }
    val safeZoneRepository = remember {
        SafeZoneRepository(database.safeZoneDao(), firestore)
    }
    val contactRepository = remember {
        EmergencyContactRepository(database.emergencyContactDao(), firestore)
    }
    val resourceRepository = remember {
        ResourceRepository(database.resourceDao(), firestore)
    }

    // Create ViewModels - using remember with key to ensure they're created once
    val authViewModel = remember(key1 = "auth") {
        AuthViewModel(auth, firestore)
    }

    val dashboardViewModel = remember(key1 = "dashboard") {
        DashboardViewModel(alertRepository, contactRepository, safeZoneRepository, context)
    }

    val adminViewModel = remember(key1 = "admin") {
        AdminViewModel(alertRepository, safeZoneRepository, resourceRepository, firestore, context)
    }

    var currentLocation by remember { mutableStateOf<Location?>(null) }

    LaunchedEffect(Unit) {
        // Get current location
        LocationHelper.getCurrentLocation(context)?.addOnSuccessListener { location ->
            currentLocation = location
            if (location != null) {
                dashboardViewModel.findNearestSafeZone(location.latitude, location.longitude)
            }
        }
        
        // Start location tracking service for periodic updates
        if (LocationHelper.hasLocationPermission(context)) {
            try {
                LocationTracker.startTracking(context)
            } catch (e: Exception) {
                // Handle service start failure
            }
        }
    }

    // Check auth status
    LaunchedEffect(Unit) {
        authViewModel.checkAuthStatus()
    }

    val isLoggedIn = SecurityHelper.isLoggedIn(context)
    val userRole = SecurityHelper.getUserRole(context)

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "dashboard" else "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                viewModel = authViewModel,
                context = context
            )
        }

        composable("dashboard") {
            DashboardScreen(
                onNavigateToAdmin = {
                    navController.navigate("admin")
                },
                onNavigateToContacts = {
                    navController.navigate("contacts")
                },
                onNavigateToMap = {
                    navController.navigate("map")
                },
                onSOSClick = {
                    navController.navigate("sos")
                },
                onNavigateToProfile = {
                    navController.navigate("profile")
                },
                onNavigateToSettings = {
                    navController.navigate("settings")
                },
                onNavigateToReports = {
                    navController.navigate("reports")
                },
                onNavigateToCreateReport = {
                    navController.navigate("create_report")
                },
                onNavigateToAffectedZones = {
                    navController.navigate("affected_zones")
                },
                onNavigateToChatbot = {
                    navController.navigate("chatbot")
                },
                viewModel = dashboardViewModel
            )
        }

        composable("admin") {
            if (userRole == com.agam.disastershield.data.model.UserRole.ADMIN) {
                AdminScreen(
                    viewModel = adminViewModel,
                    onNavigateToVictimTracker = {
                        navController.navigate("victim_tracker")
                    }
                )
            } else {
                // Redirect to dashboard if not admin
                navController.navigate("dashboard") {
                    popUpTo("dashboard") { inclusive = true }
                }
            }
        }

        composable("victim_tracker") {
            if (userRole == com.agam.disastershield.data.model.UserRole.ADMIN) {
                AdminVictimTrackerScreen(
                    onBack = { navController.popBackStack() },
                    victims = emptyList() // TODO: Connect to ViewModel/Firebase
                )
            } else {
                navController.popBackStack()
            }
        }

        composable("contacts") {
            ContactsScreen(
                onBack = { navController.popBackStack() },
                viewModel = dashboardViewModel
            )
        }

        composable("map") {
            MapScreen(
                onBack = { navController.popBackStack() },
                userLat = currentLocation?.latitude,
                userLon = currentLocation?.longitude,
                viewModel = dashboardViewModel
            )
        }

        composable("sos") {
            EnhancedSOSScreen(
                onBack = { navController.popBackStack() },
                viewModel = dashboardViewModel
            )
        }

        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onThemeChange = { /* Theme change handled by ThemeManager and MainActivity */ }
            )
        }

        composable("reports") {
            ReportHistoryScreen(
                onBack = { navController.popBackStack() },
                reports = emptyList() // TODO: Connect to ViewModel
            )
        }
        
        composable("create_report") {
            CreateReportScreen(
                onBack = { navController.popBackStack() },
                onReportSubmitted = {
                    navController.popBackStack()
                },
                viewModel = dashboardViewModel
            )
        }

        composable("affected_zones") {
            AffectedZonesScreen(
                onBack = { navController.popBackStack() },
                affectedZones = emptyList() // TODO: Connect to ViewModel
            )
        }
        
        composable("chatbot") {
            val chatViewModel: com.agam.disastershield.ui.viewmodel.ChatViewModel = viewModel()
            ChatbotScreen(
                onDismiss = { navController.popBackStack() },
                viewModel = chatViewModel
            )
        }
    }
}

