# Vytvoří podpisový klíč pro Google Play. Spusť jednou ve složce android:  powershell -ExecutionPolicy Bypass -File vytvor-klic.ps1
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path 'topograf.jks') { Write-Host 'Klic uz existuje, nic nemenim.'; exit 0 }
$b = New-Object byte[] 24
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
$heslo = -join ($b | ForEach-Object { $_.ToString('x2') })
& keytool -genkeypair -keystore topograf.jks -storetype PKCS12 -alias topograf -keyalg RSA -keysize 4096 -validity 10950 -storepass $heslo -keypass $heslo -dname 'CN=Topograf'
if ($LASTEXITCODE -ne 0) { throw 'keytool selhal. Je nainstalovana Java (JDK 17 nebo novejsi)?' }
[IO.File]::WriteAllText((Join-Path $PSScriptRoot 'klic.properties'), "storeFile=topograf.jks`nstorePassword=$heslo`nkeyAlias=topograf`nkeyPassword=$heslo`n")
Write-Host 'Hotovo. Soubory topograf.jks a klic.properties si zalohuj mimo pocitac a nikam je nenahravej.'
