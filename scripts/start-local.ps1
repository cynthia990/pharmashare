param([switch]$PrepareOnly)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

# Chaque poste possède ses secrets ; aucun mot de passe n'est écrit dans la console.
New-Item -ItemType Directory -Force -Path '.local' | Out-Null
function Get-LocalSecret([string]$FileName, [int]$Bytes) {
    $secretPath = Join-Path '.local' $FileName
    if (-not (Test-Path -LiteralPath $secretPath)) {
        $buffer = New-Object byte[] $Bytes
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($buffer) } finally { $rng.Dispose() }
        [System.IO.File]::WriteAllText((Join-Path (Get-Location) $secretPath), [Convert]::ToBase64String($buffer))
    }
    return [System.IO.File]::ReadAllText((Join-Path (Get-Location) $secretPath)).Trim()
}
$env:JWT_SECRET_BASE64 = Get-LocalSecret 'jwt-secret.txt' 32
$env:LOCAL_ADMIN_PASSWORD = Get-LocalSecret 'admin-password.txt' 24
$env:LOCAL_PHARMACIE1_PASSWORD = Get-LocalSecret 'pharmacie1-password.txt' 24
$env:LOCAL_PHARMACIE2_PASSWORD = Get-LocalSecret 'pharmacie2-password.txt' 24
Write-Host 'Configuration locale prête. Comptes fictifs : admin@example.invalid, pharmacie1@example.invalid, pharmacie2@example.invalid.'
Write-Host 'Mots de passe et clé JWT dans .local/ (ignoré par Git). Ne pas les partager ni les commiter.'
if ($PrepareOnly) { return }
& .\mvnw.cmd -B -ntp install -DskipTests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
if (-not $env:JAVA_HOME) { throw 'Définir JAVA_HOME vers votre JDK 25.' }
& (Join-Path $env:JAVA_HOME 'bin/java.exe') -jar bootstrap/target/pharmashare-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
exit $LASTEXITCODE
