param()

$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\jishu_l3w46xx\Documents\New project"

& (Join-Path $projectRoot "scripts\init-local-mysql.ps1")
Set-Location $projectRoot

$port = 8080
try {
    $busy = Get-NetTCPConnection -LocalPort 8080 -ErrorAction Stop
    if ($busy) {
        $port = 8081
    }
} catch {
}

Write-Host "Starting Student Management System on http://localhost:$port"
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=$port"
