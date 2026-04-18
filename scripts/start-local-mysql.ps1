param()

$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\jishu_l3w46xx\Documents\New project"
$mysqlBase = "C:\Program Files\MySQL\MySQL Server 9.6"
$mysqld = Join-Path $mysqlBase "bin\mysqld.exe"
$config = Join-Path $projectRoot "local-mysql\my.ini"
$serverWindowTitle = "StudentManagementLocalMySQL"

$tcpReady = $false
try {
    & (Join-Path $mysqlBase "bin\mysql.exe") "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-pRoot@12345!" "-e" "SELECT 1;" 2>$null | Out-Null
    $tcpReady = $true
} catch {
}

if ($tcpReady) {
    Write-Host "Local MySQL is already running."
    exit 0
}

if (-not (Test-Path (Join-Path $projectRoot "local-mysql\data\mysql"))) {
    throw "Local MySQL is not initialized yet. Run scripts\\init-local-mysql.ps1 first."
}

$command = "`$Host.UI.RawUI.WindowTitle = '$serverWindowTitle'; & '$mysqld' '--defaults-file=$config' '--console'"
Start-Process -FilePath "powershell.exe" -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $command | Out-Null
Start-Sleep -Seconds 10
Write-Host "Local MySQL started on port 3307."
