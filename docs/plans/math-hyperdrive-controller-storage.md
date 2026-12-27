## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “Work the 8 P3 items filed from the post-0.1.10 structural review, in Docket priority order, batching small ones, checking each first.” — Skippy, 2026-12-27 | 1, 2 | Check both claims against production callers, confirm their relative Docket order, then independently gate each extraction using generated patrols and native SQLite. | kept |
| 2 | “wants a full work stream tonight” — Skippy, 2026-12-27 | 1, 2 | Both assigned items reach independently mergeable revisions with successful remote reports and the real-save continuity checks below. | kept |

These are the two items assigned to this plan within the eight-item work stream. The remaining items stay with the orchestrator.

## Goal

Extract patrol orchestration from `GameViewModel` first, then patrol persistence from `GameDatabase`. Preserve gameplay, navigation, audio, save identity, progression, existing SQLite data and transaction boundaries.

**Diagnosis: none (two structural extractions with no reported malfunction).**

## Placement

Both claims are supported and worth the churn.

- **dk-e20be9b4** — `GameViewModel.kt:184–239` constructs patrols, advances the engine, publishes frames, selects cues and initiates saves. `CockpitScreen.kt:57–83` splits input and timing mutations between the engine and view model. A single controller gives these operations one owner and makes their ordering independently testable.
- **dk-fb179ae4** — `GameDatabase.kt:119–200` embeds progression counts, standings, historical records, duplicate detection and commit policy in session assembly and transaction orchestration. `ShopStore.kt:25` independently reads receipt earnings. The existing `ShopStore` extension-function pattern provides a natural extraction boundary.

Paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/astromath/`. Test paths use the corresponding `src/test/kotlin/com/dirtyredz/astromath/` root.

### Slice 1 — dk-e20be9b4

| File | Responsibility |
|---|---|
| `cockpit/PatrolController.kt` **new** | One controller per launch. Own the frozen `PatrolLaunch`, generated questions, private engine, resumed clock, observable phase/frame, input commands, presentation feedback, cue decisions and single completion notification. Lives beside the simulation and drawing contracts it coordinates. |
| `session/GameViewModel.kt` | Extract the preceding responsibilities. Retain navigation, loading, settings, foreground state, audio resource lifetime, shop state, pending receipt, save/retry and results. Hold the current controller. |
| `cockpit/CockpitScreen.kt` | Adapt Compose gestures, geometry, drawing, accessibility and frame notifications to the controller. Remove direct engine mutation and generic engine-action dispatch. |
| `MathApp.kt` | Pass the current controller, foreground state, equipped companion and pause callback to the cockpit. Keep lifecycle and Back routing unchanged. |
| `cockpit/PatrolControllerTest.kt` **new, test** | Exercise orchestration independently of navigation, storage and Android audio playback. |
| `session/GameViewModelTest.kt` **test** | Migrate flight drivers to controller commands. Retain navigation, lifecycle, save and retry integration coverage. |
| `storage/GameDatabaseTest.kt` **test** | Migrate the two VM-driven patrol tests in this slice so it merges independently. |

**Boundary tradeoff.** Give the controller a thin drawing entry point that delegates to existing `Art.flightView` and exposes the existing description through a read-only operation. This couples orchestration to the cockpit drawing contract, but keeps the mutable engine private without introducing a duplicate render model or rewriting the rendering helpers. Expose only the observations needed by the screen and existing tests.

### Slice 2 — dk-fb179ae4

| File | Responsibility |
|---|---|
| `storage/PatrolStore.kt` **new** | Internal `SQLiteDatabase` extensions for the roster query with ranked counts, ranked and historical best reads, receipt earnings, and validated receipt/best writes. Keep small internal result types alongside their queries. |
| `storage/GameDatabase.kt` | Retain `SQLiteOpenHelper`, schema creation and upgrades, preferences, pilot mapping and selection, transaction ownership, session assembly, fallback policy and `PlayerStore` implementation. Delegate runtime patrol SQL. |
| `storage/ShopStore.kt` | Delegate receipt earnings to `PatrolStore`. Retain purchase costs, ownership, equipment and purchase validation. |
| `storage/GameDatabaseTest.kt` **test** | Add native SQLite characterization and rollback cases through the existing public storage API. |

**Boundary tradeoff.** Keep the combined pilot/progress query in `PatrolStore` and its cursor-to-`Player` mapping in `GameDatabase`. Preserve the single grouped join and document the projection order at that boundary. Splitting it into per-pilot queries or introducing a general database abstraction would add cost without serving another caller.

Both slices update `STRUCTURE.md` and `docs/ARCHITECTURE.md` at repository root and under `docs/` respectively. All files remain comfortably below the approximately 800-line cap.

## Sequence

### Slice 1 — dk-e20be9b4

1. **essential** — Establish lifecycle characterization in `GameViewModelTest`. Cover completion during the final pause/background tick and ensure it cannot be overwritten by navigation. Run against the existing implementation before extraction.

2. **essential** — Introduce `PatrolController` and its independent tests. Inject the existing monotonic clock, a live reduced-motion accessor, a cue playback callback and a synchronous completion callback accepting `RunCommit`. Keep `CockpitEngine`, `RunEngine`, `ProblemGenerator`, `PresentedFrame` and the gameplay rules unchanged.

   - Freeze the selected player and run ID once. Generate from the saved patrol count and construct the engine with the launch level and current motion preference.
   - Distinguish initial launch from resume. Emit START once. Game-over continues to restart the existing question list without another launch or save.
   - Provide named operations for frame advancement, press, release, cancellation, teaching continuation, presentation, draw feedback, pause and resume. Keep the generic tick-then-action helper private.
   - Gate timed actions to resumed flight. Press and cancellation remain unticked. Release and continuation tick first. Publish a frame on every accepted update, including unchanged phases.
   - Preserve presentation timestamp conversion, refresh-rate compensation, token handling and the separate first-MISS-draw path. Keep refresh-rate assignment before drawing and MISS notification afterward.
   - Emit BOLT on HIT/CORRECTED, MISS on MISS, KNOCK on RETRY/REVEAL/GAME_OVER. DONE produces one frozen receipt and stops further updates. Provide a save-success notification for COMPLETE.

3. **essential** — Switch `GameViewModel`, `MathApp`, `CockpitScreen` and both VM-driving test files together. Remove the old flight fields, engine-action API and duplicated phase handling.

   - Hub Play, Results replay and the successful Fly load all create a fresh controller through the same launch path. `ShipHub`, `Results` and `PlayerPicker` retain their existing VM calls.
   - Pause and background spend time up to the edge before suspending. Recheck the route after ticking because completion can synchronously enter SAVING, FAILED or RESULTS. Resume only foreground FLIGHT. Leaving a paused patrol never commits.
   - Keep `GameAudio` enabled according to foreground and mute state across all screens. Preserve release in `onCleared`. The controller selects cues through the injected playback callback.
   - On DONE, the VM stores the exact receipt and starts its existing asynchronous save. Retry reuses that object. Notify the controller of success only after installing the returned session and entering RESULTS.
   - Key Compose effects, presentation listeners, gestures and derived observations to the current controller. Preserve pointer identity, touch slop, consumption, cancellation in `finally`, AIM-only targeting and frame-driven redraws. A disposed controller cannot advance a replacement patrol.

4. **essential** — Update the slice’s living documentation, run the complete verification gate and prepare an independently mergeable revision before starting storage work.

### Slice 2 — dk-fb179ae4

5. **essential** — Add missing storage characterization cases to `GameDatabaseTest` against the existing implementation. Preserve its SDK 35 Robolectric native SQLite configuration.

6. **essential** — Extract runtime read queries into `PatrolStore` and switch `GameDatabase.session()` and `ShopStore.shop()` to them.

   - Retain the grouped rules-2 receipt count per pilot, zero-count fallback for pilots without receipts, roster insertion order and historical-grade mapping. A failed count remains fatal.
   - Preserve all-pilot ranked records for the selected pilot’s earned grade, plus all rules-1 history for the activity and mission. Keep raw totals and ordering unchanged.
   - Keep mandatory selection, pilot and shop reads outside the optional leaderboard catch. Only a records-query `SQLException` may yield empty records/history on ordinary loads.
   - Preserve shop credit as a `Long` sum across eligible `CREDIT_RULES`, all grades, the existing activity and mission. Continue subtracting recorded purchase prices in `ShopStore`.

7. **essential** — Extract receipt validation and writes from `GameDatabase.complete()` into one transaction-scoped operation returning the stored best and improvement flag.

   - Match an exact retry by run ID, pilot, launch grade, activity, mission, rules and score. Validate the original ordinal using earlier same-pilot, same-rules receipt row IDs. Return the original improvement flag and result best.
   - For a fresh run, reject stale saved counts, compare against the launch-grade best, append exactly one receipt and update the best only when improved. Preserve first-zero improvement, tie behavior and conflicting-ID rejection.
   - Keep `GameDatabase.complete()` responsible for the existing transaction, strict session refresh and `CommittedRun` assembly on both paths. Propagate SQL failures to the existing transaction wrapper. No nested transaction, separate connection, post-commit refresh or swallowed write error.
   - Leave `load`, `select`, `save`, `updateShop`, `PlayerStore` and all VM storage callers externally unchanged.

8. **essential** — Confirm schema and migration SQL are unchanged, update the storage documentation and independently run the complete verification gate.

## Tests

### Slice 1

**Retain existing coverage**

- `GameViewModelTest` covers arrival, paused/background time, MISS draw timing, jump previews, reduced motion, game-over restart, stale presentation reports, failed promotions, receipt identity, delayed loads and saves.
- `CockpitEngineTest`, `ApproachTest`, `FlightGeometryTest`, `MissDrawTest`, `DashboardTest`, `JumpTest` and `RunEngineTest` cover simulation, deadlines, rendering and scoring. Keep their existing engine-level contracts.
- `GameDatabaseTest.flyShortcutCommitsGeneratedPatrolForChosenPilotOnly` and `all312PatrolsThroughReplayThenPracticeAndOfflineReopen` exercise generated patrols through the VM and real SQLite.
- `SoundCuesTest` covers synthesized samples only.

**Add**

- `PatrolControllerTest` — use production generated patrols, a controlled monotonic clock and recorded cue/completion callbacks. Assert launch identity, cue order and exactly-once dispatch, unchanged-phase frames, cancellation, deadline-winning release, stale presentation rejection, separate MISS draw accounting and no completion during game-over.
- `GameViewModelTest` — complete the final question exactly at pause and background edges with queued IO. Assert one pending save, no PAUSE overwrite, repeat callbacks cannot queue another save, failed retry retains receipt identity and successful replay starts a distinct patrol. Cover leaving and replacing a patrol while an old callback remains available.

### Slice 2

**Retain existing coverage**

- `GameDatabaseTest` covers preference-only creation, v1/v2 upgrades, migration rollback, missing receipts, independent pilots, rank progression, the complete ladder plus practice, conflicting receipts, stale launches, delayed duplicates and best-write rollback.
- `ShopStoreTest` covers earnings, idempotent retries, equipment persistence, failed writes and concurrent purchases.
- `PlayerSessionTest` covers historical ordering and separation from ranked standings.

**Add to `GameDatabaseTest`**

- Earn points, buy and equip a companion, then make the best table unavailable in the isolated test database. Ordinary loading retains counts, balance and equipment with empty standings. An exact receipt retry fails its strict refresh.
- Force a required shop refresh failure during a fresh completion. Assert failure and unchanged receipt and best rows, then restore the dependency and verify the same receipt succeeds once.
- Save zero twice with successive valid launches. The first improves, the tie does not, and duplicate replay preserves each original outcome.
- Interleave two pilots and a later improved best, then retry an earlier receipt. Verify original result metadata, latest selected session, unchanged receipt count and unchanged credit.

## Verification

Run for each mergeable slice from a real Git worktree. Before item writes, run `docket guide`, confirm the filtered P3 listing and both item bodies through `dk`, claim the current item and release it when finished.

**Repository fast gate** — Node 22, repository root, in documented order.

1. `npm ci`
2. `npm run lint`
3. `npm run format:check`
4. `npm run check:unused`
5. `npm test`
6. `dk check`

**Android gate** — ANU only. Run `anu_sync`, await successful `anu_job`, then submit `fastCheck` and `androidDebug` serially through `anu_run`, awaiting each job. Confirm the intended revision, compilation, lint, JVM/native SQLite reports and debug APK. Never run Gradle, an emulator or windowed tests locally.

**Running-app continuity**

- Use an existing compatible installation with actual saved pilots, played patrols and shop purchases. Record roster, selected pilot, ranks, standings, historical scores, balance and equipment before installing each compatible revision.
- Exercise Play, Fly, replay, both motion settings, mute, pause, background, correction, three-shield restart and leaving a patrol. Confirm unchanged timing, cues, input locks and save behavior.
- Complete a patrol, reopen offline and verify exactly one progression increment and score credit for the flying pilot. Check that the other pilot and historical records remain unchanged.
- Review the diff for unchanged database version 3, schema, stored formats, package names, application IDs, signing profile and key. Preserve Math Hyperdrive throughout owner-visible text.

No builds or tests were run during planning.

Validation: none (behaviour-preserving refactors with no comparative or owner-visible change claimed).

## Docs

| Document | Update |
|---|---|
| `STRUCTURE.md` | Add the controller and patrol storage homes, narrow the existing VM/database descriptions and retire only the corresponding completed debt references. |
| `docs/ARCHITECTURE.md` | Describe controller ownership, VM completion handoff and transaction-scoped patrol storage, including strict versus optional session records. |
| `docs/GOTCHAS.md` | No change needed. Existing presentation, receipt ordering, migration and shop-fallback warnings remain applicable. |
| `docs/DECISIONS.md`, `docs/FEATURES.md` | No product decision or feature change. |

`STRUCTURE.md` describes the review as P2 findings only, while both item bodies explicitly identify P3 follow-ups. Correct that wording when refreshing the affected debt entries. The rename entry in `docs/DECISIONS.md` also abbreviates the application identity. Preserve the actual build configuration, including the release `.debug` and development `.dev` suffixes documented in `GOTCHAS.md`.

## Open questions / assumptions

- No owner ruling is required for either extraction. The eight-item request remains the parent work stream. This plan covers the two assigned items in their specified order.
- Docket returned `DOCKET_NOT_A_REPO` in this snapshot. The checked-in item bodies establish the claims and relative ranks `zzt` then `zzw`. Reconfirm live status and priority in the implementation worktree before claiming either item.
- Leave `dk-a00bd0e7`, `dk-6e27e035`, `dk-2dde3ea1`, `dk-2e02ee49`, `dk-ac780364` and `dk-174c4184` outside both slices. In particular, preserve shop orchestration, historical-grade behavior, append-only practice receipts and current package boundaries. Do not edit `game/RankCatalog.kt`, `math/PatrolMix.kt` or `players/Player.kt` during the parallel rank work.
- Keep the existing mixed VM and database responsibilities that belong to separate work items. The two extractions establish narrower ownership without expanding into unrelated cleanup.
## Chosen scope

Written by the lead 2026-12-27. The trim pass did not run: the host refused file reads to subagents.

- Slice 1, controller extraction (dk-e20be9b4): **kept**; it is the item.
- Slice 2, patrol storage extraction (dk-fb179ae4): **kept**; it is the item. Built after slice 1.
- New tests: **cut** to `PatrolControllerTest` plus the pause/background-edge completion case, and for storage the zero/tie and earlier-receipt retry cases; other listed cases are **cut** where existing tests already cover them.
- Manual running-app continuity: **deferred** to the emulator validation run on Folkvangr before release; no owner step.
- Docs (STRUCTURE.md, ARCHITECTURE.md): **kept**, short.

## Validation

Added 2026-12-27 after the first sign-off; replaces the earlier "Validation: none". Before SHA 3e07e27, after SHA f5c15be (or a later head with identical `src/`). Pass/fail repros, 1 run per SHA.

### A. Patrol extractions keep installed behaviour (dk-e20be9b4, dk-fb179ae4)
- Claim: installing the new build over the old keeps saved pilots, and play behaves the same.
- Metric: pass/fail per check below.
- Method: debug APKs of both SHAs from the same build machine. Emulator on Folkvangr with `-gpu host`, throwaway AVD. Install the before APK; make two pilots; finish patrols with one; buy a companion if the balance allows; record roster, selected pilot, rank, records, balance, equipment (screenshots and the app database via `run-as`). Install the after APK over it and record again. Then finish one patrol, force-stop, reopen offline; also pause, background, leave a patrol, replay and mute. Run the same play steps on the before APK for comparison.
- Target: recorded state identical after upgrade; exactly one new receipt and its credit for the flying pilot; other pilot unchanged; no crash; pause/leave/replay/mute match the before build.
- Baseline: measured by the validator in the same run.

### B. Publisher leaves nothing behind (dk-f9d2924d)
- Claim: a publish attempt, successful or failed, removes its work folder and uses one prior-APK slot.
- Metric: count of leftover `.tmp/release-*` attempt folders and of prior-APK slots.
- Method: drive `src/android/releases/publish.mjs` of each SHA with faked external commands and fake APK files (no network, no real publish, no signing secrets), one successful and one failed attempt.
- Target: after = 0 leftover attempt folders and 1 prior slot in both attempts; before shows the leftover.
- Baseline: measured by the validator in the same run.

### A2. Remaining continuity cases (added 2026-12-27 after sign-off round 2)
- Metric: pass/fail per case, same before/after SHAs and setup as A.
- Method: seed the before install's save with an older-rules (rules 1) historical best and receipt alongside real play, upgrade to the after APK and check the historical score still shows. On both builds: Fly, motion on and motion off, a wrong answer with its correction, and losing all three shields (restart, no receipt).
- Target: every case behaves and displays the same on both builds; no crash.

### A3. Old-rules best earned by play (added 2026-12-27, Skippy's ruling after sign-off round 3)
- Metric: pass/fail.
- Method: build the last pre-ranks release (rules 1) and the candidate with matching debug signers; on the pre-ranks build earn a historical best by playing patrols (no database edits); record it in the database and on screen; install the candidate over it and record again. Folkvangr emulator, `-gpu host`.
- Target: the same best and receipts in the database and on screen before and after; no crash.

### Results (2026-12-27)
- A and B: PASS (`.tmp/validate-p3/report.md`).
- A2: PASS (`.tmp/validate-p3b/report.md`); its historical score was seeded.
- A3: PASS. Before 42d025f586dce7a6109906fcae8ea25c0ef92b03 (v0.1.8), after f5c15bea126dfcd49e2b8e5636ee065b8904177b. Best 60/60 and receipts 60 and 50 earned by play, identical after upgrade; 110 shop points; schema 2 to 3; no database edits; no crash (report `C:\Users\dirty\projects\math-hyperdrive\.tmp\validate-p3c\report3.md`).
- Skippy ruled that a PASS releases with no further review round (sign-off round 3 had said ESCALATE on the seeded score).
