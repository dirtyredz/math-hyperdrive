# Cockpit cleanup (dk-52f7b516, dk-bf154ca2, dk-ac780364)

## Chosen scope

Lead decision, 2026-12-28, after plan-trimmer. Build only this; the sections below are background and lose where they differ.

| Item | Choice | Why |
|---|---|---|
| Drop dk-52f7b516 with the evidence below | kept | The meter it describes was removed. |
| Reproducing test in `CockpitEngineTest.kt`, then no "All clear!"/solved equation during BEAM and SPLIT (one branch in `CockpitScreen.kt` `description()` using `chain()`); assert it still appears at final CLEAR and in the outgoing JUMP, not after Continue | kept | The one real defect. |
| Stage-local progress (including Motion OFF = 1) in `FlightGeometry.kt`, used by `AsteroidArt.kt` | kept | One owner for chain timing. |
| Move `impact` into `CockpitEngine`, used by dashboard, canvas, screen and `AsteroidArt.shieldHit` | kept | dk-ac780364. |
| One "historical, superseded by ..." line above the stale sequence sections of `astro-math-approach.md` and `astro-math-action.md`; owner asks and Chosen scope untouched | kept | dk-bf154ca2 third bullet. |
| Version 0.1.20 code 21 (`version.properties`, `packaging.test.mjs`) | kept (essential) | The batch ships. |
| `ShotTimeline.kt` extraction, shared clear-visibility rule, `applyImpact` rename | cut (extraction belongs to S2, `astro-math-s2.md`) | Not needed for any item. |
| New `ShotTimelineTest.kt`, `CockpitSemanticsTest.kt`, `MissDrawTest.kt` and impact boundary tests | cut | Existing tests cover unchanged logic. |
| `STRUCTURE.md`, `ARCHITECTURE.md` updates | cut | No file or contract moves. |
| Provider-level validator harness, frame captures, long emulator checklist | cut | Replaced by the small validation below. |

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "starting at 3 AM i want you to start getting more work done, we have plenty of backlog to work through" — owner, 2026-12-28, via Skippy | C1–C4 | Review the disposition of all three backlog items against the current tree. Play generated six-question patrols on the installed candidate and confirm that accessible feedback follows the visible shot sequence without changing gameplay. | kept |

## Goal

Consolidate Sum Patrol shot timing and impact ownership, correct premature accessibility feedback and retire obsolete implementation instructions. Preserve the existing offline game, rendering, scoring, controls and phase durations.

Diagnosis: none (three structural review tasks with directly inspectable ownership and timing requirements, confirmed as cleanup work in `docs/handoffs/math-hyperdrive-handoff-lead-v0119.md:13–17`).

### Verified scope

Reviewed `main` at `f775dcb`. Kotlin paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/astromath/cockpit/`.

| Item | Sub-point | Evidence | Disposition |
|---|---|---|---|
| `dk-52f7b516` | Dashboard derives completed questions from index and phases | Historical `a5dc755:Dashboard.kt:43–49` calculated ENERGY this way. Commit `4502322` removed the dashboard calculation. Commit `3f18312` removed the meter and its computed property. Current `Dashboard.kt:14–16,74–82` indexes cached current-question labels only during AIM. | **Drop** |
| `dk-52f7b516` | Expose completed questions from CockpitEngine | `docs/plans/astro-math-cockpit.md:35,84,186–187` records removal of ENERGY and retention of the current question number. `../game/RunEngine.kt:15–18,42,54–60` distinguishes resolution from advancement. `FlightCanvas.kt:22–24` uses the index for planetary scenery. No completed-question display remains. | **Drop** the item as superseded. No unused getter or replacement meter. |
| `dk-bf154ca2` | Duplicate chain timing | `FlightGeometry.kt:87–97` calculates stage boundaries and score visibility. `AsteroidArt.kt:73–92` independently calculates normalized thirds for fragments and explosions. | **Keep** |
| `dk-bf154ca2` | Premature “Shield hit!” | `CockpitScreen.kt:100–103` handles MISS before impact. `Dashboard.kt:10–12` supplies the same impact predicate consumed by `FlightCanvas.kt:30–37`. `CockpitEngine.kt:118–121,128–143` already distinguishes incoming misses from impact. | **Drop** the reported symptom. Retain regression coverage. |
| `dk-bf154ca2` | Premature “All clear!” | `CockpitEngine.kt:190–201` sets success on release. `CockpitScreen.kt:104–106` immediately announces the solved equation. `FlightCanvas.kt:46–48` and `Dashboard.kt:114–117` wait for the visible clear or outgoing jump. | **Keep** |
| `dk-bf154ca2` | Superseded approach sequence | `docs/plans/astro-math-approach.md:3–8,47–57` retains obsolete timing, projection, instruments and impact instructions. Step 5 remains imperative despite explicit deferral. | **Keep** |
| `dk-bf154ca2` | Superseded action sequence | `docs/plans/astro-math-action.md:128–141,165–166,181–186` retains grip, dodge and untimed-arithmetic instructions beneath overriding scope. Lines 228 and 264 repeat superseded requirements. | **Keep** |
| `dk-ac780364` | Engine ownership of impact | `Dashboard.kt:10–12` owns the predicate consumed at `Dashboard.kt:55,81`, `FlightCanvas.kt:32,37` and `CockpitScreen.kt:102`. `CockpitEngine.kt:16,27,154–161` already owns impact duration, teaching and shield deduction. `AsteroidArt.kt:101–114` separately infers impact from the absence of MISS. | **Keep**, including the nested art consumer. |

The earlier coordination proposal in `docs/plans/astro-math-s2.md:95,174` predates the current cockpit. Retain its `ShotTimeline` extraction. The later impact item explicitly assigns impact ownership to `CockpitEngine`.

## Placement

Let `A` denote `src/android/app/src/main/kotlin/com/dirtyredz/astromath/cockpit/` and `T` its mirror under `src/android/app/src/test/kotlin/`.

| File | Responsibility and change |
|---|---|
| `A/ShotTimeline.kt` **new** | Extract `Chain`, stage selection and `displayScore` from `FlightGeometry.kt`. Own stage-local progress and the successful-clear visibility rule shared by canvas and accessibility. Pure calculations over existing engine state, following the small timing helpers in `Miss.kt` and `jump/Jump.kt`. |
| `A/FlightGeometry.kt` | Retain viewport, projection, hit testing, controls and fragment destinations. Remove shot timing and the resulting unused scoring import. |
| `A/CockpitEngine.kt` | Own the read-only impact predicate alongside teaching. Retain phase transitions and shield deduction. Consume the extracted timeline for advancement. |
| `A/AsteroidArt.kt` | Draw the supplied stage and progress. Consume engine impact directly. Remove independent timing and impact calculations. |
| `A/FlightCanvas.kt` | Coordinate drawing using the shared timeline and engine impact. Use shared clear visibility for the first-hit reward. |
| `A/Dashboard.kt` | Remove the impact extension. Retain cached wave labels, instrument formatting and drawing. Consume shared shot and engine state. |
| `A/CockpitScreen.kt` | Gate successful accessibility feedback on the shared visible milestone. Preserve existing Compose frame observation, gesture handling and companion description. |
| `T/ShotTimelineTest.kt` **new** | Pure boundary and progress tests for both successful shot durations and motion modes. |
| `T/CockpitEngineTest.kt` | Extend existing phase, score, description, impact and settlement coverage. Keep additions small enough to remain below approximately 800 lines. |
| `T/CockpitSemanticsTest.kt` **new** | Exercise actual Compose accessibility descriptions through the Android provider using the existing native-graphics Robolectric pattern. |
| `T/MissDrawTest.kt` | Extend existing impact drawing checks across the teaching boundary. |
| `docs/plans/astro-math-approach.md`, `docs/plans/astro-math-action.md` | Retire contradictory historical instructions without rewriting owner approvals. |
| `STRUCTURE.md`, `docs/ARCHITECTURE.md` | Record the extracted responsibility and visible feedback contract. |
| `docs/plans/cockpit-cleanup.md` | This implementation plan and subsequent validation record. |

No changes to `RunEngine`, `PatrolController`, `PresentedFrame`, jump timing, storage, audio, other stations or application navigation.

**Tradeoff.** Keep the existing `CockpitEngine` extension style for shot presentation calculations. It avoids a second mutable simulation or a new per-frame state container. Keep accessibility wording in `CockpitScreen.kt` because the only change there is its choice of milestone.

## Sequence

### C1 — Record dispositions and lock down existing behaviour — essential

1. In the implementation worktree, run `docket guide` before the first item write. Recheck the three bodies with `dk show --json` and claim the work through Docket.
2. Record the evidence for dropping `dk-52f7b516` through Docket. Preserve its history. Record the already-correct shield sub-point within the remaining `dk-bf154ca2` work.
3. Add a reproducing test for the premature success description before altering production code. Exercise both FIRST and CORRECTED while the beam and fragments are visible.
4. Establish passing characterization cases for score visibility, outgoing jump, preview, final clear, impact, teaching and game over.

The early-clear assertion must fail on the original implementation. Keep the existing shield assertions passing.

### C2 — Consolidate impact ownership — essential

1. Move the existing impact predicate unchanged from `Dashboard.kt` into `CockpitEngine`. Rename the private shield-deduction transition to `applyImpact()` for an unambiguous distinction between observation and mutation. Update its two callers in `tick`.
2. Keep the existing timing contract.

| State | Impact | Teaching |
|---|---|---|
| MISS | No | No |
| RETRY or REVEAL, age 0–499 ms | Yes | No |
| RETRY or REVEAL, age 500 ms onward | No | Yes |
| GAME_OVER, age 0–499 ms | Yes | No |
| GAME_OVER, age 500–1,499 ms | No | No |

3. Have dashboard status and alert colour, canvas branches, screen descriptions and `AsteroidArt.shieldHit` consume the engine predicate. Remove the local `phase != MISS` inference.
4. Preserve the immediate GAME_OVER overlay and “Shields down!” description throughout its existing 1,500 ms duration. Keep reduced-motion expiry's direct impact and the existing animated MISS paths.

The `PatrolController` cue dispatch and `CockpitEngine.proceed` eligibility remain unchanged.

### C3 — Extract the shot timeline and align accessibility — essential

1. Extract stage selection and displayed score into `ShotTimeline.kt`. Keep the existing `chain()` and `displayScore` call shapes where practical. Give stage and local progress one authoritative calculation, with no independent thirds arithmetic in drawing.
2. Preserve the current integer-time boundaries.

| Shot | BEAM | SPLIT | CLEAR begins | Final-question completion |
|---|---|---|---|---|
| HIT | 0–216 ms | 217–433 ms | 434 ms | 650 ms |
| CORRECTED | 0–299 ms | 300–599 ms | 600 ms | 900 ms |

Preserve the existing fractional interpolation inside each stage. Motion OFF retains stage timing and uses fully advanced static fragment and explosion progress. Outside HIT and CORRECTED there is no active chain.

3. Update `CockpitEngine.tick`, `AsteroidArt.asteroids`, `FlightCanvas`, dashboard status and solved-equation rendering to consume the extracted calculations. Keep the first-hit score hidden through BEAM and SPLIT. Preserve corrected scoring at zero and the existing first-hit-only `+10`.
4. Define one successful-clear visibility rule for the canvas reward and accessibility description. It requires a successful attempt and either a visible CLEAR stage or an outgoing JUMP before the next question appears.

   `CockpitEngine.kt:123–127` enters JUMP immediately at CLEAR when another question exists. A check restricted to `Chain.CLEAR` would therefore suppress the first five successful announcements.

5. Preserve these presentation distinctions.

| Situation | Accessible feedback |
|---|---|
| BEAM or SPLIT | Neutral “Sum Patrol.” No solved equation or clear announcement. |
| Final-question CLEAR | Existing “All clear!” and solved equation. |
| Successful outgoing JUMP | Existing “All clear!” and solved equation. |
| Incoming JUMP from 710 ms | Existing next-question prompt without its answer. |
| Continue after REVEAL | Existing next-question wording. No successful-clear announcement or reward. |
| Motion OFF successful hold | Existing solved feedback for the 360 ms outgoing hold. |
| DONE | Existing completion description without accessing `run.current`. |

6. Preserve `CockpitScreen.kt:31–42,73–76` frame observation and `PatrolController.kt:91–97` frame publication. The final question crosses into CLEAR without a phase transition. Accessibility must update on that frame.

Do not change the dashboard's existing NEXT QUESTION status during JUMP, the solved display after Continue, the 1,100 ms passage, or the current animation geometry.

### C4 — Retire stale instructions and close the batch — essential

1. Update both historical plans as specified under Docs. Preserve owner wording, approved scope, historical validation evidence and unrelated future slices.
2. Refresh living documentation and run all gates.
3. Record the independent comparison, update the two retained items through Docket and release all claims when finished. Follow the repository's existing verification workflow for any outstanding family-device acceptance.

### C5 — Prepare the next patch version — optional

Only include this step if the batch is selected for a standalone release.

- `src/android/app/version.properties` currently contains `versionCode=20` and `versionName=0.1.19`. Advance to code 21 and `0.1.20` if this is still the next release.
- `src/android/app/packaging.test.mjs:9–15` must then name `0.1.19` as the predecessor and require a code greater than 20, including the assertion message.

Recheck the published predecessor before changing either file. `docs/GOTCHAS.md:66` requires both changes for shipping. The cleanup and debug validation require neither. Leave all other release configuration and `scripts/owner/` untouched.

## Tests

| File | Coverage |
|---|---|
| `T/CockpitEngineTest.kt` | Reproduce premature success descriptions first. Check both shot types at release, the last millisecond before clear, the first clear frame, outgoing JUMP, incoming preview and DONE. Cover final-question success, Continue without success and reduced-motion holds. Preserve existing score and advancement assertions. |
| `T/ShotTimelineTest.kt` | Test the exact boundaries above, representative interior progress, reduced-motion static progress, null stages outside successful shots and delayed ticks crossing a boundary. Compare progress against independently specified expected values. Ensure first-hit score reveal and corrected scoring agree with the milestone. |
| `T/CockpitEngineTest.kt` | Check impact and teaching at 499 and 500 ms for RETRY, REVEAL and GAME_OVER. Confirm third-impact restart at 1,500 ms, one deduction per impact, and no teaching or save during game over. |
| `T/CockpitSemanticsTest.kt` | Follow `bonus/RushSemanticsTest.kt:34–77` with SDK 35 native graphics, a real `PatrolController`, generated patrols and a controlled clock. Render `CockpitScreen`, advance frames explicitly and inspect Android provider descriptions after snapshot application. Verify node bounds and class before checking wording. Cover the same-phase final clear, successful outgoing jump, incoming preview, wrong-answer MISS, timeout and impact. Preserve the companion suffix. |
| `T/MissDrawTest.kt` | Retain the three numbered rocks and bolt ordering checks. Exercise actual canvas selection at impact and teaching boundaries, including reduced motion. |

Retain existing `DashboardTest.kt:146–168` pixel hashes and label reuse checks without rerecording them. Run existing `ApproachTest`, `PatrolControllerTest`, `jump/JumpTest`, `session/GameViewModelTest` and storage tests unchanged.

Use generated questions for integration checks. Derive correct and incorrect taps from the actual question choices. Fixed arithmetic fixtures remain appropriate for isolated boundary tests.

## Verification

Run the documented Node 22 gate from the repository root, in order.

```powershell
npm ci
npm run lint
npm run format:check
npm run check:unused
npm test
dk check
```

On ANU only, use the existing `anu.commands.json` profile `android36-jdk21`.

1. Submit `anu_sync` and await successful completion with `anu_job`.
2. Submit `fastCheck` through `anu_run`. Await success and inspect the revision, JVM results and lint reports.
3. Submit `androidDebug` serially. Verify the same revision and the debug APK under `src/android/app/build/outputs/apk/debug`.

On Folkvangr, use a portrait phone emulator with `-gpu host`. Play generated patrols with Motion ON and OFF. Confirm the following behaviour.

- Current question numbering remains 1 / 6 through 6 / 6. No ENERGY meter appears.
- Correct shots preserve beam, fragments, bursts, solved equation, score reveal and planetary passage.
- Corrected shots earn zero. Continue grants no reward.
- Wrong taps and expiry retain their existing distinct sequences. One shield disappears at impact.
- The final shield triggers the existing restart. A completed perfect patrol saves 60 exactly once.
- Pause and resume preserve flight timing and preview descriptions.

Physical wall-board checks remain deferred under `docs/handoffs/math-hyperdrive-handoff-lead-v0119.md:8–9`.

No Gradle, emulator or windowed tests on Valhalla. No builds or tests were run during planning.

## Validation

- **Claim:** The cockpit's accessibility description no longer announces the clear or the solved equation before the clear is drawn.
- **Metric:** Count of premature or missing clear descriptions.
- **Method:** Independent validator writes its own scratch JVM test of `description()` (not the implementer's) and runs it on ANU against `f775dcb` and the candidate, with literal milliseconds: HIT at release, 433 and 434 ms; CORRECTED at release, 599 and 600 ms; final-question clear; outgoing JUMP; Continue after reveal. On the candidate, also one patrol on the installed debug APK on a Folkvangr emulator (`-gpu host`) with Motion ON and one with Motion OFF, including a miss and the final clear.
- **Runs:** 1 per SHA.
- **Target:** 0 premature and 0 missing.
- **Baseline:** f775dcb, 4 premature, 0 missing (C:\\Users\\dirty\\AppData\\Local\\Temp\\val-f775dcb-20261228-0851\\report.md)

## Docs

| File | Update |
|---|---|
| `docs/plans/astro-math-approach.md` | Mark superseded sequence portions historical, particularly steps 2–4. Explicitly retire the deferred step 5 imperative and obsolete allocation verification. Mark cut placement and test instructions accordingly. Link the current cockpit, rank and architecture references. |
| `docs/plans/astro-math-action.md` | Mark the obsolete S1 review states and implementation instructions historical. Retire the indefinite-hover test and untimed-arithmetic documentation directives. Preserve Chosen scope, owner asks and later roadmap sections. |
| `STRUCTURE.md` | Assign projection and controls to `FlightGeometry.kt`, shot stage/progress and visible clear to `ShotTimeline.kt`, and impact/teaching transitions to `CockpitEngine.kt`. |
| `docs/ARCHITECTURE.md` | Explain the shared shot milestone, successful outgoing JUMP versus final CLEAR, and the engine-owned impact window. |

Leave `docs/DECISIONS.md` and `docs/FEATURES.md` unchanged. Existing product decisions and gameplay descriptions remain valid. No new operational gotcha is expected.

## Open questions / assumptions

- **No owner ruling required.** `dk-52f7b516` refers to a removed display. Dropping the obsolete implementation task preserves the later approved cockpit design and the owner's quoted backlog request.
- The accessibility contract concerns the description published for the current rendered game state. Actual speech scheduling remains under Android and the user's assistive technology. No new announcement service or presentation clock is planned.
- The existing successful outgoing JUMP counts as visible clearance, including its reduced-motion solved hold. A revealed-answer Continue remains distinct.
- Assume this batch is integrated without a standalone release unless the orchestrator selects C5.
- `dk list --json` and `dk show --json` returned `DOCKET_NOT_A_REPO` in the read-only planning environment despite Git confirming the requested worktree and revision. The three authoritative Markdown bodies were read directly. No item writes or claims were made. Reconfirm Docket access and item state in the implementation worktree before changing dispositions.