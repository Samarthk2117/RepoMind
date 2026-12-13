$ErrorActionPreference = "Stop"
$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path -LiteralPath $envFile)) {
    throw "Create backend/.env from backend/.env.example and fill in the required values first."
}

Get-Content -LiteralPath $envFile | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith("#")) {
        $pair = $line -split "=", 2
        if ($pair.Length -eq 2) {
            [Environment]::SetEnvironmentVariable($pair[0].Trim(), $pair[1].Trim(), "Process")
        }
    }
}

# Avoid sending the unsupported legacy Windows timezone alias "Asia/Calcutta" to PostgreSQL.
$javaToolOptions = @($env:JAVA_TOOL_OPTIONS, "-Duser.timezone=UTC") |
    Where-Object { $_ -and -not [string]::IsNullOrWhiteSpace($_) }
$env:JAVA_TOOL_OPTIONS = $javaToolOptions -join " "

Push-Location $PSScriptRoot
try {
    & .\mvnw.cmd spring-boot:run
    $mavenExitCode = $LASTEXITCODE
}
finally {
    Pop-Location
}
exit $mavenExitCode
