param(
    [Parameter(Mandatory=$true)][string]$PlatformToolsDirectory,
    [string]$OutputDirectory = 'dist',
    [switch]$SkipBuild
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
if (-not $SkipBuild) {
    & (Join-Path $projectRoot 'gradlew.bat') -p $projectRoot assembleDebug
    if ($LASTEXITCODE -ne 0) { throw 'Build Android non riuscita.' }
}
$files = @{
    'Convalidare-Test-LED.apk' = 'bridge/build/outputs/apk/wear/debug/bridge-wear-debug.apk'
    'Convalidare-Telefono.apk' = 'bridge/build/outputs/apk/phone/debug/bridge-phone-debug.apk'
    'Convalidare-Quadrante.apk' = 'watchface/build/outputs/apk/debug/watchface-debug.apk'
}
foreach ($file in $files.Values) { if (-not (Test-Path -LiteralPath (Join-Path $projectRoot $file))) { throw "APK mancante: $file" } }
foreach ($file in @('adb.exe','AdbWinApi.dll','AdbWinUsbApi.dll','NOTICE.txt')) { if (-not (Test-Path -LiteralPath (Join-Path $PlatformToolsDirectory $file))) { throw "Platform Tools incompleti: $file" } }
$bundle = Join-Path $OutputDirectory 'Convalidare-installazione'
if (Test-Path -LiteralPath $bundle) { throw 'La cartella di destinazione esiste gia. Scegli un nuovo OutputDirectory.' }
New-Item -ItemType Directory -Force (Join-Path $bundle 'platform-tools') | Out-Null
foreach ($name in $files.Keys) { Copy-Item -LiteralPath (Join-Path $projectRoot $files[$name]) -Destination (Join-Path $bundle $name) }
foreach ($file in @('adb.exe','AdbWinApi.dll','AdbWinUsbApi.dll','NOTICE.txt')) { Copy-Item -LiteralPath (Join-Path $PlatformToolsDirectory $file) -Destination (Join-Path $bundle 'platform-tools') }
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Installa-Orologio.ps1') -Destination $bundle
Copy-Item -LiteralPath (Join-Path $projectRoot 'docs/INSTALLAZIONE-PC.md') -Destination (Join-Path $bundle 'GUIDA-PC.md')
Copy-Item -LiteralPath (Join-Path $projectRoot 'LICENSE') -Destination $bundle
Get-FileHash (Join-Path $bundle '*.apk') -Algorithm SHA256 | ForEach-Object { $_.Hash.ToLowerInvariant() + '  ' + (Split-Path $_.Path -Leaf) } | Set-Content -Encoding ascii (Join-Path $bundle 'SHA256SUMS.txt')
Compress-Archive -LiteralPath $bundle -DestinationPath (Join-Path $OutputDirectory 'Convalidare-PC-Windows.zip') -CompressionLevel Optimal
Write-Host "Pacchetto creato in $OutputDirectory"
