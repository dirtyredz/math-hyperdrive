# Freight Snake (dk-c9499c35)

## Chosen scope

Lead, 2026-12-28, after plan-trimmer. Where this differs from the body below, this wins. 0.1.25 (26). All five owner asks are kept.

| Item | Decision | Why |
|---|---|---|
| S1 board, train rules, nonnegative-answer selection, constructive generation | keep; the two layouts are plain constants plus horizontal reflection, no catalog | small |
| S2 phases, resumed timing, no advance from settle | keep | owner asks |
| RankedSave extraction, held outcome, late-callback guard | cut. On pause/background with question 6 resolved and the round unfinished, write the receipt quietly (`store.complete`, update session, no navigation); the normal save at the end of the presentation re-sends the same receipt (PatrolStore treats a repeat as a retry). Leaving for the hub in that state goes through the existing loading path so the session is fresh | smallest way to keep a resolved score |
| Freight-specific lesson | make-ten case only; other families use the existing shared correction card ("Try again") | only make-ten was mocked |
| Wrong load during assisted delivery | rejection plays, back out, same assisted retry, no repeated lesson | gap in body |
| Board solvability test | replay every template's route through the production movement rules; no separate solver | enough |
| Motion OFF | stills and Next for wrong deliveries as mocked; a correct delivery keeps a timed hold, no extra Next | matches the mockup rule |
| Large totals | filled-space slots up to 20, above that the number only | no mock for more |
| catch-restyle sprites.mjs edit | complete (dk-42241b1c) | exports only Android Rush sprites |
| Validation | keep upgrade-install best/credit baseline, candidate recordings, Q6 Pause and Home on both devices; cut baseline interruption repro, baseline timing runs and the 180 s idle wait | narrower |
| Android builds | folkvangr MCP, project math-hyperdrive (not "astro-math") | mapped there |
| Slices | S1+S2 (model and engine), then S3, then S4+S5 | each well under 250k |
| Branch | build on work/dk-c9499c35/sbuild, from the approved mockup branch | mockups ship with it |

---

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "like reactor game it feels like a different game then the sum patrol. this still feels the same as it." (Mailbox 2026-12-28) | S1–S4 | Play a generated six-question round on the installed APK. Draw routes, collect multiple crates, reverse pickups and negotiate the growing train. No falling answer choices or approach deadline. | kept |
| 2 | "A: Freight Snake" (Mailbox pick) | S1–S4 | Enter Freight Snake through the cargo hatch, complete a delivery, grow the train and replay from Results on both devices. | kept |
| 3 | "Approve as shown" (mockup approval) | S1–S5 | Compare installed gameplay against all eleven approved PNGs and the looping WebP at `docs/mockups/exports/freight-snake/`, including the five-car board, spill, backup, lesson and successful retry. | kept |
| 4 | "i don't like how a wrong catch works/looks it just instantly jumps to the wrong popup" (Mailbox 2026-12-28) | S2–S4 | Submit an incorrect collected load. Watch the complete dock check, tumble and backup before retry or teaching. Confirm the first miss keeps the answer hidden. | kept |
| 5 | "the end screen still appeared before destruction" (Mailbox 2026-12-28) | S2–S4 | Interrupt the second wrong delivery on question 6 with Pause and separately with Home. Resume, finish the rejection and lesson, then verify one saved result and one credit. | kept |

## Goal

Replace Cargo Catch with the approved Freight Snake warehouse game on phones and Family HQ boards in **0.1.25 (code 26)**. Preserve six ranked questions, first-try scoring, progression, shop earnings and existing `planet-catch` bests while making the entire delivery reaction observable before proceeding.

Diagnosis: none (dk-c9499c35 is an approved replacement feature. The owner explicitly deferred patching Cargo Catch).

The existing diagnosis at `C:\Users\dirty\projects\math-hyperdrive\.tmp\ideas\diag\report.md` supplies regression evidence for the lifecycle acceptance tests. It records no independent challenge. This plan does not advance a separate Cargo Catch bug fix.

## Placement

Paths below use `K` for `src/android/app/src/main/kotlin/com/dirtyredz/astromath/` and `T` for the matching `src/test/kotlin/com/dirtyredz/astromath/` package.

### New production files

| Path | Responsibility |
|---|---|
| `K/freight/FreightBoard.kt` | Immutable 5×7 warehouse, cells, shelves, crate locations, dock, starting position and constructive generation from a ranked question. |
| `K/freight/TrainRoute.kt` | Legal orthogonal movement, ordered trail, occupied cars, pickups, undo and obstruction feedback. Pure Kotlin. |
| `K/freight/FreightEngine.kt` | `StationEngine` implementation owning the question, delivery phases, scoring boundary, rejection, lesson, carriage count and completion. |
| `K/freight/FreightController.kt` | `StationController` adapter for steering, gesture cancellation, delivery, still-frame actions and presentation tracking. |
| `K/freight/FreightLayout.kt` | Single projection shared by drawing, pointer input and accessibility on phone and board. |
| `K/freight/FreightInput.kt` | Engine tracing, steering-pad swipes, adjacent taps and pointer cancellation. |
| `K/freight/FreightScreen.kt` | Compose host, resumed frame loop, accessible controls and foreground/pause suppression. |
| `K/freight/WarehouseArt.kt` | Warehouse, track, crates, shelves, engine and car drawing primitives. |
| `K/freight/FreightScene.kt` | Composition of the live warehouse, HUD, prompt, load, guidance and controls. |
| `K/freight/DockArt.kt` | Checking belt, tumbling crates, backup indicators, successful load and coupling presentation. |
| `K/freight/FreightLesson.kt` | Submitted-load explanation, make-ten teaching and other ranked worked examples, with matching spoken content. |
| `K/session/RankedSave.kt` | Extract the ranked write and its pending outcome from `GameViewModel`, allowing a finished score to be protected independently of Results navigation. |

Keep `freight/` flat alongside `moon/`, `reactor/` and `bonus/`. Use existing `drawing/Art.kt` and `Illustration`. The approved `scene.js` is the drawing reference, with live Android text and geometry. No WebView, screenshot-backed playfield, new rendering library or bitmap exporter.

### Existing production files

| Path | Change |
|---|---|
| `K/math/ProblemGenerator.kt` | Support bounded selection of nonnegative-answer expressions for Freight while retaining normal ranked generation by default. |
| `K/session/StationController.kt` | Allow station-specific question generation and expose one frozen final receipt for protected saving and eventual completion. Preserve existing defaults for Moon and Reactor. |
| `K/session/GameViewModel.kt` | Replace `startCatch` and controller construction, integrate the extracted ranked save outcome and release it at presentation completion. |
| `K/hub/StationCatalog.kt` | Replace `CATCH` with `FREIGHT`, title `Freight Snake`, activity `planet-catch`. |
| `K/hub/ShipHub.kt` | Retain the cargo hatch and its existing position. Update its entry point, displayed title and accessibility description. |
| `K/MathApp.kt` | Route Freight gameplay and paused rendering. Pass the existing board flag and retain `StationPause` and `BoardChrome`. |
| `K/results/StationResults.kt` | Freight delivery completion wording, first tries and assisted questions, station best and replay. Remove catch-specific wording. |
| `K/storage/PatrolStore.kt` | Rename the station reference in the earnings query without changing its stored activity value. |
| `K/drawing/StationPanels.kt`, `K/drawing/StationSprites.kt` | Remove unused Catch-only lamp and opacity support after the caller sweep. Retain Rush drawing functionality. |
| `src/android/app/version.properties`, `src/android/app/packaging.test.mjs` | Set 0.1.25/26 and raise the release floor beyond 0.1.24/code 25, including assertion text. |
| `docs/mockups/catch-restyle/sprites.mjs` | Retain only Android Rush sprite generation so future exports cannot recreate removed Catch resources. |

Delete `K/catching/{CatchEngine,CatchController,CatchScreen,CatchScene,CargoArt}.kt` and `src/android/app/src/main/res/drawable-nodpi/catch_{backing,burst,housing,net,pod}.png`.

Keep `catch-restyle/scene.mjs`, `atmosphere.mjs`, its review exporter and `wrong-catch/` sources. The archived review and wrong-catch exporter still consume all five rescue painters. Keep the approved Freight study, its exporter and its Node tests intact.

No database migration, new activity key, new scoring rules, changes to `RunEngine`, or changes to the other four games' mechanics.

## Sequence

### S1 — Warehouse, ranked questions and train rules — essential

1. Preserve `PatrolMix.forPatrol`, slot order, introductory multiplication/division relationships and unique prompts. Give Freight a nonnegative-answer selection policy inside the existing bounded random selection and deterministic `Curriculum.indices` fallback. Leave default generation unchanged for every other caller.

   Existing curriculum bands include negative and zero answers. Band 40 has only three distinct strictly positive candidates and can occupy four slots. Include zero, retain signed operands and permit zero-valued cargo. Never take the absolute value of an answer, silently change bands or reroll complete patrols until one happens to fit.

2. Reproduce the approved warehouse using zero-based `(column,row)` coordinates. Start at `(2,6)` and dock at `(2,0)`. Use the seven shelf positions in `scene.js`, including the late layout's replacement of `(1,4)` by `(0,4)`. Preserve the seven crate positions and the approved 13-load example.

3. **Guarantee solvability by construction.** Maintain a small catalog of the approved normal and late layouts and their horizontal reflections. Every template contains a known simple path from start to dock. For example, the normal direct path is `ULLUURRUUU`, and the late path is `LURULURUUU`. Both visit `(1,5)` and `(2,2)`.

   Partition the actual target between the two guaranteed pickup cells. Prefer useful tens and remainder decompositions, including 10 and 3 for 13. For small targets use bounded nonnegative splits. Populate the alternate branch with a second decomposition where possible, including the two 5s shown for 13. Fill remaining positions with plausible decoys outside the protected path. Vary the decomposition, branch and reflection across questions.

   No shelf or incidental crate may invalidate the protected path. Since the path never revisits a cell, a train of any required trailing length can traverse it. Start cars queued beyond the entry and bring them onto the map as the engine advances. Freeze the complete board for retries. A player can always unwind to the starting position.

4. Implement a step history recording position and the actual pickup made by that step. The most recent predecessor always means undo, even when occupied by the first car. Undo restores the removed crate and load exactly. Other occupied cells, shelves and boundaries reject movement, illuminate the bumper and retain the load. Previously vacated floor is traversable without recollecting removed cargo.

5. Permit multiple valid solutions. Accept the arithmetic total of the collected crates, independent of the generator's protected route. A zero target also accepts an empty load at the dock.

Build and exercise the pure model before connecting it to the application.

### S2 — Delivery engine and interruption-safe settlement — essential

1. Write the question-six interruption tests first. Implement Freight phases with explicit transitions and immutable submitted-load details. Use the existing `RunEngine.answer` exactly once per ranked submission.

| Phase | Behaviour |
|---|---|
| Driving | Untimed collection and rewind. Deliver becomes available only when stationary in the dock with no active gesture. |
| Check | Lock input and show the complete submitted sum and crates on the belt for 900 ms of resumed time. |
| Spill | Display `TOO MUCH` or `TOO LITTLE` and tumble every submitted crate for 1,000 ms. Keep the engine at the gate. |
| Back out | Reverse along the actual last two arrival steps over 800 ms, then hold the outside pose for 400 ms. Preserve the submitted sum for feedback. |
| Retry | First miss restores the original board and starting train. Keep the answer hidden. |
| Lesson | Second miss shows the submitted load and worked solution only after backup has finished. Hold for **Try again**. |
| Assisted delivery | Reopen the same board after the lesson, with the answer available. Require a correct delivery for the carriage, without submitting a third ranked attempt. Further incorrect practice loads still play the rejection. |
| Locked | Show the solved equation, filled spaces, accepted crates and coupled carriage for 1,400 ms. Award ten points only for `FIRST`. |
| Done | Advance the resolved sixth exactly once and release the result. |

2. Keep scoring and presentation independent. `RETRY` stays unresolved. `CORRECTED` or successful assisted delivery earns a carriage without points. `REVEAL` already resolves the ranked question, so use that resolution through the assisted delivery and call `advance()` once. Couple one car per completed question. Enter question six with five cars.

3. Drive feedback from resumed frames. Discard overshoot at phase boundaries, require the phase to have been drawn before consuming its animation time, and bound individual animation advances so a stalled frame cannot skip the spill. Pause cancels steering and freezes phase, pose, submitted load and elapsed time. Home follows the existing `visibility(false)` path. Resume continues the same presentation without charging background time.

4. Separate final score protection from final presentation. The current `StationController.pause()` ticks and settles synchronously, and `GameViewModel.save()` immediately routes to Saving. Reusing that combination for an interrupted Freight rejection would reproduce the reported problem.

   - Freeze one launch receipt when question six becomes ranked-resolved. Submit it once through the existing non-cancellable, serialized store path.
   - Let `RankedSave` retain the pending, successful or failed outcome for that launch. While the delivery presentation is outstanding, completing the write must leave gameplay or Pause displayed.
   - Freight `settle()` cancels movement and preserves pending feedback. It must never advance an outstanding rejection, lesson or assisted delivery.
   - At normal presentation completion, consume the held outcome. Show Results on success, Saving while pending, or the existing retry screen on failure. Retry the identical receipt. Emit the completion cue once.
   - Explicitly leaving for the hub may abandon presentation while retaining a resolved score. Refresh the session before another launch, and prevent late callbacks from navigating over newer play. Board finish must retain the queued write. An unresolved sixth or earlier partial run earns nothing.
   - Keep existing completion timing for Patrol, Moon, Reactor and Rush.

5. Use the existing start, correct, incorrect and completion cues. Retain shared device Sound and Motion preferences.

### S3 — Approved rendering, controls and accessibility — essential

1. Port the visual grammar and geometry from `docs/mockups/freight-snake/scene.js`. Match the dark star field, steel framing, amber cargo, mint train lights and rails, striped dock, shelves, carriage orientation, live equation/load panel, six progress segments, score, Pause, low pad and Deliver button.

   Use the 720×1600 phone reference with 126-unit pitch, first-row centre at 405 and controls at 1308. Use the 720×1280 board reference with 103-unit pitch, first-row centre at 283 and controls at 1030. The board reference includes a 130-unit footer. Fit its game region into the actual post-`BoardChrome` content area. Draw no duplicate footer.

   Calculate uniform cell geometry from available safe width and height. Reserve control space before fitting the map. Keep squares square, readable two-line prompts, long sums, multi-digit crate values and the lesson inside the viewport. Preserve the compact board arrangement and phone-only bottom hints.

2. Implement both Motion ON controls.

   - Drag beginning on the engine. Map crossed grid boundaries into ordered cardinal steps, including fast pointer movement. Show the lead ring, dashed upcoming segment and illuminated travelled rail. Roll at approximately three squares per second and rotate each vehicle through its own turns.
   - Lift brakes at a cell boundary without executing the remaining queued route. Start again from the engine. Short dominant-axis swipes on the low pad steer one step, with repeated swipes extending the route.
   - Reject stale gestures after pause, phase changes, retries and motion changes. A blocked gesture cannot tunnel through a shelf or train.
   - Keep Deliver separate and disabled until the dock is stationary. Display the collected arithmetic at the dock. Lock steering and resubmission during feedback.

3. Match the approved spill and win compositions. Show every actual collected crate on the belt, adapting spacing for larger loads. Animate the entire rejected load falling and rotating together, then remove it before backing out. Never redraw discarded cargo as intact cargo in the lesson. For large accepted totals use grouped filled-space marks with the exact numeric total.

4. Match `phone-teach.png` with the dimmed warehouse, `YOUR LOAD`, worked explanation, solved equation and **Try again**. For addition crossing ten with two single-digit operands, derive the split, two-colour ten-frame and intermediate equations from the real operands. For other families use `RankedProblem.display` and the existing `WorkedStep` data. Keep the lesson renderer Freight-specific because the shared correction card hardcodes different teaching and action behaviour.

5. **Motion OFF** uses instant adjacent-square taps and four independent pad-arrow buttons. No auto-travel, interpolation, flashing, countdown or timed input. A wrong delivery holds the rejected load in a still frame. **Next** exposes the backed-out still, then an explicit action returns to retry or opens the lesson. Successful delivery holds a still locked-load frame until **Next**. Changing Motion during Pause preserves load, board, attempt and outstanding feedback, without skipping the rejected or outside state.

6. Expose actionable Compose semantics for Pause, the four directions, adjacent movement, Deliver, Next and Try again. Describe the question, load, available pickups, obstacles, undo, dock position, car count and current feedback. Include spoken worked equations on the lesson. Update semantics on discrete state changes even when no frame loop is active. Keep accessible stepping available without requiring drag gestures. Suppress underlying actions during pause or feedback.

   Use distinct minimum 58 dp control targets where the layout permits, with a 48 dp absolute touch minimum. Expand the still-mode steering pad vertically when needed to separate its arrows. Never overlap the Family HQ exit.

### S4 — Station replacement and cleanup — essential

1. Switch the catalog, hatch, `GameViewModel`, `MathApp`, earnings query and Results together to `Station.FREIGHT`. Keep the existing cargo hatch identity, frozen launch grade, mission `six`, rules 2 and activity `planet-catch`. Replay creates a fresh Freight controller using the refreshed pilot.

2. Replace Catch-specific session, hub, storage and render tests with Freight equivalents. Remove the old package and five resources in the same buildable change. Remove the unused drawing helpers and Catch sprite export branches. Check the remaining Rush callers and archived mockup exporters before deleting anything else.

3. Confirm `StationResults` shows the Freight title, accurate first-try and assisted counts, launch-grade best, shop credit and progression. Leave Device bests scoped to Sum Patrol.

### S5 — Version, documentation and release gate — essential

Set the version and packaging floor, update the living docs, run the complete gates and hand the exact APK and revision to the independent validator.

Each slice is a separate developer context with its relevant files and tests. S1 and S2 establish the model and lifecycle, S3 builds presentation, S4 performs the atomic replacement, and S5 closes release verification. Keep each context comfortably below 250k tokens and each code file below approximately 800 lines.

## Tests

All new Android tests live under `T`.

| File | Required coverage |
|---|---|
| `freight/FreightBoardTest.kt` | Enumerate every template, reflection, supported answer and car count 0–5. Independently replay a legal route through production movement rules and verify the resulting sum at the dock. Exercise the approved 13 example, both successful branches, zero, one and large totals. Check no coordinate conflicts or incidental pickups. |
| `math/RankedPatrolTest.kt` | Freight generation across saved counts 0–324, multiple seeds and a constant random source. Assert six distinct prompts, exact `PatrolMix` slots, valid expressions, nonnegative answers and preserved introductory facts. Explicitly cover four band-40 questions. Retain unrestricted generator tests. |
| `freight/TrainRouteTest.kt` | Turns, five-car occupancy, blocked tail, predecessor undo, repeated rewind to start, restoration of the exact pickup, crossing vacated track, duplicate values, boundaries and shelf collisions. |
| `freight/FreightEngineTest.kt` | First miss, second miss, assisted retry, underload, overload, successful correction, exact phase boundaries, long stalls, zero background progress, stale inputs, repeated Deliver, Motion changes and six-round scores of 0/50/60. |
| `freight/FreightControllerTest.kt` | Fake resumed clock, gesture cancellation, tick-before-input ordering, rendered-phase acknowledgement and exactly-once cues and completion. |
| `session/FreightSessionTest.kt` | Extract and replace the two Catch cases from `session/GameViewModelTest.kt`. First reproduce the interrupted sixth rejection using `vm.pause()` and `vm.visibility(false)`. Assert no premature Saving, Results or lesson, with a 60-second clock jump. Exercise fast, delayed and failed writes, identical receipt retry, explicit hub exit, queued completion after clearing, one progression increment and promotion replay. |
| `freight/FreightLayoutTest.kt` | Reference phone, compact phone, board and post-footer bounds. Square cells, inverse hit testing, no target overlaps, long equations, complete lesson and load panels. |
| `freight/FreightArtTest.kt` | Native Robolectric rendering of the dock, whole-load spill, backed-out pose, make-ten example, large labels and five-car turns. Replace the Cargo-specific coverage removed from `cockpit/DashboardTest.kt`. |
| `freight/FreightSemanticsTest.kt` | Follow `bonus/RushSemanticsTest.kt` with native graphics and Android accessibility-provider checks. Exercise actions, descriptions, bounds, no-animation updates, disabled Deliver, pause suppression and the still rejection sequence. |
| `hub/ShipHubTest.kt`, `hub/StationCatalogTest.kt` | Updated title, compact and tall label fit, hatch action, ranked membership and literal `planet-catch` identity. |
| `storage/GameDatabaseTest.kt` | Update enum references and assert historical `planet-catch` bests, receipt counts, shop earnings, grade separation and duplicate-write handling remain intact. |

Delete `T/catching/CatchEngineTest.kt` after replacing its applicable scoring, freeze, retry and settlement coverage. Its existing expectation that an interrupted sixth wrong answer immediately finishes is deliberately superseded.

The board solvability proof covers every generated layout by construction. The JVM test must also use an independent search over legal steps and occupied positions for representative generated rounds, including the longest train, so a stale generator witness cannot conceal a movement defect.

## Verification

Implementer runs the repository fast gate from the root with Node 22.

```powershell
npm ci
npm run lint
npm run format:check
npm run check:unused
npm test
dk check
```

Use the **folkvangr MCP**, project `astro-math`, to synchronize the exact revision, await successful synchronization, then run `fastCheck` and `androidDebug` serially. Inspect JVM results, lint reports, revision and `src/android/app/build/outputs/apk/debug/app-debug.apk`. Verify installed package metadata reports 0.1.25/26.

`CLAUDE.md` still specifies ANU-only Android checks. The dispatch and current lead handoff establish Folkvangr for this work. Never run Gradle or an emulator on Valhalla.

Check that the APK contains no Catch drawables and the application contains no old Catch controller, screen, engine or player-facing copy. Retain the literal storage key and historical documentation. Smoke-check Rush sprites and steering, the other ranked stations, Pause and replay.

No build or test was executed during this read-only planning pass.

## Validation

- Claim: Freight Snake matches the approved phone and board game, preserves prior scores and never interrupts a wrong delivery with teaching or Results.
- Metric: Visible phase order, resumed phase durations in milliseconds, premature transitions per interrupted delivery, saved score, shop credit, saved-question increment and preserved best.
- Method: Independent `validator` agent following `agents/validator.md`, on Folkvangr with a fresh job AVD and `-gpu host`. Compare pre-change SHA `9cebde4d6d9c65138414a1f5ff0dff9f5ccd3778` with the candidate. Use installed APKs and ordinary UI-generated questions and saves. No database edits, injected questions, producer screenshots or engine probes as acceptance evidence.
- Runs: One deterministic pass per device and interruption case per SHA. Three recordings per SHA for measured animation durations.
- Target: Zero premature transitions, all required visible states in order, complete interruption recovery, exactly one saved receipt and progression increment, unchanged historical best and correct shop credit. Compare animation durations to the approved 900/1,000/1,200 ms rejection phases within recording and display-frame tolerance, excluding paused time.
- Baseline: 9cebde4d6d9c65138414a1f5ff0dff9f5ccd3778, median 60 points, min-max 60-60, report .tmp/snake/validate/report.md (validator PASS on 82efa54)

The orchestrator records baseline evidence before developer dispatch. Record the existing Catch interruption symptom and historical save behaviour. Mark Freight-only cases absent on the baseline.

1. Use 720×1600 at 320 dpi and 1080×1920 at 160 dpi. Install the baseline debug APK, create a pilot through the UI, earn a 60-point Cargo Catch best, record balance and rank progress, then install the candidate in place with the same debug signer using `adb install -r <apk>`. Keep the pilot data.
2. Start phone mode using `adb shell am start -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity`. Start board mode from a fresh activity using `adb shell am start -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity --ez com.dirtyredz.astromath.dev.extra.BOARD_MODE true`.
3. Record a complete generated round on each device. Demonstrate actual engine tracing, braking, the low pad, pickup undo, shelf and tail rejection, a five-car delivery and a clean win. Compare the installed states side by side against the approved stills and playback, allowing generated numbers to differ.
4. Make a first wrong delivery and recover without revealing the answer. In separate rounds answer the first five correctly, miss question six twice, and interrupt the second rejection during the dock check, tumble and backup. Exercise Pause and Home separately on both devices. Wait longer than the entire reaction, resume through the appropriate route and inspect the recording frame by frame.
5. Require the remaining rejection to play before the lesson. Confirm the rejected crates do not reappear intact. Finish the assisted delivery, observe 50/60, the retained 60-point best, exactly 50 additional shop points and six additional saved questions. Reopen offline and verify the records again.
6. Repeat the final rejection in Motion OFF. Confirm the rejected load remains still indefinitely, Next shows the outside pose, and the lesson waits for the explicit action. Exercise a Motion change during a paused rejection. Inspect Android accessibility nodes using `uiautomator` and operate the directional controls without dragging.
7. Verify the board footer remains separate and usable during driving, rejection, lesson and pause. Check Back, footer exit and the 180-second idle return. Reopen after a resolved sixth interrupted by board exit and after an incomplete run. Only the resolved round receives credit.

Retain recordings, frame evidence, APK revision and report. Delete decoded `*.rgb` files after measurement and job-owned emulator disks and build caches on completion or failure. Never clean a folder containing `.anu-workspace.json`.

## Docs

| File | Update |
|---|---|
| `docs/DECISIONS.md` | Record the approval of `6c5e8dc`, replacement of Cargo Catch, retained storage identity and complete rejection before teaching. |
| `docs/FEATURES.md` | Replace the Catch walkthrough with tracing, backing up, delivery, growing train, assisted play, Motion OFF and earnings. |
| `docs/ARCHITECTURE.md` | Describe constructive warehouse generation, resumed presentation phases, protected final receipt and delayed Results navigation. |
| `docs/GOTCHAS.md` | Replace the unconditional Catch sixth-settlement guidance with Freight's split between durable scoring and presentation. Document zero answers, tail undo and interruption tests. |
| `STRUCTURE.md` | Replace `catching/` entries with `freight/`, document `RankedSave`, update drawing responsibilities and mark the Freight study approved. Preserve enforced homes. |
| `docs/mockups/README.md` | Identify Freight Snake as the approved replacement and clarify that the older Android sprite exporter now generates Rush resources only. |

## Open questions / assumptions

- **Ranked arithmetic.** Freight selects nonnegative answers within the existing bands. This preserves the approved additive cargo model at the cost of reduced expression variety in some advanced bands. Other stations retain their full curriculum. Negative cargo and multiplication gates are deferred.
- **Second-miss retry.** The approved lesson visibly says **Try again**. Treat this as unscored practice on the same frozen board until correct delivery, preserving `RunEngine`'s existing two-attempt resolution.
- **Final score protection.** A resolved sixth remains eligible for immediate durable saving even while feedback is pending. Normal Pause and Home preserve the unfinished presentation. Explicit departure may abandon it. Existing process-death limitations remain unchanged.
- **Visual fidelity.** The native Family HQ footer and accessibility minimums take precedence over the illustrative footer dimensions. Preserve the approved composition within the remaining safe region.
- **Docket.** The item body confirms mockup approval. Read-only `dk list` and `dk show` reported `DOCKET_NOT_A_REPO` in this sandbox despite Git recognizing the worktree. No item was modified. The implementing worktree must run `docket guide` before its first item write, claim dk-c9499c35, release it when finished and run `dk check` before pushing. Keep dk-2b76a57e until Freight Snake ships, as its recorded owner ruling specifies.