---
id: dk-bebd1f65
type: feature
created: 2026-12-28
status: todo
since: 2026-12-28
area:
priority: P1
rank: zzz
parent:
fixes: []
blocked_by: []
relates: []
---
# Reactor Repair: countdown to meltdown with 6-stage reactor redesign (owner approval before build)


Owner ask, 2026-12-28 11:07 AM CT (relayed by Skippy), verbatim: "reactor repair, needs to have a coutndown to the reactor exploding and getting progressivly worse, each correct answer adds time  until it explodes with a peice of the reactor visiably being fixed, redesign the reactor with these 6 stages so i can approve it."

Acceptance:
- Mockup of 6 reactor stages, near-explosion to fully repaired, phone size, current art style, plus a countdown UI frame, published to the review page.
- Each correct answer visibly fixes a piece and adds time; the reactor worsens as the countdown runs down.
- The owner approves the mockup before any game code.

## Notes

### 2026-12-28T17:13:29.271Z · open · agent

Mockups published 2026-12-28: https://dirtyredz.com/review/astro-math/20261228T171316816Z-reactor-meltdown/ (branch work/dk-bebd1f65/smock, 5a004dd). Proposed 30 s start, +8 s per correct answer. Waiting for owner approval via Skippy; no game code until then. Before merging the branch, register export.mjs with knip.
