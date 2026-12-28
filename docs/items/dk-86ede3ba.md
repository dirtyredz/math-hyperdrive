---
id: dk-86ede3ba
type: task
created: 2026-12-27
status: todo
since: 2026-12-27
area:
priority: P3
rank: zzzzy
parent:
fixes: []
blocked_by: []
relates: []
---
# Math Hyperdrive: move the ANU runner off astro-math names and delete old ANU folders


Left after the rename (dk-81950d0c). On ANU: the runner anu-astro-math (service actions.runner.dirtyredz-astro-math.anu-astro-math, account am-ci) lives in G:\astro-math-runner; moving it needs a new elevated registration (scripts/ci-runner/setup-runner.ps1) and a green tag run afterwards. G:\astro-math-ci and G:\astro-math-validate are leftovers from the old name (math-hyperdrive-ci is in use). After a release has run on the math-hyperdrive-ci label, remove the old astro-math-ci runner label.

Checked on ANU 2026-12-28: the runner service is running as above with both labels; G:\astro-math-ci is already gone; G:\astro-math-validate remains (evidence reports kept by dk-f998ca1c). Releases through v0.1.23 ran on math-hyperdrive-ci.

What's left: Run scripts/ci-runner/remove-old-names.ps1 -Apply (removes only the astro-math-ci label; -DryRun passed). G:\astro-math-validate is kept (dk-f998ca1c evidence). Moving G:\astro-math-runner and renaming the runner and service still needs an elevated re-registration and a green tag run.
