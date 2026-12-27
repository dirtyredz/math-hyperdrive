---
id: dk-f987fad0
type: feature
created: 2026-12-25
status: done
since: 2026-12-27
area:
priority: P1
rank: y
parent:
fixes: []
blocked_by: []
relates: []
---
# Rank-and-grade progression: start at Cadet (kindergarten), promote by questions completed, many more levels


## Owner asks (verbatim)

| Owner's words | Real-data check |
| --- | --- |
| "there is also only 6 levels, we need much more and everyone should start as a cadet (kinderkarten) and after x amount of math questions completed you can move up to the next level which raises your rank (grade)" | On the installed app, a new player starts at Cadet (kindergarten), and completing the set number of questions raises the rank. |
| "Higher grades should have a mix of the stuff beneath you, and the next level shouldent all be a tougher question it should all grade upwards on a curve." | Generated questions at a higher grade include earlier material, and difficulty rises smoothly without jumps. |

Relayed by Skippy on 2026-12-25.

Sets product direction: plan first (Astra, plan only), trim, then Chosen scope, then owner approval. Nothing is built until the plan is approved. The plan must cover: ranks mapped to grades from Cadet (kindergarten) and how far up; many more levels than today's 6; promotion threshold and whether accuracy counts; mix-in of earlier material; a smooth difficulty curve inside a level; migration of existing players and scores (per-player rank, local profiles from v0.1.4); a curriculum source benchmarked against 2 to 3 kids' math apps; UI changes with phone and board mockups. Planning starts after v0.1.5 ships.

## Notes

### 2026-12-27T23:44:46.939Z · resolved · agent

Closed 2026-12-27: shipped v0.1.9 (ba08e56). RankCatalog.kt has 52 ranks: Cadet (K) then grades 1-12, stages I-IV; 36 questions per rank, review mix, rules 2. Emulator validation passed; signed upgrade kept pilots and scores. No owner-device check of earned promotion. Extras: dk-407e0957.
