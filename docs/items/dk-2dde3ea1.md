---
id: dk-2dde3ea1
type: task
created: 2026-12-25
status: verify
since: 2026-12-28
area:
priority: P2
rank: t
parent:
fixes: []
blocked_by: []
relates: []
---
# Astro Math: split SpaceArt and group round packages under game/

From the S1 structure review. SpaceArt.kt owns canvas adapter, primitives, scenery, effects, Tempo art and button visuals: split before the S2 games reuse it. Consider grouping cockpit/, learning/, results/ under game/ (tests and STRUCTURE.md mirror).

Package regrouping dropped by the Chosen scope of docs/plans/2026-12-28-tidy-batch.md: churn without removing a dependency. The rest of this item is what verify covers.

## Notes

### 2026-12-28T16:53:48.743Z · open · agent

ANU fastCheck and androidDebug passed on 176bbde. The lead still needs to run the installed debug APK check in the tidy batch plan.
