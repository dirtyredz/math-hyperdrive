---
id: dk-f998ca1c
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P2
rank: zz
parent:
fixes: []
blocked_by: []
relates: []
---
# Delete emulator disks after validator runs and clear old ANU run folders


G:\astro-math-validate on ANU grew about 21 GB in two days (2026-12-25 and 26): each emulator run keeps a disk of about 4 GB.

- Validator and diagnosis runs delete their AVD disks when they finish, keeping reports and evidence only.
- After the v0.1.9 validators finish, clear the old 12-25/26 run folders, keeping report files only.
- Never touch a work or slot folder that has a .anu-workspace.json, or any other project folder.
