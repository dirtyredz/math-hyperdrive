---
id: dk-eab025d7
type: task
created: 2026-12-26
status: todo
since: 2026-12-26
area:
priority: P3
rank: zw
parent:
fixes: []
blocked_by: []
relates: []
---
# Define correction step captions with the worked steps


From the v0.1.9 review lenses (abstraction and componentization, P2).

`src/android/app/src/main/kotlin/com/dirtyredz/astromath/learning/CorrectionView.kt` rebuilds each step caption from the step index and expression fields, duplicating the order in `math/Problem.kt`. Reordering steps can attach the wrong instruction. Carry caption and equation together in each step.
