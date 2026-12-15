# Local MySQL initialization helper for Windows PowerShell.
# Reads DB_HOST / DB_PORT / DB_USERNAME / DB_PASSWORD from environment variables or ../.env.
# If DB_PASSWORD is still empty, prompts securely so no password is ever hardcoded.

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $projectRoot ".env"

if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#") -and $line.Contains("=")) {
            $idx = $line.IndexOf("=")
            $k = $line.Substring(0, $idx).Trim()
            $v = $line.Substring($idx + 1).Trim().Trim('"').Trim("'")
            if (-not (Get-Item "env:$k" -ErrorAction SilentlyContinue)) {
                Set-Item -Path "env:$k" -Value $v
            }
        }
    }
}

$dbHost = if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }
$dbPort = if ($env:DB_PORT) { $env:DB_PORT } else { "3306" }
$dbUser = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }
$dbPass = $env:DB_PASSWORD

if (-not $dbPass) {
    $sec = Read-Host -AsSecureString "Enter local MySQL password for user '$dbUser'"
    $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    try {
        $dbPass = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
    } finally {
        [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    }
}

$initSql = Join-Path $PSScriptRoot "init.sql"
$dictSql = Join-Path $PSScriptRoot "ecdict.sql"

$env:MYSQL_PWD = $dbPass
try {
    Write-Host "Initializing database on ${dbHost}:${dbPort} as ${dbUser}..."
    Get-Content -Raw -Encoding UTF8 $initSql | mysql -h $dbHost -P $dbPort -u $dbUser --default-character-set=utf8mb4
    if ($LASTEXITCODE -ne 0) { throw "Failed to execute init.sql" }

    Get-Content -Raw -Encoding UTF8 $dictSql | mysql -h $dbHost -P $dbPort -u $dbUser --default-character-set=utf8mb4
    if ($LASTEXITCODE -ne 0) { throw "Failed to execute ecdict.sql" }

    Write-Host "Database 'vocab' and all 5 tables initialized successfully."
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
