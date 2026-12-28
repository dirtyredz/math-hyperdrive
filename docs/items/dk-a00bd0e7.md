---
id: dk-a00bd0e7
type: task
created: 2026-12-26
status: verify
since: 2026-12-28
area:
priority: P3
rank: zzn
parent:
fixes: []
blocked_by: []
relates: []
---
# 0.1.10 lens follow-ups: shop state holder, shared drawing primitives, package grouping

Larger P2 structure findings from the 0.1.10 review lenses (candidate 31821f9). Fold into the full structural review dk-fa45d771.

- GameViewModel.kt:96: shop preview/confirm/save flow lives in the app view model and ShopScreen infers buy vs equip from ownership. Direction: a shop state holder owns the flow and active action.
- shop/SidekickArt.kt:5 and cockpit/FlightCanvas.kt:8 form a dependency cycle. Direction: move shared drawing primitives below both.
- Kotlin source root now has 14 immediate children. Direction: consider grouping hangar and flight packages.

Package regrouping dropped by the Chosen scope of docs/plans/2026-12-28-tidy-batch.md: churn without removing a dependency. The rest of this item is what verify covers.

## Notes

### 2026-12-28T16:53:50.009Z · open · agent

ANU fastCheck and androidDebug passed on 176bbde. The lead still needs to run the installed debug APK check in the tidy batch plan.
