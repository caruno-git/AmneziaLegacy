param(
    [Parameter(Mandatory)][string]$Apk,
    [Parameter(Mandatory)][string]$SigningDirectory,
    [Parameter(Mandatory)][string]$OutputApk,
    [string]$BuildTools = "$env:LOCALAPPDATA\Android\Sdk\build-tools\35.0.0"
)
$Author = "carunodev @stfu"
$ErrorActionPreference = 'Stop'
if (Test-Path -LiteralPath $OutputApk) { throw 'Output already exists' }
$Signer = Join-Path $BuildTools 'lib/apksigner.jar'
$Store = Join-Path $SigningDirectory 'AmneziaLegacy.p12'
$Password = Join-Path $SigningDirectory 'password.txt'
$Metadata = & "$BuildTools/aapt.exe" dump badging $Apk
if ($LASTEXITCODE -or $Metadata[0] -notmatch "^package: name='org\.amnezia\.vpn'" -or $Metadata -notcontains "sdkVersion:'26'") { throw 'Unexpected APK metadata' }
& java -jar $Signer sign --ks $Store --ks-key-alias local --ks-pass "file:$Password" --out $OutputApk $Apk
if ($LASTEXITCODE) { throw 'Signing failed' }
$Verification = & java -jar $Signer verify --print-certs $OutputApk
if ($LASTEXITCODE -or -not ($Verification -match 'SHA-256 digest: 3d7215dec843e3604bd2cc3ded6ff1a039e5dc1678210ae5bc04ef5cb46f5482$')) { throw 'Unexpected signing certificate' }
Get-FileHash -LiteralPath $OutputApk
