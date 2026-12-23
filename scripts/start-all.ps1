[CmdletBinding(SupportsShouldProcess = $true)]
param()

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$javaCommand = (Get-Command java -ErrorAction Stop).Source
$consoleHost = Join-Path $env:WINDIR 'System32\conhost.exe'
$powershellCommand = Join-Path $env:WINDIR 'System32\WindowsPowerShell\v1.0\powershell.exe'
[xml]$project = Get-Content -LiteralPath (Join-Path $projectRoot 'pom.xml') -Raw
$version = $project.project.version

# Each entry becomes an independent JVM with its own visible console window.
$components = @(
    @{ Name = 'Artemis'; Script = 'scripts/start-artemis.ps1'; Port = 61616 }
    @{ Name = 'HQ London'; Module = 'hq'; Port = 8080 }
    @{ Name = 'Werk USA'; Module = 'factory'; Profile = 'usa'; Port = 8081 }
    @{ Name = 'Werk China'; Module = 'factory'; Profile = 'china'; Port = 8082 }
    @{ Name = 'Lieferant electroStuff'; Module = 'supplier'; Profile = 'electrostuff'; Port = 8091 }
    @{ Name = 'Lieferant CoolMechanics'; Module = 'supplier'; Profile = 'coolmechanics'; Port = 8092 }
    @{ Name = 'Support Pune'; Module = 'support-center'; Profile = 'pune'; Port = 8101 }
    @{ Name = 'Support Mexiko-Stadt'; Module = 'support-center'; Profile = 'mexico'; Port = 8102 }
    @{ Name = 'CLI'; Module = 'cli' }
)

# Validate all artifacts before opening any windows.
foreach ($component in $components) {
    if ($component.Module) {
        $component.Jar = Join-Path $projectRoot "$($component.Module)/target/$($component.Module)-$version.jar"
        if (-not (Test-Path -LiteralPath $component.Jar)) {
            throw "JAR fehlt: $($component.Jar). Zuerst 'mvn clean package' ausfuehren."
        }
    }
}

function ConvertTo-PowerShellLiteral([string]$Value) {
    # Paths may contain spaces and apostrophes; never interpolate them as executable code.
    return "'" + $Value.Replace("'", "''") + "'"
}

foreach ($component in $components) {
    if ($component.Port -and (Get-NetTCPConnection -LocalPort $component.Port -State Listen -ErrorAction SilentlyContinue)) {
        Write-Warning "$($component.Name): Port $($component.Port) ist bereits belegt; kein weiterer Prozess wird gestartet."
        continue
    }

    $title = ConvertTo-PowerShellLiteral "eFridge - $($component.Name)"
    $directory = ConvertTo-PowerShellLiteral $projectRoot
    if ($component.Script) {
        $command = '& ' + (ConvertTo-PowerShellLiteral (Join-Path $projectRoot $component.Script))
    } else {
        $command = '& ' + (ConvertTo-PowerShellLiteral $javaCommand) + ' -jar ' + (ConvertTo-PowerShellLiteral $component.Jar)
        if ($component.Profile) {
            $command += ' ' + (ConvertTo-PowerShellLiteral "--spring.profiles.active=$($component.Profile)")
        }
    }

    $windowCommand = @"
`$Host.UI.RawUI.WindowTitle = $title
Set-Location -LiteralPath $directory
$command
Write-Host 'Prozess beendet. Dieses Fenster kann geschlossen werden.'
"@
    $encodedCommand = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($windowCommand))

    if ($PSCmdlet.ShouldProcess($component.Name, 'In eigenem Terminalfenster starten')) {
        # conhost forces separate windows even when Windows Terminal normally opens tabs.
        Start-Process -FilePath $consoleHost -WorkingDirectory $projectRoot -WindowStyle Normal -ArgumentList @(
            "`"$powershellCommand`"", '-NoLogo', '-NoProfile', '-NoExit', '-EncodedCommand', $encodedCommand
        ) | Out-Null
        Write-Host "$($component.Name): eigenes Fenster geoeffnet."
    }
}
