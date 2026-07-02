# run_project.ps1
# Set execution encoding to UTF-8
$OutputEncoding = [System.Text.Encoding]::UTF8

# Ensure directories exist
$dirs = @("lib", "images", "src/com/zeytuun", "build/classes")
foreach ($dir in $dirs) {
    if (!(Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir | Out-Null
        Write-Host "Created directory: $dir" -ForegroundColor Gray
    }
}

# Download MySQL Connector/J if missing
$jarPath = "lib/mysql-connector-java.jar"
if (!(Test-Path $jarPath)) {
    Write-Host "Downloading MySQL Connector/J driver..." -ForegroundColor Yellow
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    try {
        Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.30/mysql-connector-java-8.0.30.jar" -OutFile $jarPath -UseBasicParsing
        Write-Host "Download complete!" -ForegroundColor Green
    } catch {
        Write-Host "Failed to download via Invoke-WebRequest. Trying WebClient..." -ForegroundColor Cyan
        try {
            $webClient = New-Object System.Net.WebClient
            $webClient.DownloadFile("https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.30/mysql-connector-java-8.0.30.jar", $jarPath)
            Write-Host "Download complete via WebClient!" -ForegroundColor Green
        } catch {
            Write-Error "Could not download MySQL Connector. Please check your internet connection."
            exit 1
        }
    }
}

# Find Java compiler and runtime
$jdkBin = "C:\Program Files\Java\jdk1.8.0_162\bin"
if (Test-Path "$jdkBin\javac.exe") {
    $javacPath = "$jdkBin\javac.exe"
    $javaPath = "$jdkBin\java.exe"
    Write-Host "Using JDK from: $jdkBin" -ForegroundColor Cyan
} else {
    $javacPath = "javac"
    $javaPath = "java"
    Write-Host "Using default system Java path" -ForegroundColor Gray
}

# Get list of Java files to compile
$javaFiles = Get-ChildItem -Path "src/com/zeytuun/*.java" | ForEach-Object { $_.FullName }
if ($null -eq $javaFiles -or $javaFiles.Count -eq 0) {
    Write-Host "No source files found to compile. Please create the Java files first." -ForegroundColor Red
    exit 0
}

# Compile source files targeting Java 1.8 compatibility
Write-Host "Compiling Java files..." -ForegroundColor Yellow
& $javacPath -encoding UTF-8 -source 1.8 -target 1.8 -cp "lib/mysql-connector-java.jar" -d "build/classes" $javaFiles
if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed with exit code $LASTEXITCODE" -ForegroundColor Red
    exit $LASTEXITCODE
}
Write-Host "Compilation successful!" -ForegroundColor Green

# Run the project
Write-Host "Launching Zeytuun POS..." -ForegroundColor Yellow
& $javaPath -cp "build/classes;lib/mysql-connector-java.jar" com.zeytuun.Main
