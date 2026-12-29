---
id: dk-dd740c5d
type: feature
created: 2026-12-29
status: done
since: 2026-12-29
area:
priority: P1
rank: zzzzn
parent:
fixes: []
blocked_by: []
relates: [dk-a4f80b90]
---
# Freight Snake: tap a square next to the truck to move it


Owner play check of 0.1.27 (Mailbox, 2026-12-29), verbatim: "Make taping a square next to the truck also move it".

Acceptance: tapping a board square directly up, down, left or right of the truck moves it there, exactly as a swipe in that direction would. Diagonal, distant and off-board taps do not move it. Swipe from anywhere and Pause are unchanged.

## Validation

Metric: share of legal squares next to the truck that move it when tapped, plus diagonal and distant taps, swipe, Pause tap, trace-back undo, delivery and score.
Method: same driver on the baseline and candidate APK on an emulator, Motion ON.
Target: every legal adjacent tap moves one step; diagonal and distant taps do nothing; the rest unchanged.
Baseline: v0.1.27 (measured 2026-12-29, three runs): 0 of 7 adjacent taps move the truck; diagonal, distant and off-board taps do nothing; swipe 6/6 start points; Pause and trace-back undo work; score 60 (.tmp/validate-dd740c5d/measured.json).

## Owner asks (verbatim)

| Owner words | Slice | Real-data check |
| --- | --- | --- |
| "Make taping a square next to the truck also move it" | Tap input in Freight Snake | Emulator compare v0.1.27 against the candidate |

Built: ANU fastCheck and androidDebug passed on 8982785. Validator compare PASS (bf2a3b8 vs 8982785, Folkvangr): adjacent taps 0/21 before, 21/21 after; invalid taps, swipe, Pause, undo, delivery and score unchanged.
Sign-off found a double-tap overshoot, fixed in fd81421. Validator compare PASS again (bf2a3b8 vs fd81421, Folkvangr): adjacent taps 0/21 before, 21/21 after; double tap stops on the tapped square with no delivery.
Owner check of 0.1.28 (Mailbox answer, 2026-12-29), "How does tapping feel?": "Feels right".

## Notes

### 2026-12-29T16:24:57.921Z · resolved · agent

Pending: owner play check of tap-to-move in 0.1.28.
