param(
    [string]$UnsignedIpa = "$env:USERPROFILE\Downloads\cuido-ios-ipa\cuido.ipa",
    [string]$SignedIpa   = "$env:USERPROFILE\Downloads\cuido-ios-ipa\cuido-fixed-signed.ipa",
    [string]$BundleId    = "XTL-FHUSVFWK34.com.agencyarcadian.cuido.app"
)

$ErrorActionPreference = "Stop"

$ZsignDir  = "$env:USERPROFILE\Downloads\zsign"
$ZsignExe  = "$ZsignDir\zsign.exe"
$PrivKey   = "$ZsignDir\private.key"
$CertDer   = "$ZsignDir\cert.der"
$Provision = "$ZsignDir\embedded.mobileprovision"
$EntFile   = "$ZsignDir\entitlements_cuido.plist"
$Installer = "$env:USERPROFILE\Downloads\libimobiledevice\ideviceinstaller.exe"

if (-not (Test-Path $ZsignExe))  { throw "No se encontró zsign.exe en $ZsignExe" }
if (-not (Test-Path $Installer)) { throw "No se encontró ideviceinstaller.exe en $Installer" }
if (-not (Test-Path $UnsignedIpa)) {
    throw "No se encontró el IPA sin firmar en: $UnsignedIpa. Descarga 'cuido.ipa' de GitHub Actions y colócalo ahí."
}

New-Item -ItemType Directory -Force -Path (Split-Path $SignedIpa) | Out-Null

# Generar entitlements para Cuido usando Team ID FHUSVFWK34
$entitlementsXml = @"
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
	<key>application-identifier</key>
	<string>FHUSVFWK34.$BundleId</string>
	<key>com.apple.developer.team-identifier</key>
	<string>FHUSVFWK34</string>
	<key>get-task-allow</key>
	<true/>
	<key>keychain-access-groups</key>
	<array>
		<string>FHUSVFWK34.$BundleId</string>
		<string>FHUSVFWK34.*</string>
	</array>
</dict>
</plist>
"@
[System.IO.File]::WriteAllText($EntFile, $entitlementsXml, [System.Text.UTF8Encoding]::new($false))

Write-Host "1/2 Firmando $UnsignedIpa con zsign..." -ForegroundColor Cyan
& $ZsignExe `
  -k $PrivKey `
  -c $CertDer `
  -m $Provision `
  -b $BundleId `
  -e $EntFile `
  -o $SignedIpa `
  $UnsignedIpa

if ($LASTEXITCODE -ne 0) { throw "Error firmando con zsign (código $LASTEXITCODE)" }

Write-Host "2/2 Instalando $SignedIpa por USB con ideviceinstaller..." -ForegroundColor Cyan
& $Installer -i $SignedIpa
if ($LASTEXITCODE -ne 0) { throw "Error instalando con ideviceinstaller (código $LASTEXITCODE)" }

Write-Host "Cuido instalado correctamente en iPhone/iPad." -ForegroundColor Green
