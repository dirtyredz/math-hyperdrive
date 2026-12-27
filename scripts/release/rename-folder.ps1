<#
.SYNOPSIS
  Rename the local project folder astro-math to math-hyperdrive (dk-81950d0c). Dry run by default.

.DESCRIPTION
  Run from outside both folders, with no session, job or process still using the old path.
  Moves <projects>\astro-math and <projects>\.worktrees\astro-math, repairs and verifies every git
  worktree, rewrites config that names the old folder, copies the Claude memory folder, registers the
  new folder on ANU and drops the old ANU mapping on this PC. Command Deck finds projects by scanning
  folders, so it needs no registration. Safe to re-run: finished steps are skipped.

  Kept: Android application ID, signing profile "astro-math", signing key, the Folkvangr project ID
  "astro-math" (allow-listed in anu-mcp) and ANU's G:\ folders. docs/ history is not rewritten.

  Exit codes: 0 done (or dry run completed), 1 blocked or a prerequisite is missing, 2 a step failed.

.PARAMETER Apply
  Make the changes. Without it nothing is changed.

.PARAMETER DryRun
  Force the dry run (the default), even with -Apply.

.PARAMETER ProjectsHome
  Folder holding the projects. Default: %USERPROFILE%\projects.

.PARAMETER LocalAppData
  Holds anu-mcp's config and this script's logs. Default: %LOCALAPPDATA%.

.PARAMETER ClaudeHome
  Claude's config folder. Default: %USERPROFILE%\.claude. Codex configs are looked for beside it.

.PARAMETER SkipRemote
  For the test only: no ssh job checks and no ANU registration.
#>
[CmdletBinding()]
param(
  [switch]$Apply,
  [switch]$DryRun,
  [string]$ProjectsHome = (Join-Path $env:USERPROFILE 'projects'),
  [string]$LocalAppData = $env:LOCALAPPDATA,
  [string]$ClaudeHome = (Join-Path $env:USERPROFILE '.claude'),
  [switch]$SkipRemote
)
Set-StrictMode -Version 2.0
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '..\owner\owner-run.ps1')

# Not Initialize-OwnerRun: its log folder is inside the folder being moved.
$logDir = Join-Path $LocalAppData 'math-hyperdrive-rename'
New-Item -ItemType Directory -Path $logDir -Force | Out-Null
$script:LogFile = Join-Path $logDir "rename-folder-$(Get-Date -Format 'yyyyMMdd-HHmmss')-$PID.log"
trap { Complete-OwnerRun 2 "$($_.Exception.Message) (fix it, then re-run; finished steps are skipped)" }

if ($DryRun) { $Apply = $false }

$oldName = 'astro-math'
$newName = 'math-hyperdrive'
$ProjectsHome = [IO.Path]::GetFullPath($ProjectsHome).TrimEnd('\')
$oldMain = Join-Path $ProjectsHome $oldName
$newMain = Join-Path $ProjectsHome $newName
$oldTrees = Join-Path $ProjectsHome ".worktrees\$oldName"
$newTrees = Join-Path $ProjectsHome ".worktrees\$newName"
$git = Find-Tool 'git'
if (-not $git) { Complete-OwnerRun 1 'git must be on PATH.' }

# The old path in any spelling: \, /, JSON-escaped \\, /c/... and ~/projects.
$segments = @(($ProjectsHome -replace '^[A-Za-z]:\\', '') -split '\\' | ForEach-Object { [regex]::Escape($_) })
$homePattern = '(?:(?:[A-Za-z]:|/[a-z])[\\/]+' + ($segments -join '[\\/]+') + '|~[\\/]+projects)'
$pathPattern = "($homePattern[\\/]+(?:\.worktrees[\\/]+)?)$oldName(?![\w-])"

# Stdout lines of a native command; stderr is dropped, callers check $LASTEXITCODE.
function Read-Native([string]$Exe, [string[]]$Arguments) {
  $ErrorActionPreference = 'Continue'
  & $Exe @Arguments 2>$null
}

function Test-Under([string]$Path, [string]$Parent) {
  "$Path\".StartsWith("$Parent\", [StringComparison]::OrdinalIgnoreCase)
}

# Where a path of the old layout is now: itself, or its counterpart after a move.
function Resolve-Moved([string]$Path) {
  if (Test-Path -LiteralPath $Path) { return $Path }
  foreach ($pair in @(@($oldTrees, $newTrees), @($oldMain, $newMain))) {
    if (Test-Under $Path $pair[0]) { return $pair[1] + $Path.Substring($pair[0].Length) }
  }
  return $Path
}

function ConvertTo-NewPath([string]$Path) {
  foreach ($pair in @(@($oldTrees, $newTrees), @($oldMain, $newMain))) {
    if (Test-Under $Path $pair[0]) { return $pair[1] + $Path.Substring($pair[0].Length) }
  }
  return $Path
}

function Get-Worktrees([string]$Main) {
  $lines = @(Read-Native $git @('-C', $Main, 'worktree', 'list', '--porcelain'))
  if ($LASTEXITCODE -ne 0) { throw "git worktree list failed in $Main" }
  $lines | Where-Object { $_ -like 'worktree *' } | ForEach-Object { $_.Substring(9).Replace('/', '\') }
}

function Repair-Worktrees([string]$Main) {
  $linked = @(Get-Worktrees $Main | ForEach-Object { ConvertTo-NewPath $_ } |
      Where-Object { $_ -ne $newMain -and (Test-Path -LiteralPath $_) })
  $code = Invoke-Native $git (@('-C', $Main, 'worktree', 'repair') + $linked) $Main
  if ($code -ne 0) { throw "git worktree repair failed (exit $code)" }
}

function Get-DirtyBlockers([string]$Main) {
  foreach ($listed in Get-Worktrees $Main) {
    $tree = Resolve-Moved $listed
    if (-not (Test-Path -LiteralPath $tree)) { "worktree missing: $tree (git worktree prune?)"; continue }
    $status = @(Read-Native $git @('-C', $tree, 'status', '--porcelain'))
    if ($LASTEXITCODE -ne 0) { "worktree does not resolve: $tree" }
    elseif ($status.Count) { "dirty worktree ($($status.Count) entries): $tree" }
  }
}

function Get-ProcessBlockers {
  $all = @(Get-CimInstance Win32_Process)
  $mine = @{}
  $id = [int]$PID
  while ($id -and -not $mine.ContainsKey($id)) {
    $mine[$id] = $true
    $id = [int]($all | Where-Object ProcessId -eq $id | Select-Object -First 1 -ExpandProperty ParentProcessId)
  }
  $all | Where-Object { -not $mine.ContainsKey([int]$_.ProcessId) -and $_.CommandLine -match $pathPattern } |
    ForEach-Object { "process $($_.ProcessId) $($_.Name) uses the old path" }
}

function Get-CodexBlockers {
  $records = Join-Path $ClaudeHome 'codex-jobs\records'
  if (-not (Test-Path -LiteralPath $records)) { return }
  # Older records are leftovers of dead launchers, not running jobs.
  Get-ChildItem -LiteralPath $records -Recurse -Filter '*.json' |
    Where-Object { $_.LastWriteTime -gt (Get-Date).AddHours(-24) } | ForEach-Object {
      $text = [IO.File]::ReadAllText($_.FullName)
      if ($text -match '"state":\s*"(queued|running)"' -and $text -match ('"repo":\s*"[^"]*' + $pathPattern)) {
        "Codex job not finished: $($_.FullName)"
      }
    }
}

function Get-RemoteBlockers([string]$HostName, [string]$Journal) {
  $body = @"
`$ProgressPreference = 'SilentlyContinue'
`$state = @{}
`$stream = New-Object IO.FileStream('$Journal', 'Open', 'Read', 'ReadWrite')
`$reader = New-Object IO.StreamReader(`$stream)
while (`$null -ne (`$line = `$reader.ReadLine())) {
  if (`$line.Contains('"type":"submitted"') -and `$line.Contains('"projectId":"$oldName"')) {
    `$job = (`$line | ConvertFrom-Json).job; `$state[`$job.id] = `$job.state
  } elseif (`$line.Contains('"type":"state"') -and `$line -match '"jobId":"([^"]+)"') {
    `$id = `$Matches[1]
    if (`$state.ContainsKey(`$id) -and `$line -match '"state":"([a-z]+)"') { `$state[`$id] = `$Matches[1] }
  }
}
`$state.GetEnumerator() | Where-Object { `$_.Value -notin 'succeeded','failed','cancelled','interrupted' } | ForEach-Object { 'JOB ' + `$_.Key + ' ' + `$_.Value }
'CHECKED ' + `$state.Count
"@
  $encoded = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($body))
  $lines = @(Read-Native 'ssh' @('-o', 'BatchMode=yes', '-o', 'ConnectTimeout=10', $HostName,
      "powershell -NoProfile -NonInteractive -EncodedCommand $encoded"))
  $checked = @($lines | Where-Object { $_ -like 'CHECKED *' })
  if ($LASTEXITCODE -ne 0 -or -not $checked) { return "cannot read the job journal on $HostName" }
  Write-Log "  $HostName journal: $($checked[0].Substring(8)) $oldName job(s) on record."
  $lines | Where-Object { $_ -like 'JOB *' } | ForEach-Object { "$HostName job not finished: $($_.Substring(4))" }
}

# Tracked and untracked (not ignored) files naming the old path, plus known ignored local configs.
function Get-ConfigHits {
  $repos = @(Get-ChildItem -LiteralPath $ProjectsHome -Directory |
      Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName '.git') } | ForEach-Object FullName)
  if (Test-Path -LiteralPath (Join-Path $ClaudeHome '.git')) { $repos += $ClaudeHome }
  $local = @(
    (Join-Path $LocalAppData 'anu-mcp\folkvangr.json'),
    (Join-Path $ClaudeHome 'settings.local.json')
  )
  $local += @(Get-ChildItem -Path (Join-Path (Split-Path -Parent $ClaudeHome) '.codex*\config.toml') -Force -ErrorAction SilentlyContinue |
      ForEach-Object FullName)
  foreach ($repo in $repos) {
    $own = @($oldMain, $newMain) -contains $repo
    foreach ($rel in @(Read-Native $git @('-C', $repo, 'grep', '--untracked', '-I', '-i', '-l', '-P', $pathPattern))) {
      # This script and its test name the old folder on purpose.
      if ($own -and $rel -like 'scripts/release/rename-folder*') { continue }
      $history = $rel -like 'docs/*' -and $repo -ne $ClaudeHome
      [pscustomobject]@{ Repo = $repo; File = (Join-Path $repo $rel.Replace('/', '\')); History = $history }
    }
    $local += Join-Path $repo '.claude\settings.local.json'
  }
  foreach ($file in ($local | Select-Object -Unique)) {
    if ((Test-Path -LiteralPath $file) -and [IO.File]::ReadAllText($file) -match $pathPattern) {
      [pscustomobject]@{ Repo = $null; File = $file; History = $false }
    }
  }
}

function Write-Utf8([string]$Path, [string]$Text) {
  $bytes = [IO.File]::ReadAllBytes($Path)
  $bom = $bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF
  [IO.File]::WriteAllText($Path, $Text, (New-Object Text.UTF8Encoding($bom)))
}

function Get-ClaudeKey([string]$Path) { $Path -replace '[^A-Za-z0-9]', '-' }

# Registers the new folder through anu-mcp's own CLI, then drops the old mapping (its folders are gone).
function Update-AnuMapping {
  $root = Join-Path $LocalAppData 'anu-mcp'
  $node = (Get-Content -LiteralPath (Join-Path $root 'current.json') -Raw | ConvertFrom-Json).node
  $out = @(Read-Native $node @((Join-Path $root 'bin\anu.cjs'), 'ensure-project', '--dir', $newMain))
  $code = $LASTEXITCODE
  $out | ForEach-Object { Write-Log "  $_" }
  if ($code -ne 0) { throw "anu ensure-project failed (exit $code)" }
  $file = Join-Path $root 'config.json'
  $config = Get-Content -LiteralPath $file -Raw | ConvertFrom-Json
  $config.projects = @($config.projects | Where-Object id -ne $oldName)
  Write-Utf8 $file (($config | ConvertTo-Json -Depth 8) + "`n")
  Write-Log "  Removed the $oldName mapping from $file."
}

$mode = if ($Apply) { 'apply' } else { 'dry run' }
Write-Log "Rename folder $oldMain to $newMain ($mode)."

foreach ($cwd in @((Get-Location).ProviderPath, [Environment]::CurrentDirectory)) {
  foreach ($dir in $oldMain, $oldTrees, $newMain, $newTrees) {
    if (Test-Under $cwd $dir) { Complete-OwnerRun 1 "This process is inside $dir. Run from elsewhere." }
  }
}
foreach ($pair in @(@($oldMain, $newMain), @($oldTrees, $newTrees))) {
  if ((Test-Path -LiteralPath $pair[0]) -and (Test-Path -LiteralPath $pair[1])) {
    Complete-OwnerRun 1 "Both $($pair[0]) and $($pair[1]) exist; merge them by hand."
  }
}
$main = Resolve-Moved $oldMain
if (-not (Test-Path -LiteralPath (Join-Path $main '.git'))) { Complete-OwnerRun 1 "No git checkout at $oldMain or $newMain." }

# A half-finished move leaves worktrees broken, so repair before judging them.
if ($Apply -and $main -eq $newMain) { Repair-Worktrees $main }

Write-Log 'Checks: dirty worktrees, processes and jobs.'
$blockers = @(Get-DirtyBlockers $main) + @(Get-ProcessBlockers) + @(Get-CodexBlockers)
if (-not $SkipRemote) {
  $blockers += @(Get-RemoteBlockers 'anu' 'G:\anu-mcp-ci\journal.ndjson')
  $blockers += @(Get-RemoteBlockers 'folkvangr' 'C:\ci\anu-queue\state\journal.ndjson')
}
$blockers = @($blockers | Where-Object { $_ })
foreach ($blocker in $blockers) { Write-Log "  BLOCKER: $blocker" }
if (-not $blockers) { Write-Log '  None.' }
if ($Apply -and $blockers) { Complete-OwnerRun 1 "$($blockers.Count) blocker(s); nothing was moved or edited." }

$would = if ($Apply) { '' } else { 'would ' }
Write-Log 'Step 1: move the folders and repair worktrees.'
foreach ($pair in @(@($oldMain, $newMain), @($oldTrees, $newTrees))) {
  if (-not (Test-Path -LiteralPath $pair[0])) { Write-Log "  Already moved or absent: $($pair[0])"; continue }
  Write-Log "  ${would}move $($pair[0]) to $($pair[1])"
  if ($Apply) { [IO.Directory]::Move($pair[0], $pair[1]) }
}
foreach ($tree in Get-Worktrees (Resolve-Moved $oldMain) | Select-Object -Skip 1) {
  Write-Log "  ${would}repair worktree $(ConvertTo-NewPath $tree)"
}
if ($Apply) {
  Repair-Worktrees $newMain
  foreach ($tree in Get-Worktrees $newMain) {
    $common = "$(Read-Native $git @('-C', $tree, 'rev-parse', '--path-format=absolute', '--git-common-dir'))".Replace('/', '\')
    if ($LASTEXITCODE -ne 0 -or $common -ne (Join-Path $newMain '.git')) { throw "worktree does not resolve: $tree" }
  }
  Write-Log '  Every worktree resolves.'
}

Write-Log 'Step 2: rewrite config naming the old folder.'
$dirtied = @{}
foreach ($hit in @(Get-ConfigHits)) {
  if ($hit.History) { Write-Log "  Left (docs history): $($hit.File)"; continue }
  Write-Log "  ${would}edit $($hit.File)"
  if ($hit.Repo) { $dirtied[(ConvertTo-NewPath $hit.Repo)] = $true }
  if ($Apply) {
    $text = [IO.File]::ReadAllText($hit.File)
    Write-Utf8 $hit.File ([regex]::Replace($text, $pathPattern, "`${1}$newName", 'IgnoreCase'))
  }
}
foreach ($repo in $dirtied.Keys) { Write-Log "  ${would}leave uncommitted changes in $repo" }

Write-Log 'Step 3: copy the Claude memory folder (the old one stays).'
$oldMemory = Join-Path $ClaudeHome "projects\$(Get-ClaudeKey $oldMain)"
$newMemory = Join-Path $ClaudeHome "projects\$(Get-ClaudeKey $newMain)"
if (-not (Test-Path -LiteralPath $oldMemory)) {
  Write-Log "  Nothing at $oldMemory"
} else {
  $copied = 0
  foreach ($file in Get-ChildItem -LiteralPath $oldMemory -Recurse -File -Force) {
    $target = $newMemory + $file.FullName.Substring($oldMemory.Length)
    if (Test-Path -LiteralPath $target) { continue }
    $copied++
    if ($Apply) {
      New-Item -ItemType Directory -Path (Split-Path -Parent $target) -Force | Out-Null
      Copy-Item -LiteralPath $file.FullName -Destination $target
    }
  }
  Write-Log "  ${would}copy $copied file(s) from $oldMemory to $newMemory"
}

Write-Log 'Step 4: ANU mapping on this PC.'
if ($SkipRemote) {
  Write-Log '  Skipped (-SkipRemote).'
} else {
  Write-Log "  ${would}register $newMain on ANU as '$newName' (anu ensure-project) and remove the '$oldName' mapping."
  if ($Apply) { Update-AnuMapping }
}

Write-Log 'Left for others (not done by this script):'
Write-Log "  Folkvangr: commit the anu-mcp edits, then 'npm run build' and, with CI idle, reinstall the queue:"
Write-Log "    powershell -NoProfile -ExecutionPolicy Bypass -File $ProjectsHome\anu-mcp\scripts\folkvangr\queue.ps1 -Remove"
Write-Log "    powershell -NoProfile -ExecutionPolicy Bypass -File $ProjectsHome\anu-mcp\scripts\folkvangr\queue.ps1 -Apply -RotateRunnerCredential"
Write-Log "  Command Deck: '$newName' appears by itself. In the UI, restore the old rail group, order or alias;"
Write-Log "    old '$oldName' conversations stay on disk under the old name. Re-point any schedule naming '$oldName'."
Write-Log "  ANU keeps G:\$oldName-ci, -runner and -validate; the first sync of '$newName' is a cold, full push."
Write-Log "  Kept: application ID, signing profile '$oldName', signing key, Folkvangr project ID '$oldName'."
Complete-OwnerRun 0
