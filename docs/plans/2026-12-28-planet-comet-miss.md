# Planet Catch and Comet Rush: one approach, a miss is a failure (dk-ccb1b2da, dk-c8462ca7)

## Chosen scope

Lead, 2026-12-28, after plan-trimmer. Where this differs from the body below, this wins. One developer slice.

| Item | Decision | Why |
|---|---|---|
| Catch: single drop, empty basket = failure, crash burst, Try again, reveal on 2nd miss | keep | owner ask 2 |
| Catch: higher start, loosely aligned row (offsets within ±4) | keep; start as high as the field allows without overlapping the question panel, at least 40 units above the old Y315 (not the 13-29 in the body) | the change must be visible |
| Rush: no return, expiry = failure ("Missed the rings!"), farther start, 4,400 ms | keep | owner ask 3 |
| CatchField.kt and RushFeedback.kt extractions, CatchFieldTest, CatchSemanticsTest, pause/background matrix, extra Rush edge cases, Motion-toggle time preservation, GOTCHAS entry | cut | no owner ask; keep existing behaviour and tests |
| Tests | rewrite the return-based cases in CatchEngineTest, RushSessionTest, RushLayoutTest; assert offsets and non-overlapping openings in CatchEngineTest | |
| Docs | fix FEATURES, ARCHITECTURE, STRUCTURE lines that become false; one DECISIONS entry | |

## Validation

Replaces the body section. Independent validator on a Folkvangr emulator (-gpu host), before SHA = main (APK of 176bbde code), after = candidate.
- Metric: planet start height and offsets, hoop start position and size (screen pixels); automatic returns; failures counted per miss.
- Method: before/after opening screenshots of both games, phone and board; on phone one miss, retry and finish per game with the failure and saved result.
- Runs: 1 per SHA (deterministic positions and behaviour).
- Target: planets and hoops start farther away; nothing returns on its own; one miss = one failure; saved score/assisted count or stars correct.
- Baseline: .tmp/crash/before/ in the main checkout (running).

---

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “plannet catch, the planets need to start farther up.” — Owner, 2026-12-28 11:05 AM CT, relayed by Skippy, dk-ccb1b2da | S1 | Compare the first playable frames of generated Catch questions on both installed layouts. All three planets start farther from the rim. | kept |
| 2 | “planets shouldent be popping back up they should crash and count as a failure, the planets should be roughly closely aligned left ot right with each other but not exact.” — Owner, same relay, dk-ccb1b2da | S1 | Observe a slightly uneven row across three lanes. Leave the basket parked, capture the crashes and correction, retry, then verify the saved score and assisted count. | kept |
| 3 | “comet rush same thing they shouldent be reseting and be starting father back.” — Owner, same relay, dk-c8462ca7 | S1 | Compare opening depth on both installed layouts. Let a generated trio pass without confirming, observe failure and teaching without an automatic return, then complete the flight and inspect its saved reward. | kept |

## Goal

Give each moving Planet Catch drop and Comet Rush approach one opportunity to answer. Start farther away, make an unanswered approach a failed attempt, and require an explicit retry before those targets can approach again.

**Diagnosis: none (the existing free returns implement the previously approved station rules. These two bug-labelled items request replacement behaviour, with no unexplained regression requiring diagnosis).**

### Current behaviour at `cd08d17`

Paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/astromath/`.

| | Planet Catch | Comet Rush |
|---|---|---|
| Spawn | `catching/CatchEngine.kt:9–28,48–58` fixes lane centres at 76, 206 and 336. The nominal fall starts at Y315, but the three cycles begin approximately 40%, 2% and 78% through their descent. | `bonus/RingCourse.kt:16–48`, `bonus/RushEngine.kt:3–34,42–44` generate eight shuffled trios and wait for Start flight. The numbered hoops begin at depth zero. |
| Movement | `CatchEngine.kt:14,48–78` moves each planet for 6,300 ms toward a rim at height minus 260. First crossings occur at 3,800, 6,200 and 1,400 ms respectively. Only a centre within ±55 of the basket resolves. | `bonus/RushLayout.kt:9–18`, `bonus/RushArt.kt:163–191` move the hoops toward the ship over 3,200 ms, scaling from 0.68 to 1. The decorative comet drifts horizontally at a fixed depth. Fly locks a 600 ms crossing. |
| Miss and reset | `CatchEngine.kt:48–79,113–146`, `catching/CatchScene.kt:112–172` give an uncaught planet a 900 ms return, an upward arrow and free-return messaging. It loops indefinitely without answering. Wrong catches already enter ranked correction. | `RushEngine.kt:50–103` reverses an unconfirmed approach for 950 ms, then repeats it with steering retained. Fly during return commits the next crossing. Only a confirmed wrong ring enters teaching. |
| Motion OFF | `CatchEngine.kt:97–111`, `CatchScene.kt:147–151` hold planets at Y391. Selecting and pressing Catch submits. Changing mode currently restarts an active drop. | `RushEngine.kt:26–34,50–57,77–87` holds depth at 0.7, disables approach timing and resolves Fly immediately. |
| Scoring | `game/RunEngine.kt:19–43,54–60` awards ten points only for a correct first answer. Wrong answers and null answers share retry and reveal rules. An uncaught planet currently bypasses these entirely. | `RushEngine.kt:60–75`, `storage/BonusStore.kt:6–18,26–38` count matches only. Wrong choices permit unlimited retries. Eight matches bank eight cosmetic stars. |

The free returns agree with the original station plans (`docs/plans/math-hyperdrive-planet-catch.md:55–76` and `docs/plans/math-hyperdrive-comet-rush.md:60–78`). The new owner request supersedes those rules.

### What counts as a failure

**Planet Catch.** One drop is one attempt across all three choices. Catching the correct planet succeeds even though the two distractors fall away. Catching a wrong planet or catching nothing consumes exactly one attempt.

- An empty basket submits `RunEngine.answer(null)` at impact, following the existing timeout precedent in `cockpit/CockpitEngine.kt:112–121`.
- The first failure earns zero, shows the worked correction and offers **Try again** on the same question and choices. A corrected catch advances for zero. A second failure reveals the correct planet and offers **Continue**.
- Six resolved questions save normally, including a round worth zero. Each saved round contributes six ranked questions. Only first catches earn score and shop points, up to 60. Preserve the pilot's launch-grade Catch best, existing records and Sum Patrol-only Device bests.
- Keep the existing Results screen with first catches, assisted questions, score, best, shop earnings and rank progress. Five first catches plus one missed-and-corrected question produces 50 points, five first catches, one assisted and 50 shop points.

These are the existing ranked contracts in `session/StationController.kt:42–80`, `storage/PatrolStore.kt:14–19,35–57,63–94` and `results/StationResults.kt:23–45`.

**Comet Rush.** An approach ending without Fly consumes that opportunity, including when the pilot has steered onto the correct lane. Enter the existing wrong-answer teaching state, play the failure cue, show the rule working and require **Try again**. Preserve the same trio, match count and unlimited retries. A confirmed wrong choice continues to show its actual number.

Only successful crossings advance the eight-ring meter. Eight matches still bank exactly eight cosmetic stars, including corrected matches. Preserve the saved flight Results, lifetime star total and unchanged shop balance. No ranked receipt, rank progress, best or shop earnings. Leaving an unfinished flight earns nothing (`bonus/RushScreen.kt:121–152`, `session/GameViewModel.kt:222–249`).

Neither station gains shields, a lives counter or a whole-round restart.

## Placement

Use the Kotlin root above for production files and the matching `src/android/app/src/test/kotlin/com/dirtyredz/astromath/` packages for tests.

| File | Responsibility and change |
|---|---|
| `catching/CatchField.kt` **new** | Extract `CatchField` from `CatchEngine.kt`. Own rim, lane centres, per-question jitter, spawn positions, interpolation and shared stationary lane bounds. Drawing, touch and collision must agree. |
| `catching/CatchEngine.kt` | Own one drop clock, crossing resolution, crash hold, teaching, retry and settlement. Remove modular cycles and all return state. |
| `catching/PlanetArt.kt` | Add the planet impact and fragments alongside existing globe art. Keep falling trails clear of the ship. |
| `catching/CatchScene.kt` | Draw the aligned row, impact, correction and revised hints. Remove arrows, return panels and free-pass messaging. |
| `catching/CatchScreen.kt` | Observe crash and motion state, continue frames through impact, gate controls and announce unanswered failures accurately. Use shared field bounds for stationary taps. |
| `bonus/RushEngine.kt` | Own the single forward approach, expiry, committed crossing and explicit retry. Remove `Wave.RETURN`. |
| `bonus/RushLayout.kt` | Own revised far depth, hoop scaling and comet placement while preserving near geometry and the control rail. |
| `bonus/RushController.kt` | Preserve tick-before-input ordering and invalidate stale steering gestures on expiry. Retain existing cues and completion. |
| `bonus/RushFeedback.kt` **new** | Extract feedback rendering from `RushArt.kt:128–142` and share the failure heading between canvas and accessibility. Keep unanswered and confirmed-wrong messages consistent. |
| `bonus/RushArt.kt` | Draw the farther approach and updated introduction and rail hints. Remove return artwork. |
| `bonus/RushScreen.kt` | Use the shared failure description and keep steering and Fly unavailable during teaching. Preserve Results and selected-tab accessibility. |
| `catching/CatchEngineTest.kt`, `catching/CatchFieldTest.kt` **new field test** | Separate attempt and timing checks from geometry checks. |
| `catching/CatchSemanticsTest.kt` **new** | Cover unanswered teaching and control transitions through native Compose semantics. |
| `bonus/RushLayoutTest.kt`, `bonus/RushSemanticsTest.kt` | Replace return assumptions and cover farther geometry and unanswered feedback. |
| `session/GameViewModelTest.kt`, `session/RushSessionTest.kt` | Cover actual controller transitions, final settlement, retries, progress and receipt boundaries. |
| `STRUCTURE.md`, `docs/ARCHITECTURE.md`, `docs/FEATURES.md`, `docs/DECISIONS.md`, `docs/GOTCHAS.md` | Update the existing living documentation as specified below. |

Keep `CatchController`, `StationController`, `RunEngine`, `CorrectionView`, `RingCourse`, `GameViewModel`, `MathApp`, Results and storage APIs unchanged. Their existing callers already support these outcomes. No schema, version, curriculum or shared engine change.

The two approaches have different commitment and reward rules. Keeping their clocks local duplicates a small amount of elapsed-time handling while avoiding a shared abstraction with station-specific exceptions.

## Sequence

**S1 — essential — both items, one developer slice.** Build and test each checkpoint independently within the slice.

1. **essential — Establish geometry and regression coverage.** Replace the tests asserting that parking and skipping are free. Extract `CatchField` with its existing callers in `CatchEngine`, `CatchScene`, `CatchScreen` and tests. Establish the following design targets in 412-wide drawing units.
   - Keep three distinct lanes around X76, 206 and 336. Rotate a bounded set of offsets within ±4 units by question index, independently of answer position. Keep the pattern stable through retry. Preserve the parked basket at X141 outside every opening.
   - Start the three planet centres around Y286, 294 and 302, rotating their order by question. Interpolate them to the common bottom-to-rim crossing. The starting vertical spread is 16 units, with no mid-flight wandering.
   - Shorten the ship exhaust and clip or shorten falling trails where necessary. Move the Motion OFF label out of the new row and share revised stationary lane rectangles between art and input. Preserve legibility of signed values and two-line prompts.
   - Retain the actual viewport constraints in `MathApp.kt:43–60` and the reserved board footer in `board/BoardChrome.kt:19–29`.

2. **essential — Resolve Catch once.** Replace the staggered loop with one 6,300 ms resumed-time descent per attempt, retaining the current full descent duration. At the common crossing, sample the existing basket position against the jittered centres, inclusive of both opening edges. Submit the one caught value or null. Ignore frame overshoot and suppress further input immediately.
   - On an empty catch, commit the failure at impact and show a 450 ms crash at the crossing line before teaching. Break the missed planets into fragments without an upward return. A wrong caught value keeps its existing numeric correction. Neither distractor creates an additional attempt.
   - Follow the `moon/MoonEngine.kt:60–84,106–114` pattern of recording an outcome before its feedback finishes. Keep the solved hold and existing sixth-question settlement, including pause or background at impact.
   - Make the crash phase observable in `CatchScreen`'s frame and control dependencies. Use the existing `correction` heading override (`learning/CorrectionView.kt:9–34`) for an unanswered miss, with wording such as “Missed the catch!” alongside the worked explanation. Never announce “You chose null”.
   - Only Try again or advancing to another question starts a fresh descent. Pause, background and motion changes preserve elapsed opportunity and attempt history.

3. **essential — Move Rush farther back.** Preserve the near pose, ship, crossover, teaching panel and rail. Move the far hoop centre from approximately 67% to 54% of the distance from the header's bottom at Y164 to `near`. Start hoop scale at 0.58 and finish at 1. Reposition and reduce the decorative comet within the remaining gap above the hoops. Keep its body clear of both the header and the foremost hoop edge.
   - Use a 4,400 ms approach to accommodate the longer path at approximately the existing closing speed. Retain the 600 ms committed crossing and 980 ms match feedback.
   - Update `RushLayoutTest` alongside the projection. Check the complete approach, including the selection marker and the compact viewport.

4. **essential — Resolve Rush once.** Expiry enters `WRONG` directly, clears the unconfirmed lane and lock, invalidates the gesture token and freezes the trio at the near pose. A Fly received exactly at expiry loses the tie because the controller advances time first. A Fly already committed completes normally.
   - Retain the existing wrong-answer cue and feedback action. Share “Missed the rings!” across visual and spoken feedback for expiry. Preserve “You flew through…” for actual wrong submissions.
   - Remove reverse depth, return commits, return arrows and promises that rings come back. Explain that Fly must be confirmed before the rings pass.
   - Try again starts the same trio from the far pose with neutral steering. Only a match starts the next trio. Keep the eighth-match save path unchanged.

5. **essential — Preserve reduced motion and lifecycle behaviour.** Fresh Motion OFF attempts show the higher stationary planets and farther stationary hoops. Keep explicit lane selection plus Catch or Fly, immediate submission and unlimited thinking time. Changing Motion during an uncommitted approach freezes or resumes its elapsed progress without granting a new opportunity. Preserve committed Rush crossings, pending teaching and final settlement. Skip active crash animation when reduced motion takes effect. Verify both screens through their existing active and paused routes in `MathApp`.

6. **essential — Complete integration tests and living docs.** Run both station suites and all existing Android regressions. Verify the independent installed-build comparison before accepting either item.

## Tests

- **`catching/CatchEngineTest.kt`** — Start with the parked-basket failure and replace the free-return assertions at lines 55–71 and 85–102. Check one millisecond before crossing, exact crossing, a multi-cycle-sized stall, both rim edges, the gap, cancellation, late drag, one failure cue, crash lockout and no spontaneous reappearance. Cover miss → correction, miss → reveal, wrong → miss, miss → wrong and perfect 60-point play.
- **`catching/CatchFieldTest.kt`** — Exercise all six question positions across phone, compact and board projections. Check bounded nonidentical horizontal offsets, starting height, near-level row, stable retries, nonoverlapping openings, safe parking, exact common crossing and stationary hit bounds. Retain the existing `cockpit/DashboardTest.kt` text-fit coverage.
- **`catching/CatchSemanticsTest.kt`** — Follow the native-graphics Robolectric pattern in `bonus/RushSemanticsTest.kt`. Confirm crash blocks submission, teaching reports a miss without a fictitious number, Retry and Continue appear at the correct times, and Motion OFF allows indefinite selection without automatic failure.
- **`session/GameViewModelTest.kt`** — Extend the existing final Catch tests at lines 91–124 and 178–216. Pause or background exactly at first and second unanswered sixth crossings, during crash and before Continue. Require no receipt for an unresolved first miss, exactly one receipt for a resolved sixth, correct score, unchanged receipt on save retry and normal replay.
- **`bonus/RushLayoutTest.kt`** — Replace the return sweep at lines 7–24 with monotonic forward travel and a frozen failure endpoint. Check 320×569, 360×800, 412×915 and 1080×1920, preserving header, comet, hoop, ship, feedback and 58 dp control clearances.
- **`session/RushSessionTest.kt`** — Replace the loop/return-commit case at lines 137–190. Cover neutral expiry, selected-but-unconfirmed expiry, exact-deadline Fly, a valid preceding commit, stale drag after retry, repeated failures, long stalls, motion toggles and background time. Retain eighth crossing, failed-save retry and early-exit tests. Require zero matches awarded for expiry and exactly eight stars after recovery.
- **`bonus/RushSemanticsTest.kt`** — Check unanswered versus wrong-number announcements, absence of steering and Fly during teaching, neutral retry, selected tabs and correct Fly labels in both modes.
- Run the existing `game/RunEngineTest.kt`, `bonus/RingCourseTest.kt`, `session/ClearedSaveTest.kt` and `storage/GameDatabaseTest.kt` unchanged to guard shared contracts.

## Verification

From the repository root with Node 22, run the documented fast gate in order.

`npm ci` → `npm run lint` → `npm run format:check` → `npm run check:unused` → `npm test` → `dk check`

On **ANU only**, use `anu_sync`, await successful `anu_job`, then submit `fastCheck` and `androidDebug` serially through `anu_run`, awaiting each job. Verify the requested SHA, JVM test and lint reports, and debug APK under the paths in `anu.commands.json`.

Check the running app for readable targets, visible impact, truthful correction wording, stable retry choices, normal pause/resume, saved Results and unobstructed board exit. Installed comparison belongs to the independent validator on Folkvangr. No Gradle, emulator or windowed tests on Valhalla.

No builds or tests were performed during planning.

## Validation

- **Claim:** Both stations start farther away and turn an unanswered moving approach into one visible failed attempt without automatically returning targets, while preserving their respective progression and reward rules.
- **Metric:** Opening planet centre-to-rim distances, horizontal offsets and vertical spread in 412-wide design units. Opening hoop centre-to-ship distance and hoop diameter in the same units. Observable crashes, automatic returns, duplicate failures, correction actions, assisted count, points, saved progress and stars.
- **Method:** Independent `validator` under `agents/validator.md`, with the project's Android host restrictions. Build matching debug APKs on ANU for `cd08d174b89cbd91978a5260bc317464874e41eb` and the candidate. Use disposable API 36 AVDs on Folkvangr with `-gpu host`, one at a time. Use 824×1830 at 320 dpi for phone and 1080×1920 at 160 dpi for board. Launch using `adb -s <serial> shell am start -W -S -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity`, appending `--ez com.dirtyredz.astromath.dev.extra.BOARD_MODE true` only for board.
  1. Use ordinary UI-created pilots and generated questions, with no injected scores or database edits. Record the playable viewport, pilot rank, shop balance, bests and existing bonus total. Capture screen recordings and before/after PNGs of opening play, crossing, failure, teaching, retry and Results. Normalize coordinates to the actual playable viewport, excluding system insets and board footer.
  2. For Catch, measure the first fully drawn playable frame and inspect three successive questions. Leave the basket parked for 15 seconds without touching Retry. Record every crossing and automatic return. On the candidate, retry correctly, then finish the other five on first catches. Capture the 50-point result and reopen offline. In another round miss twice and inspect reveal and Continue. On the baseline, record free returns and use deliberate wrong catches to reach the equivalent correction and result checkpoints.
  3. For Rush, measure the first fully drawn approach after Start flight. Wait ten seconds without Fly. Repeat after steering to the correct lane without confirming. Record every return and failure. Recover through Try again, deliberately confirm one wrong number, then complete all eight matches. Background during the eighth crossing, reopen offline and compare saved totals. On the baseline, use the existing confirmed-wrong path for correction checkpoints unavailable through expiry.
  4. Repeat stationary play on both layouts with Motion OFF. Wait 15 seconds before submission, change selections, answer incorrectly and recover. Toggle Motion through Pause during an approach and confirm no extra attempt or reset. Check that controls, two-line prompts, answer labels and the Family HQ footer remain distinct.
  5. Keep paired PNGs, recordings, measurements and reports outside the repo. Clean decoded `*.rgb`, disposable AVD disks and validator-owned build caches on success or failure. Never clean a directory containing `.anu-workspace.json`.
- **Runs:** Three opening-geometry measurements per SHA per layout, interleaved before/after in comparison mode. One deterministic gameplay sequence per SHA per layout and motion mode.
- **Target:** Every moving planet starts farther from the rim than its baseline counterpart. Opening centres are at or above Y305, with 8–20 units of vertical spread and stable, nonidentical horizontal offsets within ±4 of nominal lanes. Rush starts at least 12 design units farther from the ship with a smaller visible hoop diameter. Median geometry improvements exceed run spread. Both moving games show zero automatic returns, exactly one failure per unanswered opportunity and no phantom chosen number. Catch produces 50 points, five first catches, one assisted, six ranked questions and 50 shop points in the specified round. Rush banks exactly eight stars with unchanged ranked records and shop balance. Motion OFF produces zero idle failures. No clipping or overlapping controls on either layout.
- **Baseline:** pending

## Docs

- `STRUCTURE.md` — Replace staggered-cycle wording and document the extracted Catch field and Rush feedback responsibilities.
- `docs/ARCHITECTURE.md` — Replace the free-return descriptions at lines 35 and 55–58 with one-pass resolution, unanswered teaching and motion-switch behaviour.
- `docs/FEATURES.md` — Remove safe-parking and returning-ring promises. Explain impact, confirmation deadlines, retry and untimed Motion OFF.
- `docs/DECISIONS.md` — Record the 2026-12-28 owner change superseding free returns while retaining the approved ranked and cosmetic reward contracts.
- `docs/GOTCHAS.md` — Record one resolution per trio, the distinction between an unconfirmed lane and an actual answer, and final-question settlement during impact.

Keep the historical approved station plans intact.

## Open questions / assumptions

- **Alignment.** Interpret “roughly closely aligned left ot right” as three distinct horizontal lanes forming a slightly uneven row, with small horizontal jitter as specified by the relayed acceptance. The chosen offsets and height spread are tuning decisions.
- **Failure scope.** Assume one failure per unanswered trio. Charging separately for the two distractors would penalize every correct Catch answer.
- **Explicit retries.** Interpret “never pops back up” and “shouldent be reseting” as prohibiting automatic recycling. A deliberate Try again starts a fresh opportunity on the same problem, preserving the approved teaching rules.
- **Timing.** The owner supplied no durations. The proposed 6.3-second Catch descent preserves the existing full fall. The 4.4-second Rush approach allows the longer travel and two-step input. Both remain independent of ranked asteroid timing.
- **Motion OFF.** Preserve existing untimed, explicit confirmation for accessibility. A wrong submission still fails normally.
- **Docket provenance.** Both item bodies were readable in the main checkout and absent from `cd08d17`. `dk list --json` and `dk show --json` returned `DOCKET_NOT_A_REPO` despite Git recognizing the worktree. Their bodies match the brief. No item writes or claims were made in this read-only planning session. The implementer should use `docket guide` before the first item write, claim both existing items in the implementation worktree, and release them after completion.