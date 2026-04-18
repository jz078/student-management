param()

$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\jishu_l3w46xx\Documents\New project"
$mysqlBase = "C:\Program Files\MySQL\MySQL Server 9.6"
$mysqladmin = Join-Path $mysqlBase "bin\mysqladmin.exe"
$config = Join-Path $projectRoot "local-mysql\my.ini"

& $mysqladmin "--defaults-file=$config" "--protocol=TCP" "-h" "127.0.0.1" "-P" "3307" "-uroot" "-pRoot@12345!" shutdown
Write-Host "Local MySQL stopped."
