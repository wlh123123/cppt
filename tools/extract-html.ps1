$ErrorActionPreference = 'Stop'

$path = $args[0]
if (-not $path) {
  throw 'path required'
}

$encodingName = $args[1]
if (-not $encodingName) {
  $encodingName = 'Default'
}

$enc = if ($encodingName -eq 'Default') { [System.Text.Encoding]::Default } else { [System.Text.Encoding]::GetEncoding($encodingName) }
$c = [System.IO.File]::ReadAllText($path, $enc)
$m = [regex]::Match($c, '<body[^>]*>([\\s\\S]*?)</body>', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase)
$body = if ($m.Success) { $m.Groups[1].Value } else { $c }
$t = [regex]::Replace($body, '<[^>]+>', ' ')
$t = [regex]::Replace($t, '\\s+', ' ')
$kwLogin = ([char]0x767B).ToString() + ([char]0x5F55).ToString()
$kwApi = ([char]0x63A5).ToString() + ([char]0x53E3).ToString()
$kwLogin1 = ([char]0x767B).ToString()

$idx = $t.IndexOf($kwLogin)
if ($idx -lt 0) { $idx = $t.IndexOf($kwApi) }
if ($idx -lt 0) { $idx = $t.IndexOf('SSO') }
if ($idx -lt 0) { $idx = $t.IndexOf($kwLogin1) }

if ($idx -ge 0) {
  $start = [Math]::Max(0, $idx - 200)
  $len = [Math]::Min(2500, $t.Length - $start)
  Write-Output ($t.Substring($start, $len))
} else {
  $head = if ($t.Length -gt 2500) { $t.Substring(0, 2500) } else { $t }
  Write-Output $head
}
