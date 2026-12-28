# Math Hyperdrive board mode (dk-44b2f64f), 0.1.18

## Chosen scope

Build only this. The draft below is detail; where they differ, this section wins.

| Item | Decision | Why |
|---|---|---|
| BoardSession + MainActivity wiring as in Star Sling, incl. recheck on resume | keep | the board contract; the recheck is a few lines and covers device sleep |
| BoardChrome footer, Back priority (incl. picture picker), keyboard input reporting | keep | three exits; software keyboards bypass onUserInteraction |
| Hide the update button/installer on board | keep, with a `board` flag in SettingsScreen | no ManualUpdates.kt extraction: regression risk to phone updates |
| BoardSessionTest; one activity case "extra true enables, absent does not" | keep | minimal wiring check |
| Full activity test matrix, new ClearedSaveTest cases, packaging.test floor | cut | existing tests cover the save path, which does not change |
| Locker "Settings" relabel | defer | cosmetic |
| docs/family-hq-handoff.md | keep, short: contract table, `.debug` suffix correction, requirement list | Family HQ lead plans their own repo |
| Version 0.1.18 / code 19 | keep | release |
| Validation: baseline recorded as "feature absent", no key-event run, one 1080x1920 pass through all stations plus phone-unchanged check | keep | low risk, shorter run |
| Family HQ side and wall-board check | outside this repo / owner step | row 3 stays open until both happen |

---

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 3 | "Its going to follow the same pattern for starsling for being used on the board" â€” owner, `docs/plans/astro-math-action.md`, row 3 | S3â€“S4 | Launch the signed game from Family HQ on the locked wall board, complete real patrols, return through the persistent button, Android Back and inactivity, then reopen and verify saved scores and progress. | kept |

## Goal

Ship **dk-44b2f64f** in Math Hyperdrive **0.1.18**, adding Star Slingâ€™s opt-in board session, persistent Family HQ return, awake screen and fixed three-minute idle exit while preserving ordinary phone behavior. Deliver the exact launcher contract to the Family HQ lead and leave physical kiosk acceptance outstanding until the owner completes it.

Diagnosis: none (planned feature absent from 0.1.17).

## Placement

Relative to `src/android/app/`, let `A` denote `src/main/kotlin/com/dirtyredz/astromath/` and `T` denote the corresponding `src/test/kotlin/com/dirtyredz/astromath/`.

| File | Responsibility and placement |
|---|---|
| `A/board/BoardSession.kt` â€” new | Pure Kotlin board opt-in and elapsed-time deadline, following Star Slingâ€™s corresponding class. Injectable monotonic clock, saved last-input timestamp and remaining-time calculation. |
| `A/board/BoardChrome.kt` â€” new | Board-only Compose layout, accessible return button and reserved space outside the game viewport. Extract the board presentation responsibility from the activity and routing layer. |
| `A/MainActivity.kt` | Android intent parsing, window flag, activity-scoped deadline scheduling, user interaction, recreation and `finish()`. |
| `A/MathApp.kt` | Pass board callbacks through the existing composition root, select Android Back behavior and wrap the complete route tree in board chrome when enabled. Retain the existing portrait sizing and game lifecycle. |
| `A/players/PlayerEditor.kt` | Report soft-keyboard text changes and disable the picture pickerâ€™s nested Android Back handler during board sessions. |
| `A/players/Locker.kt` | Use â€œSettingsâ€ for the board entry while preserving the existing phone label and installed version. |
| `A/settings/SettingsScreen.kt` | Keep shared device controls and version information. Extract the existing manual update workflow into `A/settings/ManualUpdates.kt` and compose it only on phones. |
| `T/board/BoardSessionTest.kt` â€” new | Deadline, input and recreation contract. |
| `T/board/BoardActivityTest.kt` â€” new | Robolectric coverage for launch extras, activity lifecycle, window flags and exit wiring. |
| `T/session/ClearedSaveTest.kt` | Extend existing native SQLite coverage for abandoned play and retained completed scores across immediate reopen. |
| `src/android/app/version.properties` | Set `versionName=0.1.18`, `versionCode=19`. |
| `src/android/app/packaging.test.mjs` | Advance the previous-release floor to code 18 and check the board launch identity against the existing package contract. |
| `docs/family-hq-handoff.md` â€” new | Cross-repository launch, distribution, maintenance and owner acceptance contract required by the MVP. |
| `STRUCTURE.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, `docs/FEATURES.md`, `docs/GOTCHAS.md`, `docs/ROADMAP.md` | Record the implementation and outstanding integration checks. |

Keep `GameViewModel`, controllers, `MathApplication`, database schema, manifest, signing configuration and publisher unchanged. The manifest already exports the correct activity. Existing save ordering covers activity closure.

The settings extraction is deliberate. Its current file owns both reusable preferences and the complete installer workflow. Leaving both together would make board containment depend on hiding individual controls.

## Sequence

### 1. Board session and lifecycle â€” essential

1. Implement `BoardSession.open(boardMode, restoredLastInput, now)` following `../star-sling` at `ba4d8f0`, `board/BoardSession.kt`.
2. Return no session unless the actual Boolean extra is true. Derive the key from `BuildConfig.APPLICATION_ID` plus `.extra.BOARD_MODE`.
3. Use `SystemClock.elapsedRealtime` and a fixed `180000L` millisecond deadline. Clamp remaining time at zero. Restore a valid unexpired timestamp across activity recreation. Follow Star Slingâ€™s fresh-session behavior for expired restored timestamps.
4. In `MainActivity.onCreate`, retain edge-to-edge setup. For board launches only, set `FLAG_KEEP_SCREEN_ON`, start one `lifecycleScope` coroutine that delays for the remaining interval and rechecks before finishing, and save the timestamp through `onSaveInstanceState`.
5. Forward `onUserInteraction()` to the session. Recheck expiry on resume so a delayed coroutine cannot grant a new interval. Animation, recomposition, game frames and lifecycle transitions never count as input.
6. Pass a nullable exit callback and text-input callback to the sole `MathApp` caller. All board exits use the same activity `finish()` action.

No background service, alarm, configurable timeout, persistent board preference or lock-task management.

### 2. Persistent return and containment â€” essential

1. Add `BoardChrome` around the complete existing route tree. Apply safe drawing and keyboard insets once. Reserve a dedicated bottom row for **Back to Family HQ**, with a clearly separated, high-contrast button at least 58 dp high and accessible button semantics.
2. Measure the existing portrait viewport inside the remaining space. Preserve its width and height limits, including the editor exception. Keep phone composition and dimensions unchanged.
3. Keep the return available during loading, failure, saving, all five games, teaching, pause, results, shop confirmation, pilot editing, picture selection and settings. Never overlay an answer, steering strip or confirmation button.
4. In `MathApp`, give board Android Back priority on every route, including HUB. Preserve the existing phone Back handler. Disable the nested picker handler in `PlayerEditor` for board sessions.
5. Report nickname edits from `BasicTextField.onValueChange`, including software keyboard input, without changing nickname validation. Keep explicit in-app Cancel, Resume, Leave patrol and navigation actions local.
6. Extract manual update state, effects and installer actions from `SettingsScreen` into `ManualUpdates.kt`. Exclude that composition entirely on board launches. Keep Sound, Motion and installed version visible.

The standing-wall design keeps the existing approved Aurora cockpit and station controls. The reserved footer consumes some vertical space. Verify reach and readability before considering station-specific changes. The action planâ€™s old steering-grip description was superseded by the approved tap-to-fire cockpit.

### 3. Score retention and exit boundaries â€” essential

Keep `LifecycleResumeEffect` and `GameViewModel.visibility(false)` intact. Closing the activity must allow the existing pause edge to settle a resolved final answer or eighth bonus crossing.

Preserve the current `finished()` non-cancellable write and app-wide store queue. A reopened activity loads after already queued completed writes. An unfinished game disappears with the activity, with no resume record, partial score, shop credit or bonus award.

Do not call `vm.back()`, navigate to HUB, fabricate a completion receipt, close the database or cancel a completed write as part of board exit.

### 4. Family HQ handoff â€” essential

Write `docs/family-hq-handoff.md` against `../family-command-center` at `173837df`. **No Family HQ source changes in this release.**

#### Launch and distribution contract

| Field | Required value |
|---|---|
| Tile | Math Hyperdrive, proposed ðŸš€ icon, key `math-hyperdrive` |
| Release package | `com.dirtyredz.astromath.debug` |
| Activity class | `com.dirtyredz.astromath.MainActivity` |
| Explicit component | `com.dirtyredz.astromath.debug/com.dirtyredz.astromath.MainActivity` |
| Extra | Boolean `com.dirtyredz.astromath.debug.extra.BOARD_MODE=true` |
| Development package | `com.dirtyredz.astromath.dev`, with the corresponding `.dev.extra.BOARD_MODE` key |
| Repository | `dirtyredz/math-hyperdrive` |
| Stable release | `vX.Y.Z`, initially `v0.1.18`, code 19 |
| Assets | `math-hyperdrive.apk`, `SHA256SUMS` |
| Signing certificate SHA-256 | `656fc72a0d5e15276c514fb986519ce691ee3d64aa2c2bc23ff6365a3a45e0e9` |
| Return | Activity finishes on button, Android Back or 180 seconds without input. Family HQ remains underneath. |

**Correct the MVP shorthand in the handoff.** Its `<applicationId>/.MainActivity` would resolve to the wrong class because releases retain the `.debug` application ID suffix while the Kotlin namespace remains unsuffixed.

#### Family HQ leadâ€™s changes

Paths below are relative to its `src/android/board/src/main/`, with Kotlin paths under `kotlin/com/dirtyredz/familyhq/board/`.

| Location | Required work |
|---|---|
| `AndroidManifest.xml` | Add the release package to `<queries>`. |
| `device/owner/BoardOwnerState.kt` | Add Math Hyperdrive to `BoardOwnerRules.controlledLockTaskPackages` alongside Board and Star Sling. Verify reconciliation and maintenance preserve unrelated entries and restore the captured allowlist. |
| `device/kiosk/StarSlingLauncher.kt` pattern | Provide a Math Hyperdrive launcher using the same shared game gate, resumed activity, managed mode, refreshed locked state and `DevicePolicyManager.isLockTaskPermitted` readback for the release package. |
| `features/owner/BoardOwnerGraph.kt` | Wire the launcher through the existing `gameGate`, `kiosk::resumedActivity`, `controller::kioskMode` and `pinning::refresh`. |
| `navigation/BoardRoutes.kt` | Append the tile to `HUB_LINKS`. Handle it in `ProfilesRoute.onHub` as a launch action, leave `hubDestination` null and display failures through the existing toast pattern. |
| `MainActivity.kt`, `navigation/BoardShell.kt` | Verify existing resume handling releases the shared gate, refreshes idle state and keeps the Profiles countdown suspended during play. |
| `BoardGraph.kt`, `device/owner/starsling/` updater pattern | Coordinate installations outside play through the shared gate. Generalize the Star Sling-specific blocker message. Use a separate Math Hyperdrive release identity and signer pin for any automatic updater. |

Launch explicitly from the resumed Family HQ activity within `gate.startPlay`, with no `NEW_TASK` or task-clearing flags. Surface missing installation, busy state, missing permission, unlocked kiosk and launch failures. Release the gate on failure and retain diagnostics.

The Family HQ lead owns authorized installation, updates and kiosk policy. Its current Star Sling updater is package-specific. Use authorized maintenance for initial installation if separate automatic updates are unavailable tonight.

Ask that lead to extend `GroceryHubTest`, launcher tests, `BoardOwnerApplierTest` and `BoardMaintenancePlanTest` for tile order, exact intent, gate exclusion, policy readback and maintenance restoration.

### 5. Release preparation â€” essential

Advance the version and packaging floor. Use the existing reviewed-main tag and signing workflow. Preserve the production application ID, signing lineage, API 28 rotation and `astro-math` signing profile.

Keep dk-44b2f64f in verification after app-side delivery with the Family HQ integration and mounted-board check explicitly outstanding. Before implementation writes, follow `docket guide`, claim the item in the implementation worktree and release the claim when finished.

## Tests

| Location | New or extended coverage |
|---|---|
| `T/board/BoardSessionTest.kt` | Disabled session, fresh launch, 179999 ms remaining boundary, exact 180000 ms expiry, overdue clamp, repeated input resets, recreation with a live deadline and expired restored state. |
| `T/board/BoardActivityTest.kt` | Missing, false, string-valued and wrong-package extras retain phone behavior. Correct Boolean enables the window flag and deadline. Touch/key interaction resets it. Recreation preserves elapsed inactivity. Expiry finishes the activity once. |
| `T/session/ClearedSaveTest.kt` | Complete a real ranked patrol, clear the owner while queued, immediately reopen and assert exact best, saved count and shop balance. Abandon an incomplete ranked round and bonus flight, reopen and assert unchanged records. Retain existing queued bonus and transaction tests. |
| `src/android/app/packaging.test.mjs` | Code exceeds 18, release and development IDs remain distinct, exported activity resolves under the unsuffixed namespace and the release board key matches the package. |

Run existing `GameViewModelTest`, `FlightGeometryTest`, `ApproachTest`, `ReactorLayoutTest`, `RushLayoutTest` and settings tests unchanged. Exercise the actual footer, picker Back priority, IME behavior and restricted settings on the installed build. Avoid adding Compose instrumentation dependencies for this release.

## Verification

**Implementer gates**

From the repository root with Node 22, run in order:

```powershell
npm ci
npm run lint
npm run format:check
npm run check:unused
npm test
dk check
```

On ANU, submit `anu_sync` and await success through `anu_job`. Submit `anu_run` for `fastCheck`, await completion, then submit `androidDebug`. Confirm the expected revision, JVM and lint reports, and generated APK.

Never run Gradle, emulators or windowed tests on Valhalla. Use Folkvangr with `-gpu host` for installed emulator checks.

Verify the signed release through the existing trusted-tag workflow. Confirm package, activity, version, signer, checksum and in-place upgrade over 0.1.17 without losing pilots or records.

**Installed behavior**

- Check compact phone and 1080 Ã— 1920 portrait layouts with Motion ON and OFF.
- Visit all five stations, teaching, pause, results, editor with keyboard, picture picker, shop and settings. Confirm the return stays reachable and separate from gameplay.
- Check board Settings cannot start an update, installer or Android permission flow.
- Check ordinary launcher entry retains phone Back navigation, manual updates and no board timeout or return button.

## Validation

- Claim: Math Hyperdrive supports contained board play with three reliable exits, retains completed scores and gives no credit for abandoned runs.
- Metric: Successful exits by path, idle duration in seconds, lost or duplicated completed scores, incorrect progress or shop credits, visible control overlaps and unintended kiosk escapes.
- Method: The independent `validator` agent compares `f757f4a` and the candidate on Folkvangr using a 1080 Ã— 1920 portrait emulator with `-gpu host`, installed APKs and ordinary local saves. Launch the development build with `adb -s <serial> shell am start -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity --ez com.dirtyredz.astromath.dev.extra.BOARD_MODE true`. Create a pilot through the UI, finish six correct Sum Patrol answers, record the 60-point result, Device best, rank meter and shop balance. Exercise the return button, relaunch, complete another patrol and exercise Android Back during subsequent play. Reopen and compare persisted records after each exit. Start Planet Catch with its basket parked between lanes and leave it animated without input. Repeat the idle measurement following a key event and a nickname edit. Record the final input and activity disappearance using elapsed timestamps. Verify ordinary launch remains open past 185 seconds. Record unavailable baseline behavior explicitly. Direct emulator launches establish app-side behavior only.
- Runs: Three idle measurements per SHA, covering touch, key and text. One run per deterministic exit and persistence scenario per SHA.
- Target: Both immediate exits finish the activity, idle expiry occurs 180â€“185 seconds after the last input, the board stays awake until exit, zero lost or duplicate completed scores, zero abandoned-run credit, zero obscured essential controls and unchanged phone behavior.
- Baseline: pending

### Physical wall-board acceptance â€” owner step

After the Family HQ lead distributes the integrated launcher and installs the signed candidate through authorized maintenance:

1. Restore the usual managed, locked kiosk. Confirm the installed version and launch from the Math Hyperdrive tile.
2. Standing at the mounted 22-inch 1080 Ã— 1920 board, select a real pilot and complete a patrol one-handed. Check prompt readability, answer reach, feedback, pause and return separation with either hand. Try all five stations.
3. Record the saved score, rank progress and shop balance. Return through **Back to Family HQ**, reopen from the tile and verify those values.
4. Complete another patrol, start unfinished play and press Android Back. Confirm the existing Family HQ hub returns with restrictions intact and the correct records survive.
5. Repeat inactivity checks following touch, key and software-keyboard input. Confirm the screen remains awake, return occurs within 180â€“185 seconds, and unfinished play earns nothing.
6. Verify no kiosk escape, unexpected installer, missing score or duplicate credit. Record the installed versions and outcome against dk-44b2f64f.

Physical acceptance remains pending until this check passes. Emulator results cannot establish mounted reach or real Family HQ containment.

## Docs

- `STRUCTURE.md` â€” list `board/BoardSession.kt`, `board/BoardChrome.kt`, the extracted manual updater and mirrored tests.
- `docs/ARCHITECTURE.md` â€” document activity-owned board lifetime, input deadline, return behavior and existing durable-write ordering.
- `docs/DECISIONS.md` â€” record the Star Sling contract, fixed timeout, restricted wall updater and Family HQâ€™s ownership of kiosk policy.
- `docs/FEATURES.md` â€” replace the planned-board statement with opt-in behavior and distinguish pending physical acceptance.
- `docs/GOTCHAS.md` â€” record the suffixed package versus unsuffixed activity, IME input, nested Back priority and separation of game clocks from idle time.
- `docs/ROADMAP.md` â€” mark S3 board implementation for 0.1.18 and distinguish outstanding S4 integration and owner checks.
- `docs/family-hq-handoff.md` â€” publish the exact launch, release, maintenance and physical acceptance contract from step 4.

## Open questions / assumptions

- The proposed ðŸš€ tile glyph follows Family HQâ€™s existing emoji tile format. The Family HQ lead should confirm the glyph with the owner before publication. The installed app retains its existing adaptive icon.
- The fixed idle contract follows Star Slingâ€™s current implementation. The earlier mockup inventory mentions an idle warning, but the S3 behavioral contract and sibling implementation do not require a countdown or warning dialog.
- Tonightâ€™s 0.1.18 deliverable is the app and documented handoff. Full owner acceptance depends on the Family HQ leadâ€™s separate release and the physical board check.
- Retention covers committed scores and the existing protected completion writes. Process death before an uncommitted write lands and failed saves awaiting manual retry remain existing limitations.
- Shared services, accounts, leaderboards, new game layouts and unrelated station polish remain outside this item.
- Planning used the checked-in dk-44b2f64f body at `f757f4a` because `dk` could not resolve the worktree in this read-only session. No files or Docket items were changed, and no builds or tests were run.

## Amendment 2026-12-28: dk-e90a06e5 in 0.1.18

The release claims the hoop geometry fix and lane choice tracking the visible lane as checked. selected=true is out of scope (dk-3841015b).

## 0.1.19 board regression checks

At 160 dpi compare the 442 × 127 px top buttons on the 1007 × 1790 px hub with
442 × 249 px buttons at the same hub width on a taller display. Check the compact
icons beside the text and the tall icons above it. Both should retain round moons
and proportional titles. Check that only the chosen Comet Rush lane reports selected
and all three report unchecked. See the [validation targets](math-hyperdrive-0119-ui-fixes.md#validation).
