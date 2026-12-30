# Math Hyperdrive · S2c Reactor Repair (dk-32ca5b8d)

## Owner asks (verbatim)

From [S2](astro-math-s2.md). The original acceptance checks span several slices.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 2 | "ensure it works for vertical devices like the board and phones not wide like desktops for which the game was originally made." - owner, same brief | All S2 | Complete actual rounds one-handed on the phone and standing at the mounted 22-inch board without rotating, stretching or obscuring answers. | kept |
| 10 | "Graphics look good but we're missing the mark on some of the originalty. Able to choose different style games and playing from inside a ship" - owner, 2026-12-25 ~1:45 PM CT, relayed by the supervisor | S2-L, S2-B, S2a–d | A family member enters the ship, chooses and plays each of five distinct games, returns to the hub and pilots the shooter through a first-person cockpit. The owner reviews the experience on both devices. | kept |
| 21 | "This menu is confusing I don't know if it's on or off I'm also not hearing any sound or sound" - owner, S1 playtest 2026-12-25, relayed by Skippy | All S2 | Change Sound and Motion in the locker and pause menu during real play. Confirm clear ON/OFF states and corresponding behaviour. | kept |
| A | "mockups approved; build depth = three sockets for arithmetic (sign, second number, answer), answer-only socket for advanced expressions" - owner approval, Needs You mh-reactor-repair-review-1227, 2026-12-27 9:10 PM CT, as relayed by Skippy | S2c | The installed build shows three sockets on arithmetic and one answer socket on every advanced expression. | kept |

Keep the [shared arcade and earned-rank asks](math-hyperdrive-planet-catch.md#owner-asks-verbatim)
from Planet Catch, including gradual review through Grade 12. Asteroid timing applies to flight.

[S2c](astro-math-s2.md#s2c--reactor-repair--essential) records the idea via Skippy on 2026-12-27.
The pilot moves numbers and operators to build an equation. The engine room, parts and wiring are original.

## Chosen scope

**Owner approved** (Needs You mh-reactor-repair-review-1227, 2026-12-27 9:10 PM CT, relayed by
Skippy): mockups and build depth, for 0.1.16. Implementation is tracked in dk-32ca5b8d. See the [phone storyboard](../mockups/exports/reactor/overview.png),
[22-inch portrait board](../mockups/exports/reactor/board-play.png) and [compact phone](../mockups/exports/reactor/compact-play.png).
Tap **Reactor Repair** under the ship’s two hatches. Play offline at any earned rank.
Keep Play and Switch → Fly on Sum Patrol, with the rank meter, Shop, Locker and Device bests intact.
Close six circuits to light the ship’s reactor. Each repair lights one segment above the equation.

### Build depth (decided)

**How much the pilot builds:** three sockets for arithmetic and
[one answer socket](../mockups/exports/reactor/phone-high.png) for every other expression.
Moving the units, function definition or exponent base could change the question.
Keeping them fixed lets a pilot read both lines and solve the exact ranked problem.

### Building a circuit

- Keep the first number and equals sign fixed. Start with empty Sign, Number and Answer
  sockets. Tap a chip to move it into its socket. Tap another in that column to swap it.
  Mark selected chips with checks. Show the whole short column so no scrolling or
  precise drag is needed. **Undo** reverses one edit, including **Reset** (clear all).
- **Constrain the pieces to one true equation.** Keep the generated operator, second
  operand and shuffled answer choices. Try adding one other sign and one other operand
  from the slot’s band. Enumerate every combination after each addition. Drop the extra
  if it creates any other truth, division by zero, a remainder or a negative beginner
  result. A column can have a single chip. Never replace the question or its choices.
- For 3 + 2, offer + or −, 1 or 2, and 6, 5 or 7. Only 3 + 2 = 5 works.
  Even 3 − 2 = 5 is a miss despite the 5. This keeps scoring and teaching tied to
  the original fact. Enable **Submit** for every complete row, including false ones.
  Only Submit costs an attempt. Waiting, editing, Undo and Reset are free.

### Ranked examples

Freeze the pilot and level (1–52). Call `ProblemGenerator.rankedPatrol(player.savedPatrols)`
once. Keep order, review slots 1 and 4, introductory pairs and the 0/0/1/3/4/4 ramp
across six rounds at each rank. Band 0 opens Cadet I. Use the expression in each slot,
so even a senior pilot may build arithmetic on review. Brackets show fitted pieces.

| Destination levels | Grade | Example repairs |
|---|---|---|
| 1–4 | K | 1 [+] [2] = [3] in the opening set, then 5 [−] [2] = [3] |
| 5–8 | 1 | 8 [+] [1] = [9], 12 [−] [3] = [9] |
| 9–12 | 2 | 15 [+] [10] = [25], 21 [−] [12] = [9] |
| 13–16 | 3 | 6 [×] [2] = [12], 12 [÷] [2] = [6] |
| 17–20 | 4 | 12 [×] [2] = [24], 72 [÷] [6] = [12] |
| 21–24 | 5 | 60 [÷] [10] = [6], 12 [×] [11] = [132] |
| 25–28 | 6 | 12 km in 2 h → [6] km in 1 h, 25% of 40 = [10] |
| 29–32 | 7 | 3 [+] [(−2)] = [1], (−6) [÷] [(−2)] = [3] |
| 33–36 | 8 | √81 = [9], 2x + 1 = −21 → x = [−11], 2(x + 2) = 0 → x = [−2] |
| 37–40 | 9 | f(x) = 2x + 1 → f(−3) = [−5] |
| 41–44 | 10 | f(x) = (x − 2)² + 3 → f(5) = [12] |
| 45–48 | 11 | 2⁵ = [32], 3⁴ = [81] |
| 49–52 | 12 | 2ˣ = 32 → x = [5], log₂ 32 = [5] |

Keep a negative sign attached to its number. For one socket, retain the wording and
notation of `display(false)`, including the definition and requested input. Fit one of
the three integer choices beside the requested value. Use the same edits and Submit.

### Feedback, motion and pause

- Lock on Submit. A first success lights the traces and earns 10. A miss earns zero.
  Show the submitted row alongside dots for small sums and differences or numbered
  `steps` for the original problem. For the rate above show 12 ÷ 2 = 6 then 6 km in 1 h.
  **Try again** reopens the same parts and draft. A correction lights the circuit for zero.
  A second miss reveals the fitted solution and lights the circuit. **Continue** advances
  without resubmitting. Advance once per resolution.
- Motion ON slides chips home and sends a pulse through the coils. OFF snaps to still
  states with the same labels and taps. Keep distinct 58 dp minimum hit areas within
  one-handed reach below the equation and within standing reach on the wall board.
  Elapsed time is informational only. No deadline, speed reward or shields.
- Pause or background freezes elapsed time and input. Preserve draft, Undo history,
  attempts and teaching across Resume and Sound or Motion ON/OFF changes. Leaving early
  discards the round. A resolved sixth saves once even on pause or background at reveal.

## Smallest build

1. Add the engine room in `hub/ShipHub.kt`. Route through `MathApp`, `GameViewModel`
   and `StationController` as for [Moon Hop](math-hyperdrive-moon-hop.md#smallest-build).
2. In `reactor/`, let EquationPuzzle constrain chips and ReactorEngine own edits.
   Pass the answer to `RunEngine.answer` for a true row and null for a false row.
   Keep the submitted row separately. Give the shared correction view a row heading
   so a wrong sign with a correct total never says “Time’s up!” or “0 too few”.
   Share hit areas between ReactorScreen and ReactorArt.
3. Use `reactor-repair`, `six`, rules 2. Retry the same receipt. Award six questions per
   save even with help, one rank per six mixed rounds until the cap and one shop point
   per score point (0–60). Show score, launch-grade Reactor Repair best for this pilot,
   earnings and refreshed rank on Results. Offer **Play again** at that rank or **Back to hub**.

## Tests

- Cover all bands, review order, signed and two-line layouts, exhaustive chip combinations,
  exact division, singleton columns, wrong operator with right total and matching teaching.
- Check free edits, Undo after Reset, incomplete rows, double taps, retry, reveal, pause,
  elapsed time, Motion changes, six resolutions, early exit and the 60-point cap.
- Mix stations across promotion, retry a sixth-answer save and replay. Verify one credit,
  independent pilots and grade bests, and unchanged Device bests and other stations.

## Validation

- Claim: Reactor Repair is completable offline and credits the same ranked progress and shop points as the other stations.
- Metric: circuits, attempts, saved rounds, shop balance, station bests and rank after each exit.
- Method: agent-driven on Folkvangr (-gpu host) with the installed candidate APK, a new pilot and no seeded saves or database edits. Edit, Undo and Reset before submitting. Miss once and recover. Miss twice and Continue. Change Motion mid-circuit. Leave one unfinished round from Pause. Finish a round in Motion OFF. Pause on a sixth success and background on a sixth reveal, then return to the hub. Restart offline and mix Reactor Repair, Moon Hop, Planet Catch and Sum Patrol to 36 saved questions. Replay after promotion. If ordinary play cannot reach an advanced level, unit tests cover the one-socket layout and the report says so.
- Runs: one sequence per candidate SHA.
- Target: six circuits per completed round, no attempt from edits or Continue, 10 points per first hit only, no early-exit credit, each resolved sixth saved once, Reactor Repair best separate from Device bests, Cadet II at exactly 36 questions, progress kept after restart.
- Baseline: v0.1.15 has no Reactor Repair. Physical phone and mounted portrait play remain separate family checks.
