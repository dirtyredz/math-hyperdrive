# Math Hyperdrive · S2a Planet Catch (dk-32ca5b8d)

## Owner asks (verbatim)

From [S2](astro-math-s2.md). The original acceptance checks span several slices.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "Start a new project, working on makeing a game like the old Math Blasters game," - owner, MVP brief, 2026-12-25 | S2-L, S2-B, S2a–d | A family member completes a mission and attempts another on the owner's phone. Review the running game and original artwork together. | kept |
| 2 | "ensure it works for vertical devices like the board and phones not wide like desktops for which the game was originally made." - owner, same brief | All S2 | Complete actual rounds one-handed on the phone and standing at the mounted 22-inch board without rotating, stretching or obscuring answers. | kept |
| 7 | "Also i want it to be a modern math blasters so millenial patents will get some nostalgia out of it" - owner, 2026-12-25 ~1:25 PM CT, relayed by Skippy | S2-L, S2-B, S2a–d | A millennial parent in the family plays it and says it feels like the 90s edutainment space games, while the review finds nothing copied from any one of them. | kept |
| 9 | "Keep hyperdrive for now" - owner, 2026-12-25 ~1:37 PM CT, relayed by Skippy | All S2 | The installed app and revised mockups show “Math Hyperdrive”. | kept |
| 10 | "Graphics look good but we're missing the mark on some of the originalty. Able to choose different style games and playing from inside a ship" - owner, 2026-12-25 ~1:45 PM CT, relayed by the supervisor | S2-L, S2-B, S2a–d | A family member enters the ship, chooses and plays each of five distinct games, returns to the hub and pilots the shooter through a first-person cockpit. The owner reviews the experience on both devices. | kept |
| 21 | "This menu is confusing I don't know if it's on or off I'm also not hearing any sound or sound" - owner, S1 playtest 2026-12-25, relayed by Skippy | All S2 | Change Sound and Motion in the locker and pause menu during real play. Confirm clear ON/OFF states and corresponding behaviour. | kept |
| 22 | "they dont look like planets" - owner, Planet Catch screen review, 2026-12-27 | S2a | Check that the numbered answers look like a gas giant, a ringed planet and an ocean world on the installed build. | kept |

From [earned ranks](astro-math-ranks.md). The asteroid speed request applies to flight.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "there is also only 6 levels, we need much more and everyone should start as a cadet (kinderkarten) and after x amount of math questions completed you can move up to the next level which raises your rank (grade)" - owner, relayed by Skippy, 2026-12-25, `docs/items/dk-f987fad0.md` | R1–R7 | Create two pilots on the installed app. Complete six patrols with one, switch pilots and restart offline. Confirm independent Cadet starts, promotion at 36 questions and Grade 1 at 144. Continue through all 52 ranks using earned completions. | kept |
| 2 | "Higher grades should have a mix of the stuff beneath you, and the next level shouldent all be a tougher question it should all grade upwards on a curve." - owner, relayed by Skippy, 2026-12-25, `docs/items/dk-f987fad0.md` | R2–R4, R7 | Record actual questions across consecutive promotions. Independently classify their operations, operands and difficulty. Verify two review slots, gradual introduction of harder questions and continuity at every rank boundary. | kept |
| 3 | "Higher than grade 5" - owner, Mailbox answer 2026-12-25, operation `5e5a93a2` | R2–R4, R7 | Earn Grade 6 through installed play. Complete patrols using the new question families and inspect their worked corrections. | kept |
| 4 | "12th grade, you can also add faster astroids to increase difficulty" - owner's note, Mailbox answer 2026-12-25, operation `5e5a93a2` | R1–R5, R7 | Earn Grade 12, solve representative senior-level questions and complete the final rank. Measure actual approach durations at progressively higher ranks, including review questions, complex prompts and Motion OFF. | kept |
| 5 | "More (slower promotion)" - owner, Mailbox answer 2026-12-25, operation `5e5a93a2`, responding to 18 completed questions per rank | R1, R2, R6, R7 | Complete three patrols and confirm the pilot remains Cadet I at 18/36. Complete three more and confirm promotion. Time actual family play through a rank and a grade. | kept |

## Chosen scope

**Owner approved** the redrawn [phone storyboard](../mockups/exports/catch/overview.png),
[board](../mockups/exports/catch/board-play.png), [compact](../mockups/exports/catch/compact-play.png)
and rules A, B and C below. Mailbox answer 2026-12-27, operation
`f0d23550-4ca8-4ca5-8bcc-2e667b3e2a69`. One offline, six-question mission for the active pilot.
Open Planet Catch directly from the cargo hatch. Keep Play and Switch → Fly on Sum Patrol.
Keep Shop, Locker, Device bests and the rank meter in place. No grade picker or unlock gate.

| Owner call | Decision | Reason |
|---|---|---|
| A · Rank progress | Yes. A saved round earns six questions, even with corrections. | Both games use the same ranked mix. Six completed rounds in any combination earn a rank. |
| B · Shop points | Yes. Pay one per saved score point, up to 60 per round. | Keep the same reward for the same first-answer work. |
| C · Bests | Yes. Show the pilot’s Catch best for the launch grade on Results. | Catch has no deadline. Keep Device bests on Sum Patrol so the scores stay separate. |

## What the pilot sees

- Freeze the pilot and earned level (1–52) at launch. Call
  `ProblemGenerator.rankedPatrol(player.savedPatrols)` once. Keep its six slots in order,
  including review at 1 and 4 and the 0/0/1/3/4/4 introduction of new material.
  Use the full K–12 mix from arithmetic through signed values, rates, percents, roots,
  equations, functions, powers and logs. Keep the same problems and lanes through retries.
- Show `RankedProblem.display(false)` on the ship, preserving both lines where present.
  Even word problems and functions have integer answers. Put the three shuffled `choices`
  on three planets with large outlined numbers, including the sign. Use a banded gas giant,
  a ringed planet and an ocean world. The generator supplies one answer and two distinct
  nearby alternatives. Keep units, definitions and the unknown on the ship.
  For “60 km in 3 h / ? km in 1 h”, planets could read 19, 21 and 20.
- Slide on the bottom strip to move the cadet continuously. Stagger the three drops.
  Start each attempt between lanes so waiting is safe. Catch only when a descending
  planet’s bottom crosses the rim with its centre inside the opening. Resolve the earliest
  crossing once, even on a late frame. A pass circles back in its lane with no attempt,
  penalty or deadline. Leave space to park between lanes. No shields or asteroid clock.
- Freeze on catch. Give `RunEngine.answer` the caught value once. Show the solved prompt
  and +10 for a first hit. A wrong catch earns zero. Show the chosen value and the
  existing dot explanation for small sums and differences, otherwise the numbered
  `steps` from the same expression. For 21 above, show “60 ÷ 3 = 20” then “20 km in 1 h”.
- **Try again** restarts the drop. A corrected catch advances without points. A second
  wrong catch highlights the correct planet with the worked answer and **Continue**.
  Advance once per resolution. After six, save, show score, best, earnings and rank,
  then offer **Play again** at the refreshed rank or **Back to hub**.

## Motion OFF and pause

Show three stationary lanes. Tap to move the highlight and basket instantly, then tap
**Catch** with the selected number to submit. Until selection, disable Catch. Changing
lanes or waiting costs nothing. Keep identical questions, scoring and still teaching.
Pause and background freeze input and time. Keep Sound and Motion ON/OFF in Pause.
Changing mode clears the gesture and preserves the question, attempt and teaching state.
Resume without charging elapsed background time. Leaving early discards the round.

## Smallest build

1. Add the hatch to `hub/ShipHub.kt`. The old S2 plan assumes a station catalog and
   filtered buttons. Today the hub draws its controls directly. Route the two controllers
   in `MathApp`. In `session/`, share only `pause`, `resume` and `saveSucceeded` through
   `ActiveGame`. Keep the existing completion callback, save retry and navigation in
   `GameViewModel`. Guard the final pause tick if it already started saving.
2. In `catching/`, keep drop state and rim geometry together in a pure engine wrapping
   `RunEngine`. Let the Catch controller own resumed time and the screen own touch and
   drawing. Draw from the same geometry. Keep flight phases and presentation in cockpit.
   Pass card bounds to `learning/CorrectionView` so both screens can use its dots and steps.
3. Carry activity through `PatrolLaunch` and replay. Use `planet-catch`, `six`, rules 2.
   Reuse `RunCommit`, the SQLite transaction and existing activity-keyed best. Rules-2
   counts already span activities. Include Catch six/rules 2 in `patrolEarnings` alongside
   existing Sum Patrol credit. Preserve historical scores. Retry the identical receipt.
   No migration, second session manager, mastery tracking or other station work.

## Tests

- Exercise all 52 levels, signed and longest two-line displays, three unique choices,
  matching steps, first hit, correction, reveal and six resolutions with a 60-point cap.
- Test both rim edges, the gap, a skipped frame, two returns without an answer,
  pause mid-drop, cancellation, mode changes and lane selection without submission.
- Mix both games across a promotion. Check pilot isolation, launch-grade bests,
  one credit after save retry, replay destination, early exit and unchanged patrol timing.

## Validation

- Claim: a pilot can play Planet Catch on the installed build and it counts like Sum Patrol, and earned promotion works from real play.
- Metric: completed rounds, rank credit, shop points, Catch best, attempts from uncaught drops, promotion at 36 questions.
- Method: agent-driven on the Folkvangr emulator (-gpu host), installed candidate APK, no database edits or seeded saves: new pilot, one Catch round (let the correct planet pass twice, one wrong catch then correct it), repeat in Motion OFF, restart offline, then mix Sum Patrol and Catch rounds to 36 saved questions.
- Runs: one sequence on the candidate SHA.
- Target: zero attempts from uncaught drops; 6 rank questions and shop points = score per saved round; Catch best separate from Device bests; promotion to Cadet II exactly at 36; state survives restart.
- Baseline: unavailable on v0.1.12 for Catch (no station); earned promotion never checked on a device.
