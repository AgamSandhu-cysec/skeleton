# Build Instructions

## Prerequisites

The build requires **Java 11 or higher**. Currently, your system has Java 8 installed.

### Option 1: Install Java 11+ (Recommended)

1. Download Java 11 or later from:
   - Oracle JDK: https://www.oracle.com/java/technologies/downloads/
   - OpenJDK: https://adoptium.net/ (Recommended - free)

2. Install Java 11+

3. Set JAVA_HOME environment variable:
   ```powershell
   # For PowerShell (temporary):
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-11"
   
   # Or set permanently via System Properties > Environment Variables
   ```

4. Verify installation:
   ```powershell
   java -version
   ```

### Option 2: Use Android Studio (Easiest)

If you have Android Studio installed:
1. Open Android Studio
2. Go to File > Settings > Build, Execution, Deployment > Build Tools > Gradle
3. Set "Gradle JDK" to Android Studio's bundled JDK (usually jbr-11 or jbr-17)
4. Build the project from Android Studio: Build > Build Bundle(s) / APK(s) > Build APK(s)

### Option 3: Build from Android Studio

1. Open the project in Android Studio
2. Android Studio will automatically use its bundled JDK (Java 11+)
3. Click Build > Build Bundle(s) / APK(s) > Build APK(s)
4. The APK will be generated in `app/build/outputs/apk/debug/`

## Building APK from Command Line

Once Java 11+ is installed and JAVA_HOME is set:

```powershell
# Navigate to project directory
cd C:\Users\usern\Downloads\skeleton

# Build debug APK
.\gradlew.bat assembleDebug

# The APK will be at:
# app\build\outputs\apk\debug\app-debug.apk
```

## Troubleshooting

- **"Java 8 detected"**: Install Java 11+ and set JAVA_HOME
- **"Gradle daemon"**: Stop existing daemons: `.\gradlew.bat --stop`
- **"Build failed"**: Check that Firebase `google-services.json` is in `app/` directory
- **"Maps API key"**: Replace `YOUR_GOOGLE_MAPS_API_KEY` in `AndroidManifest.xml`

## Quick Test Build (Without Maps/Firebase)

If you just want to test the app structure without Firebase/Maps:
1. Comment out Firebase dependencies temporarily
2. The app will still build but some features won't work

