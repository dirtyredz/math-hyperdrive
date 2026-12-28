<#
.SYNOPSIS
  Removes the old `astro-math-ci` runner label and ANU's G:\astro-math-validate folder. Run from Valhalla.
.DESCRIPTION
  Dry run unless -Apply. Touches nothing else: the runner, its service and G:\astro-math-runner stay.
  Needs `gh` signed in and `ssh anu`.
#>
[CmdletBinding()]
param([switch]$DryRun, [switch]$Apply)
$ErrorActionPreference = 'Stop'
trap { Write-Host $_.Exception.Message; Write-Host 'FAILED'; exit 1 }

$repo = 'dirtyredz/math-hyperdrive'
$label = 'astro-math-ci'
$folder = 'G:\astro-math-validate'
$dry = $DryRun -or !$Apply
$log = Join-Path $PSScriptRoot '.tmp\remove-old-names.log'
New-Item -ItemType Directory -Force (Split-Path -Parent $log) | Out-Null
Set-Content $log "remove-old-names $(if ($dry) { 'DRY RUN' } else { 'APPLY' })"
function Write-Log([string]$m) { Write-Host $m; Add-Content $log $m }

$runners = gh api "repos/$repo/actions/runners" | ConvertFrom-Json
if ($LASTEXITCODE) { throw 'Could not list runners' }
$id = ($runners.runners | Where-Object { $_.labels.name -contains $label }).id
if (!$id) { Write-Log "label $label already gone" }
elseif ($dry) { Write-Log "would remove label $label from runner $id" }
else {
    gh api -X DELETE "repos/$repo/actions/runners/$id/labels/$label" --silent
    if ($LASTEXITCODE) { throw 'Could not remove the label' }
    Write-Log "removed label $label from runner $id"
}

$remote = "if (!(Test-Path '$folder')) { 'folder already gone' } elseif (`$$dry) { 'would delete $folder' } " +
    "else { Remove-Item -LiteralPath '$folder' -Recurse -Force -ErrorAction Stop; 'deleted $folder' }"
$encoded = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes("`$ProgressPreference='SilentlyContinue'; $remote"))
$result = ssh -o BatchMode=yes anu "powershell -NoProfile -EncodedCommand $encoded"
if ($LASTEXITCODE) { throw 'ANU step failed' }
Write-Log ($result -join "`n")
Write-Log 'OK'
