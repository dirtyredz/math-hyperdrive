# Reactor Repair meltdown redesign (dk-bebd1f65)

## Chosen scope

Lead, 2026-12-28, after plan-trimmer. Where this differs from the body below, this wins. One developer.

| Item | Decision | Why |
|---|---|---|
| Approved art exported as transparent layers (chamber.mjs, sprites.mjs, drawable-nodpi), loaded with plain remember/imageResource | keep | owner asks 2 and 3 |
| 30 s round balance, +8 s on first or corrected answer, frozen in teaching/feedback/pause, 6 repairs, explosion 1.5 s then restart with nothing saved, KNOCK cue | keep | owner ask 1 |
| Layout for tall phone, board, compact; Motion OFF keeps the countdown, still art | keep | |
| Fire layer alpha flicker when Motion is on | keep; no particles or new blast animation | gets-worse must read as alive, cheaply |
| Accessibility | keep existing labels and roles; add time left, online count and explosion text | |
| Tests | extend ReactorEngineTest, ReactorLayoutTest, ReactorSessionTest only | |
| Docs | FEATURES, DECISIONS, STRUCTURE, docs/ARCHITECTURE.md, two lines in GOTCHAS (expiry before input; failure is not done) | |
| Off-thread decode and readiness gate, MathApp cache across pause, input-generation token, puzzle identity retention, spoken threshold announcements, sprite/semantics/countdown test files, packaging resource test, APK budget, determinism check, extra layout sizes, ReactorSprites.kt | cut | no owner ask; no measured problem |
| Version | 0.1.22 (23) | release when green |
| packaging test version floor raised with the version bump | keep | release convention |

## Validation

Replaces the body section. Independent validator on a Folkvangr emulator (-gpu host), candidate APK, one AVD at a time, one run per layout (phone, board); baseline is one screenshot of the old reactor (features absent).
- Play a perfect round and capture all seven machinery states; compare with the approved PNGs.
- Let a two-repair round expire; capture at 24, 10, 3 and 0 s.
- Time one +8 s award and the initial 30 s expiry.
- Restart leaves rank, shop balance and best unchanged.
- One pause check and a Motion OFF glance; no clipping or overlap.
- Baseline: main after v0.1.21 (old reactor).

---

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "reactor repair, needs to have a coutndown to the reactor exploding and getting progressivly worse, each correct answer adds time  until it explodes with a peice of the reactor visiably being fixed, redesign the reactor with these 6 stages so i can approve it." — owner, 2026-12-28 11:07 AM CT | S1–S4 | Play generated ranked questions in the installed app. Observe 30 seconds initially, eight seconds added per correct submission, six distinct repairs, escalating danger and round failure at zero. | kept |
| 2 | "can we improve the quality some the flames and damage looks cartoonish" — owner, 2026-12-28, on the first mockup | S1, S3 | Compare installed phone and board captures of broken coils, torn rails, fire and explosion against the revised artwork at `f21114e`. | kept |
| 3 | "Approve, build it" — owner, 2026-12-28 12:34 PM CT, on the second mockup `f21114e` | S1–S5 | Complete and fail actual rounds on both layouts. Compare all six repair transitions, countdown feedback and final ignition against the approved study. | kept |

## Goal

Replace Reactor Repair's informational elapsed timer and binary reactor illustration with the approved six-repair reactor, a shared 30-second countdown, eight-second correct-answer bonuses and an explosion that restarts a failed round. Preserve ranked puzzles, teaching, scoring, successful saves and accessibility.

Diagnosis: none (owner-approved feature redesign).

## Placement

**Rendering decision — export layered sprites from the approved source.** Keep Android Canvas for composition, live text, controls and lightweight animation. The approved `combustion.mjs` uses five-octave turbulence, repeated domain warping, additive bloom and hundreds of particles. Reproducing that work in Kotlin would introduce substantial rendering and visual-matching risk. Offline rendering preserves the approved material finishes and combustion detail.

Integrate both mockup commits `5a004dd` and `f21114e` onto `3814605`, retaining current main's application changes. The approved directory is absent from main.

| Path | Responsibility |
|---|---|
| `docs/mockups/exports/reactor-meltdown/{index.html,stage-1.png…stage-6.png,countdown.png,meltdown.png,before-after.png}`, `docs/mockups/reactor-meltdown/{combustion.mjs,metal.mjs}` | Bring across the approved references and original drawing sources unchanged. |
| `docs/mockups/reactor-meltdown/chamber.mjs` | Extract the chamber, core, backing and effect composition from `export.mjs`. Expose independently renderable layers sharing the approved geometry and ordering. |
| `docs/mockups/reactor-meltdown/export.mjs` | Retain the review-sheet exporter, consuming the extracted chamber composition. |
| `docs/mockups/reactor-meltdown/sprites.mjs` | New offline, deterministic Android artwork exporter using the existing browser capture infrastructure and transparent canvas output. Keep it independent of the historical comparison exporter and its `git show` dependency. |
| `knip.json` | Register both standalone exporters. |
| `src/android/app/src/main/res/drawable-nodpi/reactor_*.png` | Checked-in lossless chamber layers at a common origin and resolution. No text, questions or controls baked into sprites. |
| `src/android/app/packaging.test.mjs` | Check the resource inventory, dimensions and compressed asset budget in the existing Node gate. |

Android paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/astromath/`.

| Path | Responsibility |
|---|---|
| `reactor/ReactorCountdown.kt` | New pure countdown rules, time awards, displayed seconds and danger thresholds. |
| `reactor/ReactorEngine.kt` | Own the editing, teaching, repair, explosion and successful completion transitions. Retain the existing draft and attempt rules. |
| `reactor/ReactorController.kt` | Bind readiness, input generation and failure cue to the existing resumed station clock. |
| `reactor/ReactorLayout.kt` | Shared drawing and touch geometry, including countdown, chamber, compact deck and teaching bounds. |
| `reactor/ReactorSprites.kt` | Decode and retain immutable chamber layers for the active Reactor screen. |
| `reactor/ReactorChamber.kt` | Compose the appropriate backing, repaired machinery and danger effect. Own lightweight visual motion. |
| `reactor/ReactorArt.kt` | Replace the old core drawing with scene composition, header and countdown. Extract equation, tray and feedback drawing. |
| `reactor/ReactorDeck.kt` | Extract and adapt equation, chips, progress segments, teaching, success and failure panels from `ReactorArt.kt`. |
| `reactor/ReactorScreen.kt` | Host the artwork, frame loop, discrete accessibility state and phase-appropriate controls. |
| `MathApp.kt` | Give Reactor one stable composition location across FLIGHT and PAUSE so the sprite cache survives the pause overlay. Preserve other routes. |

Keep `EquationPuzzle`, `RunEngine`, `StationController`, `GameViewModel`, storage, results, shared drawing and correction code unchanged. The existing lifecycle and receipt contracts support this feature.

Keep the established flat feature packages and files below approximately 800 lines.

## Sequence

### S1 — essential — Preserve and export the approved artwork

1. **essential** — Integrate the study and extract the chamber composition. Preserve its seeded combustion, layered gradients, irregular fractures, exposed copper, wiring, alarms, gold bands, lens, sparks and debris. Regenerate the review frames in scratch space and compare against the approved PNGs before changing the Android renderer.

2. **essential** — Export a small set of reusable layers in the source chamber's coordinate system, centred on the core. Use a common 440 × 248 design-unit crop at 2× resolution, giving 880 × 496 pixels per layer. Preserve the original 880 × 480 combustion raster centred within it.

   | Layer family | Variants |
   |---|---|
   | Backing | Calm, warning, critical, safe. Include corresponding pipes, alarms, outer fractures and ambient glow. |
   | Machinery | Seven configurations indexed by completed repairs 0–6. Keep coils, core and rails in the original paint order. |
   | Foreground effects | Warning sparks, critical fire and explosion. Include safe stars in the final machinery configuration. |

   Preserve alpha through browser rendering and verify recomposition over the approved ink background. The export command must run from the repo root using `node docs/mockups/reactor-meltdown/sprites.mjs`. Android builds consume committed resources without Node, Chrome or Git history.

3. **essential** — Establish resource budgets. Fourteen full-size ARGB layers occupy approximately **23.3 MiB decoded**, before GPU copies. Target **≤4 MiB additional debug APK size**, measured against the same build configuration. This is an estimate and acceptance budget, pending measurement. Use lossless optimization or trim transparent margins with explicit registration offsets if necessary.

   Decode off the UI thread once per active Reactor composition. Retain across pause, release references on navigation away, and avoid per-frame bitmap creation or pixel processing. A normal frame draws two or three filtered bitmaps plus live Canvas UI. This trades APK and resident memory for predictable drawing cost and faithful artwork. Avoid a full-frame animation atlas.

### S2 — essential — Implement the countdown and round rules

4. **essential** — Introduce `ReactorCountdown` with integer milliseconds and one round-wide balance. Start at 30,000 ms. Add 8,000 ms exactly once on each FIRST or CORRECTED resolution. Preserve fractional seconds and allow the balance above 30 seconds.

   | Remaining time | Presentation |
   |---|---|
   | Above 12 seconds | Mint clock and cool backing |
   | Above 5 through 12 seconds | Gold clock, red warning lamps, heated backing and sparks |
   | Above zero through 5 seconds | Red clock, outer cracks, smoke and turbulent flames |
   | Zero | `EXPLOSION`, `0:00`, empty meter and blast |
   | Six repairs | `REACTOR`, `SAFE`, full mint meter and blue ignition bolt |

   Display positive durations rounded upward to the next whole second, formatted `m:ss`. Light one of 15 meter segments per two remaining seconds, capped visually at 15. Use precise milliseconds for expiry. An earned bonus can cool the chamber immediately.

5. **essential** — In `ReactorEngine`, separate the countdown from animation and feedback age. Charge time only while foreground, resumed, ready and accepting edits. Start after the first playable frame is ready so cold asset loading cannot consume the opening allowance.

   Keep the existing 190 ms chip slide and 1,200 ms successful feedback hold. Freeze the countdown during both teaching outcomes and the successful hold. Discard transition overshoot when opening the next editing opportunity.

   | Event | Repair and clock | Ranked treatment |
   |---|---|---|
   | Edit, swap, Undo, Reset | Clock runs, no repair | No attempt |
   | Correct first submission | Repair one part, add eight seconds | +10 |
   | First miss | Freeze during worked example. Try again resumes the same balance and draft. | Zero points |
   | Correct retry | Repair one part, add eight seconds | Zero points |
   | Second miss | Fit the solution and complete one guided repair. Freeze through Continue. No time award. | Zero points |
   | Sixth resolution | Restore ignition immediately and permanently stop the countdown | Existing successful settlement |

   Continue never submits again. Preserve the actual submitted row for teaching and whole-row correctness. The sixth correct answer earns its bonus internally, with SAFE taking visual precedence.

6. **essential** — Derive repair progress from the current question index and whether it has resolved. Keep danger independent of progress.

   | Completed repairs | Approved visual state |
   |---:|---|
   | 0 | Stage 1, both coils broken, rails torn and glass cracked. “All systems failing” |
   | 1 | Stage 2, left coil restored with five gold bands |
   | 2 | Stage 3, right coil restored |
   | 3 | Stage 4, lower rail joined and mint lamps lit |
   | 4 | Stage 5, upper rail joined |
   | 5 | `countdown.png`, sealed glass and gold power switch. “Core sealed” |
   | 6 | Stage 6, blue bolt, stars and “Reactor online!” |

   The source contains six repair transitions from a damaged initial configuration. Preserve the separate fifth-answer frame and the final ignition. A worsening clock must never undo a repaired part.

7. **essential** — At expiry, enter an explicit locked explosion state, independent of `Attempt` and `done`. The existing `StationController.update` ticks before input, so expiry wins an exact tie. Guard every editing and teaching action in the engine. Capture an input generation in screen callbacks and reject it after explosion, restart or a question transition, including when the tick itself crosses the transition.

   Display the blast and “Reactor exploded! Restarting round” for 1,500 ms of resumed time, following Sum Patrol's GAME_OVER duration. Play one existing KNOCK cue through the supplied audio callback. Then call `RunEngine.restart()`, restore 30 seconds, clear score, attempts, draft, history and animation state, and restart circuit one. Retain each constructed `EquationPuzzle` by question index so randomized extra chips also stay fixed.

   Failure produces **no RunCommit, save, rank credit, shop credit, best update or Results screen**. Preserve previously saved progress. Pause or background during the blast freezes its remaining hold. Back to hub discards the attempt.

   Reserve `done` for successful completion. Preserve `settle()` on the sixth FIRST, CORRECTED or REVEAL, including pause or background before Continue. Keep the existing save retry identity and refreshed-rank replay.

### S3 — essential — Match the approved screen on both layouts

8. **essential** — Rework `ReactorLayout` around the actual safe viewport in `MathApp`. Maintain uniform width-based projection and the reserved `BoardChrome` footer.

   - **Tall phone:** At 412 × 915 design units, match the approved header at Y7–73, clock at Y81–134, chamber centred at (206,234) with scale 0.81, deck beginning at Y329 and bottom controls around Y833–901.
   - **1080 × 1920 board:** Measure after insets, footer and route centring. Target approximately 0.70 chamber scale with roughly 170 design units of clear height. Compact vertical gaps and chip pitch while retaining large physical targets.
   - **Compact phone:** At 320 × 569 dp, reserve approximately 125 design units for header and clock, 120 for the chamber, and the remainder for the deck. Compress decorative gaps, equation padding and label spacing. Keep three answer rows and bottom controls within bounds. Recalculate teaching separately to fit dots or three worked steps.
   - Derive every visual and hit rectangle from the same layout. Maintain distinct **58 dp minimum** interactive targets. Keep the entire assembly visible without stretching or letting fire cover the countdown or equation.

9. **essential** — Compose the approved appearance in `ReactorArt`, `ReactorChamber` and `ReactorDeck`. Replace Elapsed with score, level and accurate `n of 6 online`. Draw the separate segmented clock, repair title, six progress cells, framed equation, checked chips, gold contacts, feedback panel and bottom actions in the approved palette and proportions.

   Show the `+8 s` badge during correct-answer feedback, including corrected answers. Show `+10` only for FIRST. Name the next repair and reserve “Power restored!” for ignition. Preserve the real generated chip counts, singleton columns, signed operands, two-line definitions and advanced answer-only questions.

   Motion ON uses restrained alarm brightness, drifting embers, repair pulses and a brief expanding blast settling into the approved explosion frame. Keep the detailed fire texture visible. Reuse fixed paints and geometry without growing shared gradient caches every frame.

### S4 — essential — Integrate lifecycle and accessibility

10. **essential** — Keep the countdown active in both Motion modes. Motion OFF snaps chip placement and repair states, uses still warning, flame and explosion artwork, and suppresses pulses, drifting particles and scaling. Retain readable feedback holds and the same failure deadline.

    Preserve the shared tick-to-event-time pause behavior. Freeze remaining milliseconds, teaching, input, draft, repair progress and blast age across Pause and background. Resume from the retained state after any settings changes. Keep Family HQ's independent 180-second idle deadline.

    Use one stable Reactor screen composition across FLIGHT and PAUSE, with the existing `StationPause` overlay. Keep decoded artwork scoped to this composition. Ignore late readiness notifications from a departed or superseded game.

11. **essential** — Extend the screen's derived Compose state beyond its existing puzzle/draft/outcome fields. Include whole seconds, danger band, completed repairs, feedback, failure, motion and readiness. Leave continuous animation age in the draw path.

    Provide TalkBack descriptions for the current equation, circuit number, online count, repaired component, remaining time, Motion state, bonus, stopped teaching clock, explosion/restart and SAFE. Preserve the submitted row and spoken worked equations. Keep the existing selected-chip descriptions and button roles.

    Make remaining time available on focus. Announce meaningful transitions once, including warning, critical danger, earned bonus, explosion and ignition. Avoid automatic speech on every second or frame. Remove gameplay actions during failure, feedback, pause and background.

### S5 — essential — Complete regression coverage and acceptance

12. **essential** — Add the tests below, update living docs, run both gates and submit the installed-build comparison to the independent validator. Keep versioning and publication separate from this feature.

The five slices form one developer-sized implementation. No new rendering framework, audio system, persistence migration or shared station redesign is required.

## Tests

Kotlin test paths are relative to `src/android/app/src/test/kotlin/com/dirtyredz/astromath/`.

| File | Coverage |
|---|---|
| `reactor/ReactorCountdownTest.kt` — new | Initial balance, fractional time, negative deltas, exact 12/5/0-second boundaries, meter saturation, minute rollover, repeated bonuses and zero clamping. |
| `reactor/ReactorEngineTest.kt` — extend | All seven machinery configurations, six repair transitions, FIRST/CORRECTED/REVEAL awards, double submission, danger cooling, frozen teaching and feedback, exact expiry, large stalls, repeated failures, retained puzzle identities and successful final settlement. Replace the existing 600,000 ms editing wait in `wrongSignWithRightTotalKeepsOriginalLessonAndDraftUntilReveal`. Retain the long reveal wait. Preserve the exhaustive ranked-band suite. |
| `reactor/ReactorLayoutTest.kt` — extend | Replace the old core-size expectation. Check actual timer, chamber, equation, card and action clearances at 320×569, 360×800, 412×915, 1080×1920 and post-footer board dimensions. Exercise teaching true and false, both socket depths and 58 dp targets. |
| `reactor/ReactorSpritesTest.kt` — new | Native-graphics Robolectric resource decode, common registration, transparent overlays, all repair/danger combinations, stable cache across pause and readiness before time charging. |
| `reactor/ReactorSemanticsTest.kt` — new | Follow `bonus/RushSemanticsTest.kt` with native graphics and Android accessibility-provider checks. Verify descriptions, roles, bounds, selection, threshold announcements, bonus, teaching, restart, SAFE, stale actions and suppression behind Pause. |
| `session/ReactorSessionTest.kt` — extend | Use the existing injected clock. Cover delayed readiness, exact-deadline Submit, pause/background at zero, Motion toggles, one failure cue, restart with no writes, repeated expiry after partial points and recovery to one successful receipt. Preserve sixth-resolution save failure/retry, promotion and replay coverage. |
| `src/android/app/packaging.test.mjs` | Validate expected lossless resources, PNG dimensions and compressed payload. Ensure the approved full-screen review images stay outside Android resources. |

Run existing `game/RunEngineTest.kt`, `session/GameViewModelTest.kt`, `session/ClearedSaveTest.kt`, `storage/GameDatabaseTest.kt` and the other station suites unchanged.

## Verification

From the repository root with Node 22, run the documented fast gate in order.

`npm ci` → `npm run lint` → `npm run format:check` → `npm run check:unused` → `npm test` → `dk check`

On a suitable artwork-export host, regenerate the sprites twice with `node docs/mockups/reactor-meltdown/sprites.mjs`. Check stable output with the same browser version and inspect the reconstructed approved frames.

**Android builds on ANU only.** Submit `anu_sync`, await successful `anu_job`, then submit `fastCheck` and `androidDebug` serially using `anu_run`, awaiting each job. Verify the synced SHA, lint and test reports, and APK under `src/android/app/build/{test-results,reports,outputs/apk/debug}`.

Confirm the running app's legibility, chip selection, countdown, teaching, blast, restart, sixth-answer feedback, Results and unobstructed board exit. Installed comparison belongs to the independent validator on Folkvangr. No Gradle, emulator or windowed tests on Valhalla.

No builds, exports or tests were performed during planning.

## Validation

- **Claim:** Reactor Repair visibly matches the approved repair and meltdown sequence, awards the specified time, restarts failed rounds without saving and preserves successful ranked progression with smooth rendering.
- **Metric:** Countdown seconds, bonus milliseconds, completed repair states, warning transitions, expiry and restart times, points, saved questions, shop balance, bests, screenshot landmark positions in 412-wide design units, APK bytes, p95 frame duration in milliseconds and janky-frame percentage.
- **Method:** Independent `validator` under `agents/validator.md`. Build matching debug APKs on ANU for baseline `381460586ed5029968852b03489cb3a6372f659c` and candidate. Run disposable API 36 AVDs on Folkvangr with `-gpu host`, one at a time. Use 824×1830 at 320 dpi and 1080×1920 at 160 dpi. Launch with `adb -s <serial> shell am start -W -S -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity`, appending `--ez com.dirtyredz.astromath.dev.extra.BOARD_MODE true` for board.
  1. Create pilots through the UI. Use generated ranked questions without seeded saves, injected time, database edits or developer-only stage selectors. Record the playable viewport excluding insets and footer. Capture the baseline's existing reactor and elapsed-time behavior.
  2. Record a six-first-answer round. Capture the damaged opening, each repaired part, the fifth solution and bonus, the sixth SAFE state and Results. Time a fifth submission at approximately 0:20 and confirm 0:28. Compare against `stage-1.png` through `stage-6.png` and `countdown.png`, allowing for actual puzzle values and available chip counts.
  3. Complete two repairs, then wait without further answers. Capture the chamber at 24, 10, 3 and 0 seconds. Compare the same repaired machinery against all four panels of `meltdown.png`. Inspect fractured alloy, copper, sparks, flame detail, smoke, bloom, fragments and the white-hot blast centre against the revised half of `before-after.png`.
  4. Observe automatic restart, question and chip identity, score reset and absence of Results. Leave and reopen offline. Verify unchanged rank, shop balance and prior best. Recover with a new successful attempt.
  5. Miss once, wait at least 35 seconds on teaching, retry correctly, then miss another question twice and Continue. Finish the remaining four on first attempts. Confirm 40 points, six saved questions and 40 shop points. Exercise pause and background during editing, bonus, explosion and sixth reveal. Repeat in Motion OFF. Inspect TalkBack with accessibility enabled.
  6. Measure APK byte differences directly. For performance, warm up one round, disable recording and screenshot polling, then run `adb -s <serial> shell dumpsys gfxinfo com.dirtyredz.astromath.dev reset`. Play matched editing, repair and danger intervals. Collect `adb -s <serial> shell dumpsys gfxinfo com.dirtyredz.astromath.dev framestats` immediately after transitions. Deduplicate valid samples and calculate FrameCompleted minus IntendedVsync. Record refresh rate and report median and range.
  7. Retain MP4s, comparison PNGs, raw timing evidence and reports. Use scratch directories. Clean decoded RGB frames, disposable AVD disks and validator build caches on success or failure. Never clean a directory containing `.anu-workspace.json`.
- **Runs:** Three interleaved measured runs per SHA per layout for timing and frame metrics. One deterministic gameplay and visual sequence per SHA, layout and Motion mode. Record baseline feature absence explicitly.
- **Target:** All six repairs individually visible in the approved order. No missing material or combustion layers. Tall-phone header, timer and deck landmarks within five design units of the normalized approved frame. No clipping, obscured controls or stretched chamber on either layout. Thirty active seconds to initial expiry within 0.25 seconds, eight-second awards within one displayed second, warning at 12 seconds, critical at five, one explosion and restart after 1.5 resumed seconds within 0.25 seconds. Zero failed-round credit or duplicate saves. Perfect round earns 60. Guided round earns 40 as specified. Additional APK size ≤4 MiB. At 60 Hz, median transition p95 ≤33.4 ms, zero transition stalls above 100 ms and median jank ≤baseline +2 percentage points. Report unreliable pacing evidence as inconclusive.
- **Baseline:** pending

## Docs

- `STRUCTURE.md` — Add the revised study, sprite exporter, Android resource home and separated Reactor responsibilities.
- `docs/ARCHITECTURE.md` — Describe the shared round balance, readiness, independent repair and danger state, explosion restart, sprite lifetime and successful settlement.
- `docs/FEATURES.md` — Explain 30 seconds, eight-second awards, six repairs, assisted solutions, failure and Motion OFF.
- `docs/DECISIONS.md` — Record the 2026-12-28 approval of `f21114e`, superseding the earlier informational timer and binary reactor artwork.
- `docs/GOTCHAS.md` — Document expiry-before-input, failure versus `done`, randomized chip retention, sixth reveal settlement and asset-loading time.
- `docs/mockups/README.md` — Link the approved revision and document separate review and Android sprite exports.

Retain the historical S2c plan. Its no-deadline rule and old visual references are superseded by this approval.

## Open questions / assumptions

- **Motion OFF.** Assume the countdown remains active because it is the central Reactor rule, following Sum Patrol's timed reduced-motion precedent. Catch and Rush remain untimed in that mode.
- **Teaching and reveals.** Assume teaching is untimed. A second miss completes the guided repair under the existing ranked rules, earning neither points nor time. A correct retry earns eight seconds.
- **Failure retry.** Assume automatic restart after 1,500 ms on the same ranked questions, following Sum Patrol. No additional failure screen or retry button.
- **Time ceiling.** Assume no gameplay cap. Only the segmented display saturates at 30 seconds.
- **Approved stages.** Interpret the six visible repairs using the source's seven machinery configurations, including the damaged starting state and separate gold-switch frame. Preserve the existing generated puzzle constraints despite the illustrative three-chip columns.
- **Release scope.** Preserve the pending 0.1.21 work. Version bump, signing and publication remain separate release work.
- **Docket.** `dk list` and `dk show` returned `DOCKET_NOT_A_REPO` despite Git recognizing the checkout. The readable item body matches the brief. Its open note predates the supplied second-mockup approval. No item writes or claims were made in this read-only planning session. Before implementation, run `docket guide`, claim `dk-bebd1f65` in the implementation worktree, reconcile the superseded discussion with the owner through the normal Docket process, and release the claim when finished.