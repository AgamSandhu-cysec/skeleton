# API Setup Required for Full Functionality

## Current Status
The app is **fully functional offline** with sample data. All core features work without any API setup:
- ✅ SOS button with phone calls and SMS
- ✅ Location tracking (saved locally)
- ✅ Emergency contacts management
- ✅ Safe zones display
- ✅ Alerts display
- ✅ Admin panel
- ✅ All UI screens

## APIs Needed for Cloud Features

### 1. Firebase Setup (Optional but Recommended)

**What it enables:**
- Real-time alert broadcasting
- Cloud sync of location data
- Multi-device data synchronization
- Push notifications

**Setup Steps:**

1. **Create Firebase Project:**
   - Go to https://console.firebase.google.com/
   - Create a new project
   - Enable Firestore Database
   - Enable Firebase Authentication (Email/Password)

2. **Add google-services.json:**
   - Download `google-services.json` from Firebase Console
   - Place it in `app/` directory (same level as `build.gradle.kts`)
   - The file should contain your Firebase project configuration

3. **Firestore Collections Structure:**
   ```
   alerts/
     - {alertId}
       - title: string
       - message: string
       - severity: string (LOW, MEDIUM, HIGH, CRITICAL)
       - timestamp: number
       - latitude: number (optional)
       - longitude: number (optional)
       - location: string (optional)
   
   location_updates/
     - {updateId}
       - userId: string
       - latitude: number
       - longitude: number
       - accuracy: number
       - timestamp: number
       - batteryLevel: number (optional)
       - alertType: string (NORMAL, SOS, PERIODIC_UPDATE)
   
   sos_alerts/
     - {alertId}
       - userId: string
       - timestamp: number
       - latitude: number
       - longitude: number
       - accuracy: number
       - batteryLevel: number
       - message: string
       - status: string (ACTIVE, RESOLVED)
   
   users/
     - {userId}
       - email: string
       - name: string
       - role: string (USER, ADMIN)
       - phoneNumber: string (optional)
   
   activity_logs/
     - {logId}
       - userId: string
       - activityType: string
       - description: string
       - timestamp: number
       - metadata: object (optional)
   ```

4. **Firestore Security Rules:**
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       // Alerts - readable by all, writable by admins
       match /alerts/{alertId} {
         allow read: if true;
         allow write: if request.auth != null && 
                         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
       }
       
       // Location updates - users can write their own, admins can read all
       match /location_updates/{updateId} {
         allow read: if request.auth != null && 
                        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
         allow write: if request.auth != null && 
                         request.resource.data.userId == request.auth.uid;
       }
       
       // SOS alerts - users can write, admins can read
       match /sos_alerts/{alertId} {
         allow read: if request.auth != null && 
                        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
         allow write: if request.auth != null && 
                         request.resource.data.userId == request.auth.uid;
       }
       
       // Users - read own, write own
       match /users/{userId} {
         allow read: if request.auth != null && request.auth.uid == userId;
         allow write: if request.auth != null && request.auth.uid == userId;
       }
       
       // Activity logs - admins can read all, users can write their own
       match /activity_logs/{logId} {
         allow read: if request.auth != null && 
                        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
         allow write: if request.auth != null && 
                         request.resource.data.userId == request.auth.uid;
       }
     }
   }
   ```

### 2. Google Maps API (Optional)

**What it enables:**
- Interactive maps in MapScreen
- Victim tracker map in Admin Panel

**Setup Steps:**

1. **Get API Key:**
   - Go to https://console.cloud.google.com/
   - Create a project or select existing
   - Enable "Maps SDK for Android"
   - Create API key

2. **Add to AndroidManifest.xml:**
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_GOOGLE_MAPS_API_KEY" />
   ```
   Replace `YOUR_GOOGLE_MAPS_API_KEY` in `app/src/main/AndroidManifest.xml`

3. **Restrict API Key (Recommended):**
   - Restrict by Android app package name: `com.agam.disastershield`
   - Restrict by SHA-1 certificate fingerprint

### 3. Firebase Cloud Messaging (FCM) - Optional

**What it enables:**
- Push notifications for alerts
- Real-time alert delivery

**Setup Steps:**

1. **Enable FCM in Firebase Console:**
   - Go to Firebase Console > Project Settings > Cloud Messaging
   - Enable Cloud Messaging API

2. **Add Server Key:**
   - The app will automatically register FCM tokens
   - You'll need a backend server to send notifications
   - Or use Firebase Functions to send notifications

## Without APIs - What Still Works

✅ **Fully Functional:**
- SOS button (calls, SMS, vibration, sound)
- Location tracking (saved locally)
- Emergency contacts (stored locally)
- Safe zones (stored locally)
- Alerts (stored locally)
- Admin panel (all features)
- All UI screens
- Offline mode

❌ **Requires APIs:**
- Cloud sync between devices
- Real-time alert broadcasting
- Push notifications
- Multi-user victim tracking
- Cloud backup

## Testing Without APIs

The app works perfectly without any API setup:
1. Install the APK
2. Login with: `admin` / `admin`
3. All features work with local data
4. Sample data is automatically loaded on first launch

## Next Steps

1. **For offline testing:** No setup needed - just install and use!
2. **For cloud features:** Follow Firebase setup steps above
3. **For maps:** Add Google Maps API key to AndroidManifest.xml

