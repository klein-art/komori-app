# Syncs shared-string translations from Mihon's Weblate branch into this module.
# Only <locale>/strings.xml is touched; <locale>/strings_komori.xml is Komori-owned.
param(
    [string]$MihonRepo = 'mihonapp/mihon',
    [string]$Branch = 'weblate-mihon-mihon',
    [string]$ResourcesDir = ''
)

$ErrorActionPreference = 'Stop'
$Utf8 = New-Object System.Text.UTF8Encoding($false)
$StringPattern = [regex]'<string\s+name="([^"]+)"'

if (-not $ResourcesDir) {
    $ResourcesDir = Join-Path (Split-Path -Parent $PSScriptRoot) 'src/commonMain/moko-resources'
}
$ResourcesDir = (Resolve-Path -LiteralPath $ResourcesDir).Path
$TempDir = Join-Path ([System.IO.Path]::GetTempPath()) ("komori-i18n-" + [Guid]::NewGuid().ToString('N'))
[void](New-Item -ItemType Directory -Path $TempDir -Force)

function Read-Utf8Lines([string]$Path) {
    return ,([System.IO.File]::ReadAllLines($Path, [System.Text.Encoding]::UTF8))
}

function Get-StringKey([string]$Line) {
    $match = $StringPattern.Match($Line)
    if ($match.Success) { return $match.Groups[1].Value }
    return $null
}

function Get-StringKeys([string[]]$Lines) {
    $keys = New-Object 'System.Collections.Generic.HashSet[string]'
    foreach ($line in $Lines) {
        $key = Get-StringKey $line
        if ($null -ne $key -and -not $keys.Add($key)) { throw "Duplicate string key '$key'" }
    }
    return ,$keys
}

function Get-RemoteFile([string]$RelativePath) {
    $url = "https://raw.githubusercontent.com/$MihonRepo/$Branch/i18n/src/commonMain/moko-resources/$RelativePath"
    $tmp = Join-Path $TempDir ([Guid]::NewGuid().ToString('N'))
    try {
        Invoke-WebRequest -Uri $url -OutFile $tmp -UseBasicParsing
    } catch {
        $response = $_.Exception.Response
        if ($null -ne $response -and [int]$response.StatusCode -eq 404) { return $null }
        throw
    }
    return [System.IO.File]::ReadAllText($tmp, [System.Text.Encoding]::UTF8)
}

function Merge-LocaleStrings {
    param(
        [string[]]$LocalLines,
        [string[]]$UpstreamLines,
        [System.Collections.Generic.HashSet[string]]$SharedKeys
    )

    $upstreamMap = @{}
    $upstreamOrder = New-Object System.Collections.Generic.List[string]
    foreach ($line in $UpstreamLines) {
        $key = Get-StringKey $line
        if ($null -ne $key -and $SharedKeys.Contains($key) -and -not $upstreamMap.ContainsKey($key) -and $line -notmatch '>\s*</string>\s*$') {
            $upstreamMap[$key] = $line
            [void]$upstreamOrder.Add($key)
        }
    }

    $localKeys = New-Object 'System.Collections.Generic.HashSet[string]'
    $out = New-Object System.Collections.Generic.List[string]
    $updated = 0
    $dropped = 0
    $localOnly = 0
    $closeIndex = -1

    foreach ($line in $LocalLines) {
        $key = Get-StringKey $line
        if ($null -ne $key) {
            if (-not $SharedKeys.Contains($key)) {
                $dropped++
                continue
            }
            [void]$localKeys.Add($key)
            if ($upstreamMap.ContainsKey($key)) {
                $newLine = $upstreamMap[$key]
                if ($newLine -ne $line) { $updated++ }
                [void]$out.Add($newLine)
            } else {
                # Translation added locally before Mihon's Weblate carried it.
                $localOnly++
                [void]$out.Add($line)
            }
            continue
        }
        if ($line -match '^\s*</resources>\s*$') { $closeIndex = $out.Count }
        [void]$out.Add($line)
    }

    if ($closeIndex -lt 0) { throw 'Closing </resources> tag not found' }

    $added = 0
    $toAdd = New-Object System.Collections.Generic.List[string]
    foreach ($key in $upstreamOrder) {
        if (-not $localKeys.Contains($key)) {
            [void]$toAdd.Add($upstreamMap[$key])
            $added++
        }
    }
    if ($toAdd.Count -gt 0) { $out.InsertRange($closeIndex, $toAdd) }

    return [pscustomobject]@{
        Text      = (($out -join "`n") + "`n")
        Updated   = $updated
        Added     = $added
        Dropped   = $dropped
        LocalOnly = $localOnly
    }
}

try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

    $sharedKeys = Get-StringKeys (Read-Utf8Lines (Join-Path $ResourcesDir 'base/strings.xml'))
    $komoriKeys = Get-StringKeys (Read-Utf8Lines (Join-Path $ResourcesDir 'base/strings_komori.xml'))
    $overlap = @($komoriKeys | Where-Object { $sharedKeys.Contains($_) })
    if ($overlap.Count -gt 0) {
        throw "Keys present in both base/strings.xml and base/strings_komori.xml: $($overlap -join ', ')"
    }

    # Translations are only a valid sync target while the English source text matches Mihon.
    $upstreamBaseText = Get-RemoteFile 'base/strings.xml'
    if ($null -eq $upstreamBaseText) { throw 'Could not fetch upstream base/strings.xml' }
    $upstreamDoc = New-Object System.Xml.XmlDocument
    $upstreamDoc.LoadXml($upstreamBaseText)
    $localDoc = New-Object System.Xml.XmlDocument
    $localDoc.LoadXml([System.IO.File]::ReadAllText((Join-Path $ResourcesDir 'base/strings.xml'), [System.Text.Encoding]::UTF8))
    $upstreamBase = @{}
    foreach ($node in $upstreamDoc.resources.string) {
        if ($node.HasAttribute('name')) { $upstreamBase[$node.GetAttribute('name')] = $node.InnerText }
    }
    $diverged = New-Object System.Collections.Generic.List[string]
    foreach ($node in $localDoc.resources.string) {
        if (-not $node.HasAttribute('name')) { continue }
        $key = $node.GetAttribute('name')
        if ($upstreamBase.ContainsKey($key) -and $upstreamBase[$key] -ne $node.InnerText) { [void]$diverged.Add($key) }
    }
    if ($diverged.Count -gt 0) {
        throw "These base/strings.xml entries differ from Mihon's English: $($diverged -join ', '). Move Komori-specific text to base/strings_komori.xml or match Mihon."
    }

    $localeDirs = Get-ChildItem -LiteralPath $ResourcesDir -Directory |
        Where-Object { $_.Name -ne 'base' -and (Test-Path (Join-Path $_.FullName 'strings.xml')) } |
        Sort-Object Name

    $changedLocales = 0
    foreach ($dir in $localeDirs) {
        $upstreamText = Get-RemoteFile "$($dir.Name)/strings.xml"
        if ($null -eq $upstreamText) {
            Write-Host "$($dir.Name): skipped (not in Mihon)"
            continue
        }

        $localPath = Join-Path $dir.FullName 'strings.xml'
        $localRaw = [System.IO.File]::ReadAllText($localPath, [System.Text.Encoding]::UTF8)
        $result = Merge-LocaleStrings -LocalLines (Read-Utf8Lines $localPath) -UpstreamLines ($upstreamText -split "`r?`n") -SharedKeys $sharedKeys

        $changed = $result.Text -ne $localRaw
        if ($changed) {
            [System.IO.File]::WriteAllText($localPath, $result.Text, $Utf8)
            $changedLocales++
        }
        Write-Host ("{0}: updated={1} added={2} local-only={3} dropped={4} {5}" -f $dir.Name, $result.Updated, $result.Added, $result.LocalOnly, $result.Dropped, $(if ($changed) { 'written' } else { 'unchanged' }))
    }
    Write-Host "Done. Locales written: $changedLocales"
} finally {
    Remove-Item -LiteralPath $TempDir -Recurse -Force -ErrorAction SilentlyContinue
}
