<#
.SYNOPSIS
  Plain-PowerShell test for rename-folder.ps1 on a throwaway projects folder (no Pester).

.DESCRIPTION
  Builds a fake project with a linked worktree, config and Claude memory under %TEMP%, then checks dry
  run, refusal on a dirty worktree, apply and re-run, with -SkipRemote. Exit code = number of failures.

.PARAMETER DryRun
  Accepted for standard compliance; only a temporary folder is ever changed.
#>
[CmdletBinding()]
param([switch]$DryRun)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version 2.0
$shell = (Get-Process -Id $PID).Path
$script = Join-Path $PSScriptRoot 'rename-folder.ps1'
$failures = 0

# The long form of the path: git reports worktrees that way.
$tmp = Join-Path (Get-Item -LiteralPath $env:TEMP).FullName "rename-folder-test-$PID"
$projects = Join-Path $tmp 'projects'
$oldMain = Join-Path $projects 'astro-math'
$newMain = Join-Path $projects 'math-hyperdrive'
$claude = Join-Path $tmp '.claude'

function Invoke-Rename([string[]]$Extra) {
  $ErrorActionPreference = 'Continue'
  Push-Location -LiteralPath $tmp
  try {
    # The trailing comment puts the old path on this run's own command line: it must not block itself.
    $call = "& '$script' -ProjectsHome '$projects' -ClaudeHome '$claude' -LocalAppData '$(Join-Path $tmp 'local')' " +
      "-SkipRemote $Extra; exit `$LASTEXITCODE # $oldMain\"
    & $shell -NoProfile -ExecutionPolicy Bypass -Command $call 2>&1 | ForEach-Object { $script:output += "$_`n" }
  } finally { Pop-Location }
  return $LASTEXITCODE
}

function Assert([string]$Title, [bool]$Ok) {
  if ($Ok) { Write-Host "PASS: $Title" -ForegroundColor Green; return }
  $script:failures++
  Write-Host "FAIL: $Title" -ForegroundColor Red
  Write-Host $script:output
}

function Invoke-Git([string]$Dir, [string[]]$Arguments) {
  $ErrorActionPreference = 'Continue'
  & git -C $Dir -c user.name=t -c user.email=t@t @Arguments 2>&1 | Out-Null
  if ($LASTEXITCODE -ne 0) { throw "git $Arguments failed" }
}

try {
  New-Item -ItemType Directory -Path $oldMain, (Join-Path $projects 'other') -Force | Out-Null
  Invoke-Git $oldMain @('init', '-q')
  Invoke-Git $oldMain @('commit', '-q', '--allow-empty', '-m', 'one')
  Invoke-Git $oldMain @('worktree', 'add', '-q', (Join-Path $projects '.worktrees\astro-math\w'), '-b', 'w')
  $other = Join-Path $projects 'other'
  Invoke-Git $other @('init', '-q')
  $json = '{"root":"' + $oldMain.Replace('\', '\\') + '","ci":"C:\\ci\\projects\\astro-math"}'
  [IO.File]::WriteAllText((Join-Path $other 'map.json'), $json)
  $memory = Join-Path $claude "projects\$($oldMain -replace '[^A-Za-z0-9]', '-')\memory"
  New-Item -ItemType Directory -Path $memory -Force | Out-Null
  Set-Content -LiteralPath (Join-Path $memory 'MEMORY.md') -Value 'note'

  $script:output = ''
  $code = Invoke-Rename @()
  Assert 'dry run succeeds and changes nothing' ($code -eq 0 -and (Test-Path $oldMain) -and -not (Test-Path $newMain))

  $dirty = Join-Path $projects '.worktrees\astro-math\w\new.txt'
  Set-Content -LiteralPath $dirty -Value 'x'
  $script:output = ''
  $code = Invoke-Rename @('-Apply')
  Assert 'apply refuses a dirty worktree' ($code -eq 1 -and (Test-Path $oldMain) -and $output -match 'dirty worktree')
  Remove-Item -LiteralPath $dirty

  $script:output = ''
  $code = Invoke-Rename @('-Apply')
  $tree = Join-Path $projects '.worktrees\math-hyperdrive\w'
  Assert 'apply moves both folders' ($code -eq 0 -and (Test-Path $newMain) -and (Test-Path $tree) -and -not (Test-Path $oldMain))
  Invoke-Git $tree @('status')
  $text = [IO.File]::ReadAllText((Join-Path $other 'map.json'))
  Assert 'config is rewritten, unrelated paths are not' ($text.Contains($newMain.Replace('\', '\\')) -and $text.Contains('ci\\projects\\astro-math'))
  Assert 'memory is copied' (Test-Path (Join-Path $claude "projects\$($newMain -replace '[^A-Za-z0-9]', '-')\memory\MEMORY.md"))

  $script:output = ''
  $code = Invoke-Rename @('-Apply')
  Assert 're-run succeeds' ($code -eq 0)
} finally {
  if (Test-Path -LiteralPath $tmp) { Remove-Item -LiteralPath $tmp -Recurse -Force }
}

Write-Host "`nFailures: $failures"
exit $failures
