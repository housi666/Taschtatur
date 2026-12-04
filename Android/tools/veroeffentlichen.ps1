# Taschtatur v0.2.1.0 · Build 26 · 2026-12-05
# Veröffentlicht auf GitHub (housi666/Taschtatur): Code pushen und neues Release mit der APK aus teilen\.
# Aufruf über veroeffentlichen.bat. Vorher bauen.bat ausführen.
# Das Release heisst vX.Y.Z.R-BuildN; der Text kommt aus Changelog.txt.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot          # ...\Taschtatur\Android
$top = Split-Path -Parent $root                    # ...\Taschtatur
$repo = 'housi666/Taschtatur'
Set-Location $top

try {
    # 1. Version und Build aus Version.java
    $vt = [System.IO.File]::ReadAllText((Join-Path $root 'app\src\main\java\ch\housi\taschtatur\Version.java'))
    $ver = [regex]::Match($vt, 'VERSION\s*=\s*"([^"]+)"').Groups[1].Value
    $bld = [regex]::Match($vt, 'BUILD\s*=\s*(\d+)').Groups[1].Value
    $apk = Join-Path $top ("teilen\Taschtatur_v{0}_Build{1}.apk" -f $ver, $bld)
    if (-not (Test-Path $apk)) { throw "APK nicht gefunden: $apk – zuerst bauen.bat ausführen." }
    Write-Host "Veröffentliche Taschtatur v$ver · Build $bld"

    # 2. GitHub CLI
    $gh = (Get-Command gh -ErrorAction SilentlyContinue).Source
    if (-not $gh -and (Test-Path 'C:\Program Files\GitHub CLI\gh.exe')) { $gh = 'C:\Program Files\GitHub CLI\gh.exe' }
    if (-not $gh) { throw 'GitHub CLI fehlt. Einmal installieren: winget install GitHub.cli, danach gh auth login' }

    # 3. Release-Text aus Changelog.txt (Abschnitt dieser Version)
    $zeilen = [System.IO.File]::ReadAllLines((Join-Path $top 'Changelog.txt'), [System.Text.Encoding]::UTF8)
    $kopf = "v$ver · Build $bld "
    $text = New-Object System.Collections.Generic.List[string]
    $drin = $false
    foreach ($z in $zeilen) {
        if ($z.StartsWith($kopf)) { $drin = $true; continue }
        if ($drin) { if ($z.Trim() -eq '') { break }; $text.Add($z) }
    }
    if ($text.Count -eq 0) { $text.Add("Taschtatur v$ver · Build $bld") }
    $text.Add('')
    $text.Add('APK aufs Handy laden und installieren – oder in der App: Einstellungen → Update → «Nach Updates suchen».')
    $notes = Join-Path $env:TEMP 'taschtatur_release.txt'
    [System.IO.File]::WriteAllLines($notes, $text, (New-Object System.Text.UTF8Encoding($false)))

    # 4. Code committen und pushen
    $ErrorActionPreference = 'Continue'
    git add -A
    git diff --cached --quiet
    if ($LASTEXITCODE -ne 0) {
        git commit -q -m "Taschtatur v$ver · Build $bld" -m "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>"
    }
    git push -q origin HEAD 2>&1 | ForEach-Object { "$_" }
    if ($LASTEXITCODE -ne 0) { throw 'git push fehlgeschlagen.' }

    # 5. Release mit der APK
    $tag = "v$ver-Build$bld"
    & $gh release view $tag --repo $repo *> $null
    if ($LASTEXITCODE -eq 0) { throw "Release $tag gibt es schon. Zuerst Version oder Build erhöhen." }
    & $gh release create $tag $apk --repo $repo --title "Taschtatur v$ver · Build $bld" --notes-file $notes --latest
    if ($LASTEXITCODE -ne 0) { throw 'Release konnte nicht erstellt werden.' }

    # 6. Ältere Releases löschen, nur das neueste bleibt online (Entscheid Housi 05.12.2026).
    #    Die Tags bleiben als Geschichte im Repo erhalten (kein --cleanup-tag).
    $alte = & $gh release list --repo $repo --limit 200 --json tagName --jq '.[].tagName' 2>$null
    foreach ($t in $alte) {
        $t = "$t".Trim()
        if ($t -and $t -ne $tag) {
            & $gh release delete $t --repo $repo --yes 2>$null
            if ($LASTEXITCODE -eq 0) { Write-Host "Altes Release gelöscht: $t" }
        }
    }
    $ErrorActionPreference = 'Stop'
    Write-Host ''
    Write-Host "Fertig: https://github.com/$repo/releases/tag/$tag" -ForegroundColor Green
}
catch {
    Write-Host ''
    Write-Host "FEHLER: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
