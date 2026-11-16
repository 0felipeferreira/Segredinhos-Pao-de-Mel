param([ValidateSet('start','stop','status')] [string]$Action = 'start')
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$projectRoot = Split-Path -Parent $PSScriptRoot
$localRoot = Join-Path $projectRoot '.local'
$postgresRoot = Join-Path $projectRoot '.tools/postgres-18.6'
$dataRoot = Join-Path $localRoot 'postgres'
$pgCtl = Join-Path $postgresRoot 'bin/pg_ctl.exe'
New-Item -ItemType Directory -Force -Path $localRoot | Out-Null

function Assert-Exit($Operation) {
    if ($LASTEXITCODE -ne 0) { throw ($Operation + ' falhou. Consulte .local/postgres.log sem compartilhar credenciais.') }
}

if ($Action -ne 'start') {
    if (-not (Test-Path -LiteralPath $pgCtl)) { throw 'PostgreSQL local ainda nao foi preparado.' }
    if ($Action -eq 'stop') { & $pgCtl -D $dataRoot -m fast -w stop }
    else { & $pgCtl -D $dataRoot status }
    exit $LASTEXITCODE
}

if (-not (Test-Path -LiteralPath $pgCtl)) {
    $downloadRoot = Join-Path $projectRoot '.cache/downloads/postgres'
    New-Item -ItemType Directory -Force -Path $downloadRoot, $postgresRoot | Out-Null
    $url = 'https://repo.maven.apache.org/maven2/io/zonky/test/postgres/embedded-postgres-binaries-windows-amd64/18.6.0/embedded-postgres-binaries-windows-amd64-18.6.0.jar'
    $zipPath = Join-Path $downloadRoot 'binaries.zip'
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zipPath
    $expectedHash = (Invoke-WebRequest -UseBasicParsing -Uri ($url + '.sha256')).Content
    if ($expectedHash -is [byte[]]) { $expectedHash = [Text.Encoding]::UTF8.GetString($expectedHash) }
    if ((Get-FileHash -LiteralPath $zipPath -Algorithm SHA256).Hash -ine ($expectedHash.Trim() -split '\s+')[0]) { throw 'Checksum do PostgreSQL invalido.' }
    Expand-Archive -LiteralPath $zipPath -DestinationPath $downloadRoot -Force
    & tar.exe -xJf (Join-Path $downloadRoot 'postgres-windows-x86_64.txz') -C $postgresRoot
    Assert-Exit 'Extracao'
}

$isNew = -not (Test-Path -LiteralPath (Join-Path $dataRoot 'PG_VERSION'))
$adminSecret = Join-Path $localRoot 'postgres-admin.pw'
$configuration = Join-Path $localRoot 'database.properties'
if ($isNew) {
    $random = [Security.Cryptography.RandomNumberGenerator]::Create()
    $bytes = New-Object byte[] 32
    $random.GetBytes($bytes)
    $adminPassword = ([BitConverter]::ToString($bytes)).Replace('-', '').ToLowerInvariant()
    $random.Dispose()
    [IO.File]::WriteAllText($adminSecret, $adminPassword, [Text.Encoding]::ASCII)
    & (Join-Path $postgresRoot 'bin/initdb.exe') -D $dataRoot --username=segredinhos_local_admin "--pwfile=$adminSecret" --auth-host=scram-sha-256 --auth-local=scram-sha-256 --encoding=UTF8 --locale=C
    Assert-Exit 'Inicializacao'
}

& $pgCtl -D $dataRoot status *> $null
if ($LASTEXITCODE -ne 0) {
    & $pgCtl -D $dataRoot -l (Join-Path $localRoot 'postgres.log') -o '-h 127.0.0.1 -p 55432 -c timezone=America/Araguaina' -w start
    Assert-Exit 'Inicializacao do processo'
}

if (-not (Test-Path -LiteralPath $configuration)) {
    $driverJar = Get-ChildItem -Path (Join-Path $projectRoot '.cache/m2/org/postgresql/postgresql') -Recurse -Filter 'postgresql-*.jar' |
        Where-Object { $_.Name -notmatch 'sources|javadoc' } | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $driverJar) { throw 'Execute scripts/maven.ps1 package antes de preparar o banco local.' }
    & java "-Djava.io.tmpdir=$projectRoot/.cache/tmp" --class-path $driverJar.FullName (Join-Path $PSScriptRoot 'DatabaseSetup.java') $projectRoot
    Assert-Exit 'Criacao dos papeis e banco'
}
if (-not (Test-Path -LiteralPath $configuration)) { throw 'Configuracao local incompleta. Nao apague o banco: consulte o responsavel para concluir a configuracao.' }
Write-Host 'PostgreSQL local ativo em 127.0.0.1:55432. Configuracao privada em .local/; nenhum PIN foi criado.'
