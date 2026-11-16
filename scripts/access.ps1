param([Parameter(Mandatory = $true)] [ValidateSet('initialize','reset')] [string]$Action)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$jarPath = Join-Path $projectRoot 'backend/target/segredinhos-backend-0.3.0-SNAPSHOT.jar'
if (-not (Test-Path -LiteralPath $jarPath)) { throw 'Execute scripts/maven.ps1 package antes de administrar o acesso.' }
Push-Location $projectRoot
try {
    & java -jar $jarPath "--access-admin=$Action"
    $commandExit = $LASTEXITCODE
} finally { Pop-Location }
exit $commandExit
