$ErrorActionPreference = 'Stop'

$path = $args[0]
if (-not $path) { throw 'path required' }

$bytes = [System.IO.File]::ReadAllBytes($path)
$len = [Math]::Min(16, $bytes.Length)
$sig = @()
for ($i = 0; $i -lt $len; $i++) {
  $sig += $bytes[$i].ToString('X2')
}

Write-Output ($sig -join ' ')
