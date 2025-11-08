# Java Setup Guide for Android Build

This project requires **Java 11 or newer** to build. The system currently has Java 8, which is too old.

## Quick Fix

Run the automated setup script:

```powershell
.\setup-java.ps1
```

This script will:
1. ✅ Check your current Java version
2. ✅ Search for existing Java 11+ installations
3. ✅ Download and install Java 17 (LTS) if needed
4. ✅ Configure JAVA_HOME automatically

## Manual Setup (Alternative)

If the script doesn't work, follow these steps:

### Step 1: Download Java 17
- Visit: https://adoptium.net/temurin/releases/?version=17
- Download: **OpenJDK 17 (LTS)** for Windows x64
- Choose: **.msi installer** (easiest)

### Step 2: Install Java
- Run the downloaded .msi file
- Follow the installation wizard
- Make sure "Set JAVA_HOME variable" is checked during installation

### Step 3: Verify Installation
Open a new PowerShell terminal and run:
```powershell
java -version
```

You should see something like:
```
openjdk version "17.0.x"
```

### Step 4: Set JAVA_HOME (if not set automatically)
```powershell
# Find your Java installation (usually in C:\Program Files\Java\jdk-17.x.x)
# Then set JAVA_HOME:
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-17.0.10", "User")
```

### Step 5: Restart Terminal
Close and reopen your terminal, then try building:
```powershell
.\gradlew.bat assembleDebug
```

## Using Android Studio (Easiest Option)

If you have Android Studio installed:
1. Open Android Studio
2. Open this project
3. Build → Build Bundle(s) / APK(s) → Build APK(s)

Android Studio includes its own JDK, so no manual setup needed!

## Troubleshooting

**Problem**: Script says "No Java 11+ found" but you just installed it
- **Solution**: Restart your terminal and run the script again

**Problem**: JAVA_HOME not set
- **Solution**: Run the setup script again, or set it manually (see Step 4 above)

**Problem**: Build still fails with Java 8 error
- **Solution**: Make sure you restarted your terminal after setting JAVA_HOME

## Need Help?

If you continue to have issues:
1. Check Java version: `java -version`
2. Check JAVA_HOME: `echo $env:JAVA_HOME` (PowerShell) or `echo %JAVA_HOME%` (CMD)
3. Make sure JAVA_HOME points to a Java 11+ installation

