# PowerShell script to detect, install, and configure Java 11+ for Android Gradle builds
# Run this script as Administrator for best results

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Java Setup Script for Android Build" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Function to check if running as Administrator
function Test-Administrator {
    $currentUser = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = New-Object Security.Principal.WindowsPrincipal($currentUser)
    return $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

# Function to get Java version
function Get-JavaVersion {
    try {
        $javaOutput = java -version 2>&1
        $versionLine = $javaOutput | Select-String -Pattern "version"
        if ($versionLine) {
            if ($versionLine -match "version `"(\d+)") {
                return [int]$matches[1]
            }
        }
    } catch {
        return $null
    }
    return $null
}

# Function to find Java installations
function Find-JavaInstallations {
    $javaPaths = @()
    
    # Check common installation paths
    $commonPaths = @(
        "C:\Program Files\Java",
        "C:\Program Files (x86)\Java",
        "$env:ProgramFiles\Java",
        "$env:ProgramFiles(x86)\Java",
        "$env:LOCALAPPDATA\Programs\Android\Android Studio\jbr",
        "$env:LOCALAPPDATA\Programs\Android\Android Studio\jre"
    )
    
    foreach ($basePath in $commonPaths) {
        if (Test-Path $basePath) {
            $javaDirs = Get-ChildItem -Path $basePath -Directory -ErrorAction SilentlyContinue
            foreach ($dir in $javaDirs) {
                $javaExe = Join-Path $dir.FullName "bin\java.exe"
                if (Test-Path $javaExe) {
                    try {
                        $versionOutput = & $javaExe -version 2>&1
                        $versionStr = $versionOutput | Out-String
                        if ($versionStr -match "version `"(\d+)") {
                            $version = [int]$matches[1]
                            if ($version -ge 11) {
                                $javaPaths += @{
                                    Path = $dir.FullName
                                    Version = $version
                                }
                            }
                        }
                    } catch {
                        # Ignore errors
                    }
                }
            }
        }
    }
    
    return $javaPaths
}

# Function to download and install Java
function Install-Java11 {
    Write-Host "Downloading Java 17 (LTS) from Adoptium..." -ForegroundColor Yellow
    
    $javaVersion = "17.0.10+7"
    $javaUrl = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-$javaVersion/OpenJDK17U-jdk_x64_windows_hotspot_17.0.10_7.msi"
    $downloadPath = Join-Path $env:TEMP "OpenJDK17.msi"
    
    try {
        Write-Host "Downloading from: $javaUrl" -ForegroundColor Gray
        Invoke-WebRequest -Uri $javaUrl -OutFile $downloadPath -UseBasicParsing
        
        Write-Host "Installing Java 17..." -ForegroundColor Yellow
        Write-Host "Please follow the installation wizard that will open." -ForegroundColor Yellow
        Write-Host "After installation, run this script again to configure JAVA_HOME." -ForegroundColor Yellow
        
        Start-Process msiexec.exe -ArgumentList "/i `"$downloadPath`" /quiet ADDLOCAL=FeatureMain,FeatureEnvironment,FeatureJarFileRunWith,FeatureJavaHome" -Wait
        
        Write-Host "Java installation completed!" -ForegroundColor Green
        Write-Host "Please restart your terminal and run this script again to set JAVA_HOME." -ForegroundColor Yellow
        
        return $true
    } catch {
        Write-Host "Error downloading/installing Java: $_" -ForegroundColor Red
        Write-Host ""
        Write-Host "Manual installation:" -ForegroundColor Yellow
        Write-Host "1. Download Java 11+ from: https://adoptium.net/" -ForegroundColor Yellow
        Write-Host "2. Install it" -ForegroundColor Yellow
        Write-Host "3. Run this script again" -ForegroundColor Yellow
        return $false
    }
}

# Main script
Write-Host "Step 1: Checking current Java version..." -ForegroundColor Cyan
$currentVersion = Get-JavaVersion

if ($null -ne $currentVersion) {
    Write-Host "Current Java version detected: $currentVersion" -ForegroundColor Green
    if ($currentVersion -ge 11) {
        Write-Host "[OK] Java $currentVersion is compatible!" -ForegroundColor Green
        Write-Host ""
        
        # Check JAVA_HOME
        $javaHome = $env:JAVA_HOME
        if ([string]::IsNullOrEmpty($javaHome)) {
            Write-Host "Step 2: Setting JAVA_HOME..." -ForegroundColor Cyan
            Write-Host "JAVA_HOME is not set. Searching for Java installation..." -ForegroundColor Yellow
            
            $javaInstallations = Find-JavaInstallations
            if ($javaInstallations.Count -gt 0) {
                $selectedJava = $javaInstallations[0]
                Write-Host "Found Java $($selectedJava.Version) at: $($selectedJava.Path)" -ForegroundColor Green
                
                # Set JAVA_HOME for current session
                $env:JAVA_HOME = $selectedJava.Path
                Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
                
                # Try to set permanently (requires admin or user-level)
                try {
                    [System.Environment]::SetEnvironmentVariable("JAVA_HOME", $selectedJava.Path, "User")
                    Write-Host "[OK] JAVA_HOME set permanently in user environment variables" -ForegroundColor Green
                } catch {
                    Write-Host "Could not set JAVA_HOME permanently. Please set it manually:" -ForegroundColor Yellow
                    Write-Host "  Setx JAVA_HOME `"$($selectedJava.Path)`"" -ForegroundColor Yellow
                }
            } else {
                Write-Host "Could not find Java installation path automatically." -ForegroundColor Yellow
                Write-Host "Please set JAVA_HOME manually to your Java installation directory." -ForegroundColor Yellow
            }
        } else {
            Write-Host "JAVA_HOME is already set to: $javaHome" -ForegroundColor Green
        }
        
        Write-Host ""
        Write-Host "Step 3: Verifying Java setup..." -ForegroundColor Cyan
        $verifyVersion = Get-JavaVersion
        if ($null -ne $verifyVersion -and $verifyVersion -ge 11) {
            Write-Host "[OK] Java setup verified successfully!" -ForegroundColor Green
            Write-Host ""
            Write-Host "========================================" -ForegroundColor Cyan
            Write-Host "Java is ready for Android builds!" -ForegroundColor Green
            Write-Host "========================================" -ForegroundColor Cyan
            Write-Host ""
            Write-Host "You can now run: .\gradlew.bat assembleDebug" -ForegroundColor Yellow
            exit 0
        }
    } else {
        Write-Host "[ERROR] Java $currentVersion is too old. Need Java 11 or newer." -ForegroundColor Red
    }
} else {
    Write-Host "No Java installation detected." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Step 2: Searching for Java 11+ installations..." -ForegroundColor Cyan
$javaInstallations = Find-JavaInstallations

if ($javaInstallations.Count -gt 0) {
    Write-Host "Found $($javaInstallations.Count) Java 11+ installation(s):" -ForegroundColor Green
    for ($i = 0; $i -lt $javaInstallations.Count; $i++) {
        Write-Host "  [$($i+1)] Java $($javaInstallations[$i].Version) at $($javaInstallations[$i].Path)" -ForegroundColor Cyan
    }
    
    $selectedJava = $javaInstallations[0]
    Write-Host ""
    Write-Host "Using: Java $($selectedJava.Version) at $($selectedJava.Path)" -ForegroundColor Green
    
    # Set JAVA_HOME
    $env:JAVA_HOME = $selectedJava.Path
    Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
    
    # Try to set permanently
    try {
        [System.Environment]::SetEnvironmentVariable("JAVA_HOME", $selectedJava.Path, "User")
        Write-Host "[OK] JAVA_HOME set permanently" -ForegroundColor Green
    } catch {
        Write-Host "Could not set JAVA_HOME permanently. Please set it manually:" -ForegroundColor Yellow
        Write-Host "  Setx JAVA_HOME `"$($selectedJava.Path)`"" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Java is configured!" -ForegroundColor Green
    Write-Host "Please restart your terminal and run: .\gradlew.bat assembleDebug" -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Cyan
    exit 0
}

Write-Host "No Java 11+ installation found." -ForegroundColor Yellow
Write-Host ""
Write-Host "Step 3: Installing Java 17 (LTS)..." -ForegroundColor Cyan

$isAdmin = Test-Administrator
if (-not $isAdmin) {
    Write-Host "Note: Running without administrator privileges." -ForegroundColor Yellow
    Write-Host "The installer may prompt for elevation." -ForegroundColor Yellow
    Write-Host ""
}

$installResult = Install-Java11

if ($installResult) {
    Write-Host ""
    Write-Host "After Java installation completes:" -ForegroundColor Yellow
    Write-Host "1. Restart your terminal" -ForegroundColor Yellow
    Write-Host "2. Run this script again to configure JAVA_HOME" -ForegroundColor Yellow
    Write-Host "3. Then run: .\gradlew.bat assembleDebug" -ForegroundColor Yellow
} else {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "Manual Installation Required" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please install Java 11 or newer manually:" -ForegroundColor Yellow
    Write-Host "1. Download from: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Yellow
    Write-Host "2. Install Java 17 (LTS)" -ForegroundColor Yellow
    Write-Host "3. Run this script again to configure JAVA_HOME" -ForegroundColor Yellow
    Write-Host ""
}
