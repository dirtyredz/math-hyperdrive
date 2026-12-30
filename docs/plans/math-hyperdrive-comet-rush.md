# Math Hyperdrive · S2d Comet Rush (dk-32ca5b8d)

## Owner asks (verbatim)

From [S2](astro-math-s2.md). The original acceptance checks span several slices.

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 2 | "ensure it works for vertical devices like the board and phones not wide like desktops for which the game was originally made." - owner, same brief | All S2 | Complete actual rounds one-handed on the phone and standing at the mounted 22-inch board without rotating, stretching or obscuring answers. | kept |
| 10 | "Graphics look good but we're missing the mark on some of the originalty. Able to choose different style games and playing from inside a ship" - owner, 2026-12-25 ~1:45 PM CT, relayed by the supervisor | S2-L, S2-B, S2a–d | A family member enters the ship, chooses and plays each of five distinct games, returns to the hub and pilots the shooter through a first-person cockpit. The owner reviews the experience on both devices. | kept |
| 21 | "This menu is confusing I don't know if it's on or off I'm also not hearing any sound or sound" - owner, S1 playtest 2026-12-25, relayed by Skippy | All S2 | Change Sound and Motion in the locker and pause menu during real play. Confirm clear ON/OFF states and corresponding behaviour. | kept |
| A | "Mockups + rules: Approve" and "Stars per flight: 8, one per ring incl. retries, cosmetic" - owner, Mailbox answer mh-comet-rush-review-1227, 2026-12-27 10:21 PM CT | S2d | A finished installed flight banks 8 stars, including corrected rings, shows them only on results and leaves shop points unchanged. | kept |

See the [shared arcade and rank asks](math-hyperdrive-planet-catch.md#owner-asks-verbatim).
[S2d](astro-math-s2.md#s2d--comet-rush--essential) specifies eight collections.
The [chosen scope](astro-math-s2.md#chosen-scope-overrides-everything-below) supersedes
“and in the hub”. The Comet Rush timing row allows unlimited thinking time.

## Chosen scope

**Owner approved** (Mailbox mh-comet-rush-review-1227, 2026-12-27 10:21 PM CT): mockups, grade-band
rules and 8 cosmetic stars per finished flight, for 0.1.17. Implementation is tracked in dk-32ca5b8d. See the [phone storyboard](../mockups/exports/rush/overview.png),
[22-inch portrait board](../mockups/exports/rush/board-play.png) and [compact phone](../mockups/exports/rush/compact-play.png).
Tap **Comet Rush** at the hyperdrive beside Reactor Repair. Keep both hatches, rank meter,
Shop, Locker and Device bests. Play and Switch → Fly still launch Sum Patrol.
Every pilot can fly offline. The banner previews the rule before **Start flight**.

### Stars (decided)

**How many stars:** one for each match, including retries. Bank all eight
together on completion. This gives a child who needs an explanation the same celebration.
Show **+8 stars** and the pilot’s lifetime total only on the saved bonus result.
Offer **Play again** with a fresh course or **Back to hub**.

### Match the rule

Freeze the pilot and earned level at launch. Use one rule for the entire flight.
Change the prompt after each match. Each row below gives a sample prompt,
three shuffled ring labels and the one match. Use small integers throughout.

| Level | Grade | Rule and example | Rings | Match |
|---|---|---|---|---|
| 1–4 | K | Count 1–5 dots, e.g. ● ● ● ● | 3, 5, 4 | 4 |
| 5–8 | 1 | Find one more than a number under 20, e.g. 8 | 9, 7, 10 | 9 |
| 9–12 | 2 | Find ten more than a number under 90, e.g. 34 | 35, 44, 24 | 44 |
| 13–16 | 3 | Double a number from 1–10, e.g. 6 | 10, 8, 12 | 12 |
| 17–20 | 4 | Find a multiple of 2–5, e.g. a multiple of 4 | 18, 20, 22 | 20 |
| 21–24 | 5 | Find a factor of 12, 18, 24 or 36, e.g. of 24 | 6, 7, 9 | 6 |
| 25–28 | 6 | Find 10% of a multiple of ten, e.g. 70 | 6, 8, 7 | 7 |
| 29–32 | 7 | Find the opposite of a signed number, e.g. −6 | −6, 6, 0 | 6 |
| 33–36 | 8 | Find the positive square root, e.g. √81 | 9, 8, 10 | 9 |
| 37–40 | 9 | Match a linear output, e.g. f(x) = 2x + 1 at x = 4 | 8, 10, 9 | 9 |
| 41–44 | 10 | Match a quadratic output, e.g. f(x) = x² + 1 at x = 3 | 9, 10, 7 | 10 |
| 45–48 | 11 | Match a power of two, e.g. 2⁴ | 16, 8, 32 | 16 |
| 49–52 | 12 | Find the exponent, e.g. 2ˣ = 32 | 4, 6, 5 | 5 |

Use tens from 10 to 100 for percents, magnitudes 1–10 for opposites, squares of 1–10
for roots, inputs 1–9 for functions and exponents 1–6 for powers. For factors and multiples, test all three labels against the rule.
Allow repeats after cycling through a small pool. Keep signs attached and allow two lines.

### Flight and feedback

- Follow the comet through a tunnel. Three numbered hoops approach together. Slide
  across the lower rail or tap a lane to steer. Highlight the hoop and echo its number
  on **Fly through**. Start neutral with Fly disabled. Steering alone never commits.
- Fly locks the choice and carries the ship through once. Without Fly the hoops pass
  around the ship and loop back with the same labels, order and selection. Accept Fly
  during the return for the next approach. No deadline, shield, speed bonus or lost turn.
- A match lights one of eight segments and sends a pulse down the tunnel. Advance once.
  A wrong ring freezes flight. Show the chosen value and work the rule, e.g. count four
  dots or show 2 × 2 × 2 × 2 × 2 = 32, so x = 5. **Try again** resets steering on
  the same trio. Repeat until matched. No automatic collection.
- Motion OFF holds the tunnel and hoops still. Tap a lane and confirm with Fly for
  immediate feedback. Keep distinct 58 dp minimum targets low for one thumb or standing
  reach. Keep the rule and numbers clear of the hand on all three portrait layouts.
- Pause or background freezes flight and input. Keep Sound and Motion ON/OFF in Pause.
  Resume preserves progress, selection, explanation and any committed crossing even
  after switching modes. Cancel live gestures. Leaving before eight discards the flight.

## Smallest build

1. Route the hyperdrive through `ShipHub`, `MathApp` and `GameViewModel` to a separate
   bonus controller. Reuse pause and audio. Keep ranked question and save paths untouched.
2. In `bonus/`, generate eight triples once in RingCourse. RushEngine owns returning
   waves, committed choices and matches. RushScreen and RushArt share lane geometry.
3. Add a SQLite bonus receipt keyed by flight ID with pilot ID and eight stars.
   Settle the eighth crossing once even on pause or background. Retry the same receipt
   on failure and load that pilot’s sum before Results. Exclude bonus flights from
   first-answer points, shop, rank, mastery, unlocks, station and Device bests.

## Tests

- Check every level, unique matches, explanations, two-line fit and signed choices.
- Exercise idle loops, late frames, changing lanes, double Fly, return commits, repeated
  mistakes, Motion changes, pause during crossing, early exit and eighth-ring settlement.
- Upgrade existing pilots, retry a committed save, replay and switch pilots. Verify exact
  totals, no stars outside Results and unchanged core records across restart.

## Validation

- Claim: A pilot can finish offline at their own pace and keep a separate reward.
- Metric: matches, saved stars per pilot, core record changes and playable station count.
- Method: On Folkvangr (-gpu host) with the installed candidate and ordinary saves, record the pilot’s balance, rank and bests. Skip twice, choose wrong, recover, pause, change Motion and exit early. Finish eight, background at the last crossing and restart offline. Switch pilots and back. Replay in Motion OFF to see the retained total. Compare records before playing all five stations from the hub. Use tests for hidden records and unreachable ranks.
- Runs: One repeatable sequence per candidate SHA per device. Family checks one-handed phone use and standing reach on the mounted 1080 × 1920 board.
- Target: Zero early credit, eight matches per finish, +8 then 16 total for a new pilot, zero changes to other records, five playable stations.
- Baseline: 0.1.16 has four stations and no bonus receipts.
