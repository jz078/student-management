param()

$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\jishu_l3w46xx\Documents\New project"
$mysqlBase = "C:\Program Files\MySQL\MySQL Server 9.6"
$mysqld = Join-Path $mysqlBase "bin\mysqld.exe"
$mysql = Join-Path $mysqlBase "bin\mysql.exe"
$config = Join-Path $projectRoot "local-mysql\my.ini"
$dataDir = Join-Path $projectRoot "local-mysql\data"
$logsDir = Join-Path $projectRoot "local-mysql"
$serverWindowTitle = "StudentManagementLocalMySQL"
$rootPassword = "Root@12345!"
$appPassword = "StudentApp@123"

New-Item -ItemType Directory -Force -Path $dataDir | Out-Null
New-Item -ItemType Directory -Force -Path $logsDir | Out-Null

$initializedMarker = Join-Path $dataDir "mysql"
if (-not (Test-Path $initializedMarker)) {
    & $mysqld "--defaults-file=$config" "--initialize-insecure" "--console"
}

$tcpReady = $false
for ($i = 0; $i -lt 2; $i++) {
    try {
        & $mysql "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-e" "SELECT 1;" 2>$null | Out-Null
        $tcpReady = $true
        break
    } catch {
    }
}

if (-not $tcpReady) {
    $command = "`$Host.UI.RawUI.WindowTitle = '$serverWindowTitle'; & '$mysqld' '--defaults-file=$config' '--console'"
    Start-Process -FilePath "powershell.exe" -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $command | Out-Null
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 2
        try {
            & $mysql "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-e" "SELECT 1;" 2>$null | Out-Null
            $tcpReady = $true
            break
        } catch {
        }
    }
}

if (-not $tcpReady) {
    throw "Local MySQL did not start on port 3307."
}

try {
    & $mysql "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-e" "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';" 2>$null
} catch {
}

& $mysql "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-p$rootPassword" "-e" "CREATE DATABASE IF NOT EXISTS student_management_system; CREATE USER IF NOT EXISTS 'student_app'@'localhost' IDENTIFIED BY '$appPassword'; CREATE USER IF NOT EXISTS 'student_app'@'127.0.0.1' IDENTIFIED BY '$appPassword'; GRANT ALL PRIVILEGES ON student_management_system.* TO 'student_app'@'localhost'; GRANT ALL PRIVILEGES ON student_management_system.* TO 'student_app'@'127.0.0.1'; FLUSH PRIVILEGES;"

Write-Host "Local MySQL is ready on port 3307."
Write-Host "Root user: root"
Write-Host "Root password: $rootPassword"
Write-Host "App user: student_app"
Write-Host "App password: $appPassword"
