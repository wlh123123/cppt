$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

function Get-DocxText([string] $path) {
  $fs = [System.IO.File]::Open($path, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
  try {
    $zip = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Read, $false)
    try {
      $entry = $zip.GetEntry('word/document.xml')
      if (-not $entry) {
        return ''
      }
      $sr = New-Object System.IO.StreamReader($entry.Open())
      try {
        $xml = $sr.ReadToEnd()
      } finally {
        $sr.Dispose()
      }
    } finally {
      $zip.Dispose()
    }
  } finally {
    $fs.Dispose()
  }

  $t = [regex]::Replace($xml, '<[^>]+>', ' ')
  $t = [regex]::Replace($t, '\s+', ' ')
  return $t
}

$root = $args[0]
if (-not $root) {
  $root = 'e:\职教桥\1.资源库\cppt\AIGC数智资源库平台交付\doc'
}

Get-ChildItem -Path $root -Recurse -Filter *.docx | ForEach-Object {
  $p = $_.FullName
  try {
    $txt = Get-DocxText $p
    $head = if ($txt.Length -gt 1200) { $txt.Substring(0, 1200) } else { $txt }
    Write-Output ''
    Write-Output ('===== ' + $p + ' =====')
    Write-Output $head
  } catch {
    Write-Output ''
    Write-Output ('===== ' + $p + ' =====')
    Write-Output ('ERROR: ' + $_.Exception.Message)
  }
}
