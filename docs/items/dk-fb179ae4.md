---
id: dk-fb179ae4
type: task
created: 2026-12-26
status: done
since: 2026-12-27
area:
priority: P3
rank: zzw
parent:
fixes: []
blocked_by: []
relates: []
---
# Give patrol receipts, rank counts and bests one storage component

storage/GameDatabase.kt:119 owns migration, preferences, pilot selection and session assembly with receipts, rank counts and bests embedded. Direction: one component for receipts/ranks/bests, called inside the existing transactions. Related: dk-a8b3df86.

Size: M. From the 2026-12-26 baseline review (dk-fa45d771).
