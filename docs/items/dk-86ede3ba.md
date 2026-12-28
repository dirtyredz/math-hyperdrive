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
