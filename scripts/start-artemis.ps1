param([switch]$SetupOnly)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

# Keep the local installation and broker data outside version control.
$projectRoot = Split-Path -Parent $PSScriptRoot
$toolsPath = Join-Path $projectRoot '.tools'
$version = '2.57.0'
$distributionPath = Join-Path $toolsPath "apache-artemis-$version"
$distributionCommand = Join-Path $distributionPath 'bin\artemis.cmd'
$brokerPath = Join-Path $toolsPath 'broker'
$brokerCommand = Join-Path $brokerPath 'bin\artemis.cmd'

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw 'Java fehlt im PATH. Bitte Java 26 installieren und das Terminal neu starten.'
}

if (-not (Test-Path -LiteralPath $distributionCommand)) {
    New-Item -ItemType Directory -Path $toolsPath -Force | Out-Null
    $archivePath = Join-Path $toolsPath "apache-artemis-$version-bin.zip"
    $downloadUrl = "https://archive.apache.org/dist/artemis/artemis/$version/apache-artemis-$version-bin.zip"
    Write-Host "Lade Apache Artemis $version herunter ..."
    Invoke-WebRequest -UseBasicParsing -Uri $downloadUrl -OutFile $archivePath
    $checksumText = (Invoke-WebRequest -UseBasicParsing -Uri "$downloadUrl.sha512").Content
    $expectedHash = [regex]::Match([string]$checksumText, '(?i)\b[0-9a-f]{128}\b').Value
    $actualHash = (Get-FileHash -LiteralPath $archivePath -Algorithm SHA512).Hash
    if (-not $expectedHash -or $actualHash -ne $expectedHash) {
        throw 'Die SHA-512-Pruefsumme stimmt nicht. Artemis wird nicht entpackt oder gestartet.'
    }
    Expand-Archive -LiteralPath $archivePath -DestinationPath $toolsPath -Force
}

if (-not (Test-Path -LiteralPath $brokerCommand)) {
    # Bind the development broker to this computer and require the app's local credentials.
    & $distributionCommand create $brokerPath --user efridge --password efridge --require-login --host localhost --http-host localhost --silent
    if ($LASTEXITCODE -ne 0) {
        throw "Artemis konnte den Broker nicht anlegen (Exitcode $LASTEXITCODE)."
    }
}

if ($SetupOnly) {
    Write-Host "Artemis ist eingerichtet: $brokerCommand"
    return
}

Write-Host 'Starte Artemis auf tcp://localhost:61616. Beenden mit Strg+C.'
& $brokerCommand run
exit $LASTEXITCODE
