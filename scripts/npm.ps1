$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$nodeRoot = Join-Path $projectRoot '.tools/node-v24.22.3-win-x64'
if (-not (Test-Path -LiteralPath (Join-Path $nodeRoot 'node.exe'))) { throw 'Execute scripts/bootstrap-tools.ps1 primeiro.' }
$previousPath = $env:PATH
$env:PATH = $nodeRoot + [IO.Path]::PathSeparator + $previousPath
try {
    & (Join-Path $nodeRoot 'npm.cmd') --cache (Join-Path $projectRoot '.cache/npm') --prefix (Join-Path $projectRoot 'frontend') @args
    $commandExit = $LASTEXITCODE
} finally { $env:PATH = $previousPath }
exit $commandExit
