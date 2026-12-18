param(
    [string]$IndirizzoOrologio,
    [string]$IndirizzoAbbinamento,
    [string]$PercorsoAdb,
    [switch]$SoloVerifica
)
$ErrorActionPreference = 'Stop'
if ($PercorsoAdb) { $adbPath = $PercorsoAdb }
elseif (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'platform-tools/adb.exe')) { $adbPath = Join-Path $PSScriptRoot 'platform-tools/adb.exe' }
elseif (Get-Command adb -ErrorAction SilentlyContinue) { $adbPath = (Get-Command adb).Source }
else { throw 'ADB non trovato. Scarica ed estrai il pacchetto completo PC Windows dalla pagina Releases.' }
function Invoke-Adb {
    & $adbPath @args
    if ($LASTEXITCODE -ne 0) { throw 'Comando ADB non riuscito. Controlla rete Wi-Fi, porta e codice. Le porte di abbinamento e connessione sono diverse.' }
}
function Test-Indirizzo([string]$Value) {
    if ($Value -notmatch '^\d{1,3}(\.\d{1,3}){3}:\d{1,5}$') { throw 'Formato richiesto: IPv4:porta, per esempio 192.168.1.50:37821.' }
}
Write-Host 'CONVALIDARE - Installazione su Galaxy Watch' -ForegroundColor Green
Invoke-Adb version
if ($SoloVerifica) { Invoke-Adb devices -l; return }
foreach ($file in @('Convalidare-Test-LED.apk','Convalidare-Quadrante.apk')) {
    if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot $file))) { throw "File mancante: $file. Estrai tutto lo ZIP, non avviare lo script dall'archivio." }
}
Write-Host 'PC e Watch devono essere sulla stessa rete Wi-Fi. Attiva Debug wireless sul Watch.'
Invoke-Adb start-server
$discovery = & $adbPath mdns services
$pairEntry = @($discovery | Where-Object { $_ -match '_adb-tls-pairing\._tcp\s+(\d+(?:\.\d+){3}:\d+)' })
if (-not $IndirizzoAbbinamento) {
    if ($pairEntry.Count -eq 1) {
        $suggestion = [regex]::Match($pairEntry[0], '\d+(?:\.\d+){3}:\d+').Value
        $answer = Read-Host "Porta ABBINAMENTO rilevata: $suggestion. Invio per usarla, altro IP:porta per cambiarla, oppure S per saltare se gia abbinato"
        if (-not $answer) { $IndirizzoAbbinamento = $suggestion } elseif ($answer -notmatch '^[sS]$') { $IndirizzoAbbinamento = $answer }
    } else {
        $IndirizzoAbbinamento = Read-Host 'Sul Watch apri Abbina nuovo dispositivo. Inserisci il relativo IP:porta (Invio se gia abbinato)'
    }
}
if ($IndirizzoAbbinamento) {
    Test-Indirizzo $IndirizzoAbbinamento
    $pairCode = Read-Host 'Codice di abbinamento a 6 cifre, attualmente mostrato sul Watch'
    if ($pairCode -notmatch '^\d{6}$') { throw 'Il codice deve contenere 6 cifre. Riapri Abbina nuovo dispositivo e riprova.' }
    Invoke-Adb pair $IndirizzoAbbinamento $pairCode
    $pairCode = $null
}
if (-not $IndirizzoOrologio) {
    $connectEntry = @($discovery | Where-Object { $_ -match '_adb-tls-connect\._tcp\s+(\d+(?:\.\d+){3}:\d+)' })
    if ($IndirizzoAbbinamento) {
        $watchIp = $IndirizzoAbbinamento.Split(':')[0]
        $connectEntry = @($connectEntry | Where-Object { $_ -match ([regex]::Escape($watchIp) + ':\d+') })
    }
    if ($connectEntry.Count -eq 1) {
        $suggestion = [regex]::Match($connectEntry[0], '\d+(?:\.\d+){3}:\d+').Value
        $answer = Read-Host "Porta CONNESSIONE rilevata: $suggestion. Invio per usarla oppure inserisci un altro IP:porta"
        $IndirizzoOrologio = if ($answer) { $answer } else { $suggestion }
    } else {
        $IndirizzoOrologio = Read-Host 'Torna alla pagina principale Debug wireless. Inserisci IP:porta di CONNESSIONE (diversa da abbinamento)'
    }
}
Test-Indirizzo $IndirizzoOrologio
Invoke-Adb connect $IndirizzoOrologio
$kind = & $adbPath -s $IndirizzoOrologio shell getprop ro.build.characteristics
if ($LASTEXITCODE -ne 0 -or $kind -notmatch 'watch') { throw 'Il dispositivo selezionato non risulta un orologio. Installazione interrotta.' }
Invoke-Adb -s $IndirizzoOrologio install -r (Join-Path $PSScriptRoot 'Convalidare-Test-LED.apk')
Invoke-Adb -s $IndirizzoOrologio install -r (Join-Path $PSScriptRoot 'Convalidare-Quadrante.apk')
Invoke-Adb -s $IndirizzoOrologio shell am start -n it.convalidare.bridge/.MainActivity
Write-Host 'Installazione completata. Segui GUIDA-PC.md per selezionare il quadrante e autorizzare le notifiche.' -ForegroundColor Green
