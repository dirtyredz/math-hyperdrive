---
id: dk-e20be9b4
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P3
rank: zzt
parent:
fixes: []
blocked_by: []
relates: []
---
# Give patrol launch, input, frame timing and cues their own controller

session/GameViewModel.kt:184 owns routing, pilot load, preferences, patrol launch, flight timing, audio cues and save retries; CockpitScreen reaches flight input two ways (view model and engine). Direction: a patrol controller owns flight; the view model handles navigation and saves. Related: dk-a00bd0e7 (shop state holder).

Size: L. From the 2026-12-26 baseline review (dk-fa45d771).
