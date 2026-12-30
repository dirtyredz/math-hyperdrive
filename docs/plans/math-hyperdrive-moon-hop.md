# Math Hyperdrive · S2b Moon Hop (dk-32ca5b8d)

## Owner asks (verbatim)

From [S2](astro-math-s2.md). The original acceptance checks span several slices.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 2 | "ensure it works for vertical devices like the board and phones not wide like desktops for which the game was originally made." - owner, same brief | All S2 | Complete actual rounds one-handed on the phone and standing at the mounted 22-inch board without rotating, stretching or obscuring answers. | kept |
| 8 | "There were levels designed for being on the moon aswell" - owner, 2026-12-25 ~1:27 PM CT, relayed by Skippy | S2b | A family member plays a moon-surface level that controls differently from the flight levels and completes it on the phone and the board. | kept |
| 10 | "Graphics look good but we're missing the mark on some of the originalty. Able to choose different style games and playing from inside a ship" - owner, 2026-12-25 ~1:45 PM CT, relayed by the supervisor | S2-L, S2-B, S2a–d | A family member enters the ship, chooses and plays each of five distinct games, returns to the hub and pilots the shooter through a first-person cockpit. The owner reviews the experience on both devices. | kept |
| 21 | "This menu is confusing I don't know if it's on or off I'm also not hearing any sound or sound" - owner, S1 playtest 2026-12-25, relayed by Skippy | All S2 | Change Sound and Motion in the locker and pause menu during real play. Confirm clear ON/OFF states and corresponding behaviour. | kept |

Keep the [shared arcade and earned-rank asks](math-hyperdrive-planet-catch.md#owner-asks-verbatim)
from Planet Catch, including gradual review through Grade 12. Asteroid timing applies to flight.

## Chosen scope

**Owner approval** “Approve screens + one question overhead (recommended)”, Mailbox 2026-12-27,
operation c85fe1a9-df7f-4108-8caf-0731d338069a. This supersedes the paired equation
platforms in S2b. Implementation and installed checks are tracked in dk-fd4c0f5c.

Open the [phone storyboard](../mockups/exports/moon/overview.png)
and compare [board](../mockups/exports/moon/board-play.png) and [compact](../mockups/exports/moon/compact-play.png).
Enter through the lunar airlock beside the cargo hatch. Take the active pilot, suit and
sidekick outside for six low-gravity hops. Keep Play and Switch → Fly on Sum Patrol.
Leave the rank meter, Shop, Locker and Device bests in place. Play offline at any rank.

### Approved play

| Question | Decision | Reason |
|---|---|---|
| What goes on the rocks? | Put one ranked problem overhead and three possible answers on the rocks at every level. | One readable problem per jump keeps the same workload through Grade 12. |
| How many targets? | Six successive questions. Collect one cell per resolved question. | The ranked slots can have six different answers. Forcing three pairs would change the mix. |
| How do I jump? | Drag from the boots to aim, release to hop. Snap to the chosen rock. | A child can plan a route without racing a clock or judging jump strength. |

### Why change the equation platforms?

The [original route](astro-math-action.md) and [S2b](astro-math-s2.md#s2b--moon-hop--essential)
ask for two matches per target. For a target of 5, rocks reading “2 + 3”, “1 + 3” and
“4 + 2” work. At higher ranks the pilot might have to solve three equations for x
or read three function definitions and inputs to pick one rock. Showing x as the
target also gives away the answer to the question the pilot was meant to solve.

Keep the target visible as the missing value. Show both lines of `RankedProblem.display(false)`
where needed. Use the three shuffled integer `choices` as large outlined numerals,
including the sign. Keep definitions, units and the unknown above the rocks.

| Prompt | Possible rock labels | Landing |
|---|---|---|
| 1 + 2 = ? | 2, 4, 3 | 3 |
| 24 km in 4 h / ? km in 1 h | 6, 5, 7 | 6 |
| 2x + 3 = −5 / x = ? | −3, −4, −5 | −4 |
| f(x) = x² + 2 / Find f(3) | 10, 12, 11 | 11 |
| log₂ 32 = ? | 6, 5, 4 | 5 |

Signed arithmetic, percentages, roots, affine functions, powers and missing exponents
use the same rule. Each rock fills the blank or gives the requested function value.

## What the pilot sees

- Freeze the pilot and earned level (1–52) at launch. Generate the route once with
  `ProblemGenerator.rankedPatrol(player.savedPatrols)`. Preserve review slots 1 and 4
  and the 0/0/1/3/4/4 introduction of new material. Each fork has three reachable
  rocks and exactly one solution. Keep rock positions and values through retries.
- Stand on cratered ground below three floating rocks. Drag a short distance up-left,
  up or up-right from the boots. Highlight the destination and preview a dotted arc.
  Change aim freely. Return to the boots or cancel to clear it. Platforms wait forever.
- Release with a selection to commit. Float along the arc and land on top. Ignore
  further input in flight. Submit the value to `RunEngine.answer` once at touchdown.
  A correct first landing earns 10. Fill a cell, reduce the remaining count and show
  the solved prompt. Recenter on that ledge as the next fork comes into view.
- A wrong landing earns zero. Bounce safely to the last foothold. Keep the count
  unchanged. Show the chosen value and dots for small sums and differences, otherwise
  the numbered `steps` from the same expression. For −3 above, subtract 3 from both
  sides to get 2x = −8, then divide by 2 to get x = −4.
- **Try again** repeats the fork. A correction collects the cell for zero points.
  After a second miss, mark the correct rock and show the solution. **Continue** takes
  the pilot there and fills that cell once without another attempt or points.

## Motion OFF and pause

Tap a rock to select or change it. Enable **Hop to [value]** only after selection.
Confirm to cut directly to the landing. Show still feedback and cut back on a miss.
Pause or background freezes the route. Cancel uncommitted drags. Keep Sound and Motion
ON/OFF visible. Switching motion mid-hop preserves the committed answer and settles it
once on resume. Back to hub before completion discards the round.

## Smallest build

1. Add the airlock in `hub/ShipHub.kt` and route through `MathApp` and the
   [Planet Catch](math-hyperdrive-planet-catch.md#smallest-build) session path.
   Carry `moon-hop` through launch, retry and replay. Reuse pause and completion.
2. In `moon/`, let MoonRoute supply hit areas and arcs to MoonEngine and MoonScreen.
   Wrap RunEngine for attempts and scoring. Draw lunar scenery in MoonArt and use
   the shared correction view. Keep all three choices reachable from every foothold.
3. Follow Catch for `six`, rules 2 and the same atomic receipt. Count six saved
   questions even after corrections. Six rounds across ranked games earn one rank
   until the cap. Include Moon Hop in shop earnings at one point per score point
   (0–60). Show score, pilot’s Moon Hop best for the launch grade, earnings and
   refreshed rank on Results. Keep Device bests on Sum Patrol. Offer **Play again**
   at the refreshed rank or **Back to hub**.

## Tests

- Check all 52 levels, review order, two-line prompts, signed choices, matching steps,
  one solution per fork, all jump directions and six cells even after assisted landings.
- Exercise aim changes, cancellation, late frames, pause mid-bounce, Motion changes,
  double taps, retry and reveal. Check one submission per landing and a 60-point cap.
- Mix stations across promotion. Verify pilot isolation, launch-grade bests, one credit
  after save retry, replay rank, early exit and unchanged flight and Catch controls.

## Validation

- Claim: Moon Hop is completable offline and credits the same ranked progress and shop points as the other stations.
- Metric: cells, attempts, saved rounds, shop balance, station bests and rank after each exit.
- Method: agent-driven on Folkvangr (-gpu host) with the installed candidate APK, a new pilot and no seeded saves or database edits. Aim, cancel and change rocks. Miss once and recover. Miss twice and Continue. Change Motion mid-hop. Leave one unfinished round from Pause. Finish a round in Motion OFF. Pause on a sixth success and background on a sixth reveal, then return to the hub. Restart offline and mix Moon Hop, Planet Catch and Sum Patrol to 36 saved questions. Replay after promotion.
- Runs: one sequence per candidate SHA.
- Target: six cells per completed route, no attempt from cancellation or Continue, 10 points per first hit only. No early-exit credit. Each resolved sixth saves once, adding six questions and shop points equal to score. Moon best stays separate from Device bests. Cadet II at exactly 36 questions and replay at level 2. Progress survives restart.
- Baseline: v0.1.14 has no Moon Hop. Physical phone and mounted portrait play remain separate family checks.
