<#
.SYNOPSIS
  Rename the GitHub repository to math-hyperdrive and point origin at it (dk-81950d0c).

.DESCRIPTION
  Run at release time, after the code using the new name is on origin/main and before the tag.
  Steps: check the code, rename on GitHub, update origin (all worktrees share it), check the ANU
  runner, print the signing-profile follow-up. Safe to re-run: finished steps are skipped.
  The runner, its label, G:\ paths, app ID and signing items keep their names.

  Exit codes: 0 done (or dry run completed), 1 a prerequisite is missing, 2 a step failed.

.PARAMETER DryRun
  Change nothing; only read from git and GitHub and print each step.
#>
[CmdletBinding()]
param([switch]$DryRun)
Set-StrictMode -Version 2.0
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '..\owner\owner-run.ps1')
Initialize-OwnerRun 'rename-repo'
trap { Complete-OwnerRun 2 $_.Exception.Message }

$owner = 'dirtyredz'
$old = 'astro-math'
$new = 'math-hyperdrive'
$runnerName = 'anu-astro-math'

$git = Find-Tool 'git'
$gh = Find-Tool 'gh'
if (-not $git -or -not $gh) { Complete-OwnerRun 1 'git and gh must be on PATH.' }

# Stdout lines of a native command; stderr is dropped, callers check $LASTEXITCODE.
function Read-Native([string]$Exe, [string[]]$Arguments) {
  $ErrorActionPreference = 'Continue'
  & $Exe @Arguments 2>$null
}

$mode = if ($DryRun) { 'dry run' } else { 'execute' }
Write-Log "Rename $owner/$old to $owner/$new ($mode)."

Write-Log 'Step 1: the release code already uses the new name.'
$paths = @('.github', 'src', 'scripts')
foreach ($ref in 'HEAD', 'origin/main') {
  $stale = @(Read-Native $git @('-C', $script:RepoRoot, 'grep', '-l', "$owner/$old", $ref, '--', $paths[0], $paths[1], $paths[2]))
  if ($LASTEXITCODE -gt 1) { Complete-OwnerRun 1 "git grep failed on $ref." }
  $current = @(Read-Native $git @('-C', $script:RepoRoot, 'grep', '-l', "$owner/$new", $ref, '--', '.github/workflows', 'src/android'))
  if (-not $stale -and $current) { Write-Log "  $ref uses $owner/$new."; continue }
  $problem = "$ref does not yet use $owner/$new (merge and push the branch first)."
  if (-not $DryRun -or $ref -eq 'HEAD') { Complete-OwnerRun 1 $problem }
  Write-Log "  WARNING: $problem A real run stops here."
}

Write-Log "Step 2: rename the GitHub repository."
# The API follows rename redirects, so asking for the old name reports the current one.
$name = "$(Read-Native $gh @('api', "repos/$owner/$old", '--jq', '.name'))"
if ($LASTEXITCODE -ne 0) { Complete-OwnerRun 1 "gh cannot read $owner/$old (check gh auth status)." }
if ($name -eq $new) {
  Write-Log '  Already renamed.'
} elseif ($DryRun) {
  Write-Log "  DRY RUN: would run 'gh repo rename $new --repo $owner/$old --yes'."
} else {
  $code = Invoke-Native $gh @('repo', 'rename', $new, '--repo', "$owner/$old", '--yes')
  if ($code -ne 0) { Complete-OwnerRun 2 "gh repo rename failed (exit $code)." }
}

Write-Log 'Step 3: update the origin URL (shared by all worktrees).'
$url = "$(Read-Native $git @('-C', $script:RepoRoot, 'remote', 'get-url', 'origin'))"
$newUrl = $url -replace "$owner/$old(\.git)?$", "$owner/$new.git"
if ($url -match "$owner/$new(\.git)?$") {
  Write-Log "  Already $url"
} elseif ($newUrl -eq $url) {
  Complete-OwnerRun 1 "Unexpected origin URL: $url"
} elseif ($DryRun) {
  Write-Log "  DRY RUN: would change origin from $url to $newUrl"
} else {
  $code = Invoke-Native $git @('remote', 'set-url', 'origin', $newUrl)
  if ($code -ne 0) { Complete-OwnerRun 2 "git remote set-url failed (exit $code)." }
}

$repo = if ($DryRun -and $name -ne $new) { "$owner/$old" } else { "$owner/$new" }
Write-Log "Step 4: runner $runnerName is online on $repo."
$runners = @(Read-Native $gh @('api', "repos/$repo/actions/runners", '--jq', '.runners[] | [.name, .status] | @tsv'))
if ($LASTEXITCODE -ne 0) { Complete-OwnerRun 2 "gh cannot list runners of $repo." }
if ($runners -notcontains "$runnerName`tonline") { Complete-OwnerRun 2 "$runnerName is not online on $repo." }
Write-Log '  Online.'

Write-Log "Step 5 (follow-up, not done here): in onepassword-vault's Android signing profile ""$old"","
Write-Log "  change githubRepo to $owner/$new before signing the next release."
Complete-OwnerRun 0
