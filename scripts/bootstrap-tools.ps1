param()
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$projectRoot = Split-Path -Parent $PSScriptRoot
$toolRoot = Join-Path $projectRoot '.tools'
$downloadRoot = Join-Path $projectRoot '.cache/downloads'
New-Item -ItemType Directory -Force -Path $toolRoot, $downloadRoot | Out-Null

function Install-VerifiedArchive($Name, $Url, $HashUrl, $Algorithm, $ExpectedEntry) {
    if (Test-Path -LiteralPath (Join-Path $toolRoot $ExpectedEntry)) { return }
    $archivePath = Join-Path $downloadRoot ($Name + '.zip')
    Invoke-WebRequest -UseBasicParsing -Uri $Url -OutFile $archivePath
    $hashText = (Invoke-WebRequest -UseBasicParsing -Uri $HashUrl).Content
    if ($hashText -is [byte[]]) { $hashText = [Text.Encoding]::UTF8.GetString($hashText) }
    $actualHash = (Get-FileHash -LiteralPath $archivePath -Algorithm $Algorithm).Hash
    $valid = $false
    foreach ($hashLine in ($hashText -split "`n")) {
        $tokens = $hashLine.Trim() -split '\s+'
        if ($tokens[0] -ieq $actualHash) { $valid = $true }
    }
    if (-not $valid) { throw ('Checksum invalido: ' + $Name) }
    Expand-Archive -LiteralPath $archivePath -DestinationPath $toolRoot -Force
    if (-not (Test-Path -LiteralPath (Join-Path $toolRoot $ExpectedEntry))) { throw ('Arquivo esperado ausente: ' + $Name) }
    Write-Host ($Name + ' preparado somente em .tools/')
}

$mavenVersion = '3.9.16'
$mavenUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVersion/apache-maven-$mavenVersion-bin.zip"
Install-VerifiedArchive 'maven' $mavenUrl ($mavenUrl + '.sha512') 'SHA512' "apache-maven-$mavenVersion/bin/mvn.cmd"
$nodeVersion = '24.22.3'
$nodeBase = "https://nodejs.org/dist/v$nodeVersion"
Install-VerifiedArchive 'node' "$nodeBase/node-v$nodeVersion-win-x64.zip" "$nodeBase/SHASUMS256.txt" 'SHA256' "node-v$nodeVersion-win-x64/node.exe"
