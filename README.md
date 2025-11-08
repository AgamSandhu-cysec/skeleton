# Disaster Shield - Android Disaster Management App

A comprehensive disaster management Android application built with Kotlin and Jetpack Compose.

## Features

### User Dashboard
- **Real-time Alerts**: View critical disaster alerts with severity levels
- **Emergency Contacts**: Manage and access emergency contacts quickly
- **Nearby Safe Zones**: Display safe zones and shelters on an interactive map
- **SOS Button**: One-tap emergency alert that sends location via SMS and Firebase

### Admin Panel
- **Push Alerts**: Send real-time alerts to all users
- **Manage Safe Zones**: Add, update, and manage safe zone locations
- **Resource Management**: Track and manage disaster relief resources

### Location Services
- GPS tracking of user location
- Interactive map showing nearest shelters
- Distance calculation to safe zones

### Offline Mode
- Room Database for local data storage
- Automatic sync when network is restored
- Critical information available offline

### Security
- Role-based access control (User/Admin)
- Biometric authentication for admin access
- Encrypted local data storage using Android Security Crypto

## Technical Specifications

- **Package Name**: `com.agam.disastershield`
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 29 (Android 10)
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with Repository pattern
- **Database**: Room Database
- **Backend**: Firebase (Firestore, Authentication, Cloud Messaging)
- **Maps**: Google Maps API

## Setup Instructions

### Prerequisites
1. Android Studio Arctic Fox or later
2. Android SDK with API level 29
3. Google Maps API key
4. Firebase project

### Configuration Steps

1. **Firebase Setup**:
   - Create a Firebase project at https://console.firebase.google.com
   - Add Android app with package name: `com.agam.disastershield`
   - Download `google-services.json` and place it in the `app/` directory
   - Enable Firebase Authentication (Email/Password)
   - Enable Cloud Firestore
   - Enable Cloud Messaging

2. **Google Maps API Key**:
   - Get API key from Google Cloud Console
   - Enable Maps SDK for Android
   - Replace `YOUR_GOOGLE_MAPS_API_KEY` in `AndroidManifest.xml`

3. **Build the Project**:
   ```bash
   ./gradlew build
   ```

4. **Run the App**:
   - Connect an Android device or emulator (API 26-29)
   - Run the app from Android Studio

## Project Structure

```
app/src/main/java/com/agam/disastershield/
├── data/
│   ├── local/
│   │   ├── entity/          # Room entities
│   │   ├── dao/             # Data Access Objects
│   │   ├── mapper/          # Entity-Model mappers
│   │   └── Database.kt      # Room database
│   ├── model/               # Data models
│   └── repository/          # Repository implementations
├── ui/
│   ├── screen/              # Compose screens
│   ├── theme/               # App theme and colors
│   └── viewmodel/           # ViewModels
├── util/                    # Utility classes
├── DisasterShieldApplication.kt
└── MainActivity.kt
```

## Permissions

The app requires the following permissions:
- `INTERNET` - Network access
- `ACCESS_FINE_LOCATION` - GPS location
- `ACCESS_COARSE_LOCATION` - Network location
- `SEND_SMS` - Emergency SMS alerts
- `CALL_PHONE` - Emergency calls
- `USE_BIOMETRIC` - Biometric authentication

## Firebase Collections Structure

### Users Collection
```
users/{userId}
  - email: string
  - name: string
  - role: "USER" | "ADMIN"
  - phoneNumber: string (optional)
```

### Alerts Collection
```
alerts/{alertId}
  - title: string
  - message: string
  - severity: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL"
  - timestamp: number
  - location: string (optional)
  - latitude: number (optional)
  - longitude: number (optional)
```

### Safe Zones Collection
```
safe_zones/{zoneId}
  - name: string
  - address: string
  - latitude: number
  - longitude: number
  - capacity: number
  - currentOccupancy: number
  - facilities: array<string>
  - contactNumber: string (optional)
```

### Resources Collection
```
resources/{resourceId}
  - name: string
  - type: "FOOD" | "WATER" | "MEDICAL" | "SHELTER" | "TRANSPORTATION" | "OTHER"
  - quantity: number
  - location: string
  - latitude: number
  - longitude: number
  - contactNumber: string (optional)
```

## Usage

### For Users
1. Register/Login with email and password
2. Add emergency contacts
3. View real-time alerts on dashboard
4. Use SOS button in emergencies
5. View nearby safe zones on map

### For Admins
1. Login with admin credentials
2. Access Admin Panel from dashboard
3. Push alerts to all users
4. Manage safe zones and resources

## Notes

- The app is designed for Android 10 (API 29) compatibility
- All features work offline with local Room database
- Data syncs automatically when network is available
- Biometric login is available for admin users
- Location services require user permission

## License

This project is created for disaster management purposes.

