$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$mavenPath = Join-Path $projectRoot '.tools/apache-maven-3.9.16/bin/mvn.cmd'
if (-not (Test-Path -LiteralPath $mavenPath)) { throw 'Execute scripts/bootstrap-tools.ps1 primeiro.' }
$cacheRoot = Join-Path $projectRoot '.cache'
New-Item -ItemType Directory -Force -Path (Join-Path $cacheRoot 'tmp') | Out-Null
$previousMavenOpts = $env:MAVEN_OPTS
$env:MAVEN_OPTS = ($previousMavenOpts + ' "-Djava.io.tmpdir=' + (Join-Path $cacheRoot 'tmp') + '"')
try {
    & $mavenPath --batch-mode --no-transfer-progress "-Dmaven.repo.local=$cacheRoot/m2" -f (Join-Path $projectRoot 'backend/pom.xml') @args
    $commandExit = $LASTEXITCODE
} finally { $env:MAVEN_OPTS = $previousMavenOpts }
exit $commandExit
