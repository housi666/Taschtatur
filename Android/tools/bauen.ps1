# Taschtatur v0.1.5.1 · Build 15 · 2026-12-01
# Baut die Debug-APK und legt sie nach Taschtatur\teilen\. Aufruf über bauen.bat (Doppelklick).
# Danach liegen in teilen\ nur noch die neueste APK; ältere kommen in den Papierkorb.
# Vorlage: Traffiterium tools\bauen.ps1 (ohne Web-Kopierschritt).
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot          # ...\Taschtatur\Android
$top = Split-Path -Parent $root                    # ...\Taschtatur
Set-Location $root
$log = Join-Path $top 'bauen_log.txt'

try {
    # 1. Version und Build aus Version.java (einzige Quelle)
    $vf = Join-Path $root 'app\src\main\java\ch\housi\taschtatur\Version.java'
    $vt = [System.IO.File]::ReadAllText($vf)
    $ver = [regex]::Match($vt, 'VERSION\s*=\s*"([^"]+)"').Groups[1].Value
    $bld = [regex]::Match($vt, 'BUILD\s*=\s*(\d+)').Groups[1].Value
    if (-not $ver -or -not $bld) { throw 'Version oder Build in Version.java nicht gefunden.' }
    Write-Host "Taschtatur v$ver, Build $bld"

    # 2. Version in build.gradle eintragen (ohne BOM schreiben)
    $g = Join-Path $root 'app\build.gradle'
    $t = [System.IO.File]::ReadAllText($g)
    $t = [regex]::Replace($t, 'versionCode\s+\d+', "versionCode $bld")
    $t = [regex]::Replace($t, 'versionName\s+"[^"]*"', "versionName `"$ver`"")
    [System.IO.File]::WriteAllText($g, $t, (New-Object System.Text.UTF8Encoding($false)))

    # 3. Java: Gradle 8.7 kann höchstens Java 21. Zuerst JDK 21 bzw. 17 suchen.
    function Find-Jdk {
        $bases = @(
            'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Microsoft', 'C:\Program Files\Java',
            'C:\Program Files\Android\Android Studio\jbr', (Join-Path $env:USERPROFILE '.jdks'),
            (Join-Path $env:USERPROFILE '.gradle\jdks')
        )
        foreach ($v in @('21', '17')) {
            foreach ($b in $bases) {
                if (-not (Test-Path $b)) { continue }
                $cands = @()
                if (Test-Path (Join-Path $b 'bin\java.exe')) { $cands += Get-Item $b }
                $cands += Get-ChildItem $b -Directory -ErrorAction SilentlyContinue
                foreach ($c in ($cands | Sort-Object Name -Descending)) {
                    $j = Join-Path $c.FullName 'bin\java.exe'
                    if (-not (Test-Path $j)) { continue }
                    $line = (cmd /c "`"$j`" -version 2>&1" | Select-Object -First 1)
                    if ($line -match "`"$v\.") { return $c.FullName }
                }
            }
        }
        return $null
    }
    $jdk = Find-Jdk
    if ($jdk) { $env:JAVA_HOME = $jdk }
    if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        throw 'Kein Java gefunden. Bitte JDK 21 installieren: winget install EclipseAdoptium.Temurin.21.JDK'
    }
    $jl = (cmd /c "`"$(Join-Path $env:JAVA_HOME 'bin\java.exe')`" -version 2>&1" | Select-Object -First 1)
    Write-Host "Java: $jl"
    if ($jl -match '"(\d+)' -and [int]$Matches[1] -gt 21) {
        throw "Java $($Matches[1]) ist zu neu für Gradle 8.7. Bitte JDK 21 installieren: winget install EclipseAdoptium.Temurin.21.JDK"
    }
    if (-not $env:ANDROID_HOME) {
        $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
        if (Test-Path $sdk) { $env:ANDROID_HOME = $sdk }
    }
    Write-Host "JAVA_HOME = $env:JAVA_HOME"
    Write-Host "ANDROID_HOME = $env:ANDROID_HOME"

    # 4. Gradle 8.7 aus dem Cache von Android Studio (kein gradlew im Projekt)
    $gradle = $null
    $dists = Join-Path $env:USERPROFILE '.gradle\wrapper\dists'
    if (Test-Path $dists) {
        $gradle = Get-ChildItem $dists -Recurse -Filter 'gradle.bat' -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -match 'gradle-8\.7' } | Select-Object -First 1
    }
    if (-not $gradle) {
        $cmd = Get-Command gradle -ErrorAction SilentlyContinue
        if ($cmd) { $gradle = Get-Item $cmd.Source }
    }
    if (-not $gradle) { throw 'Gradle 8.7 nicht gefunden. Ein beliebiges Projekt einmal in Android Studio öffnen und den Sync abwarten.' }
    Write-Host "Gradle: $($gradle.FullName)"

    # 5. Bauen. Warnungen kommen auf stderr; darum 'Continue' und nur den Exit-Code prüfen.
    #    Log als UTF-8 (Tee-Object von PowerShell 5.1 schreibt UTF-16).
    $ErrorActionPreference = 'Continue'
    $lines = New-Object System.Collections.Generic.List[string]
    & $gradle.FullName assembleDebug --console=plain 2>&1 | ForEach-Object { $s = "$_"; Write-Host $s; $lines.Add($s) }
    $gradleExit = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    [System.IO.File]::WriteAllLines($log, $lines, (New-Object System.Text.UTF8Encoding($false)))
    if ($gradleExit -ne 0) { throw 'Gradle-Build fehlgeschlagen. Datei bauen_log.txt an Claude geben.' }

    $apk = Join-Path $root 'app\build\outputs\apk\debug\app-debug.apk'
    if (-not (Test-Path $apk)) { throw "APK nicht gefunden: $apk" }
    $outDir = Join-Path $top 'teilen'
    if (-not (Test-Path $outDir)) { New-Item -ItemType Directory $outDir | Out-Null }
    $dst = Join-Path $outDir ("Taschtatur_v{0}_Build{1}.apk" -f $ver, $bld)
    Copy-Item $apk $dst -Force

    # 6. Aeltere APKs in den Papierkorb (Abweichung von E15, Auftrag Housi 01.12.2026).
    #    Nur in den Papierkorb, nie endgueltig loeschen.
    Add-Type -AssemblyName Microsoft.VisualBasic
    Get-ChildItem $outDir -Filter 'Taschtatur_v*.apk' | Where-Object { $_.FullName -ne (Resolve-Path $dst).Path } |
        ForEach-Object {
            [Microsoft.VisualBasic.FileIO.FileSystem]::DeleteFile($_.FullName, 'OnlyErrorDialogs', 'SendToRecycleBin')
            Write-Host "Alte Version in den Papierkorb: $($_.Name)"
        }
    Write-Host ''
    Write-Host "Fertig: $((Resolve-Path $dst).Path)" -ForegroundColor Green
}
catch {
    Write-Host ''
    Write-Host "FEHLER: $($_.Exception.Message)" -ForegroundColor Red
    Add-Content -Path $log -Value "FEHLER: $($_.Exception.Message)" -Encoding UTF8
    exit 1
}
