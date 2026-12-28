# Tidy batch (dk-2dde3ea1, dk-2e02ee49, dk-a00bd0e7, dk-eab025d7, dk-a8b3df86)

## Chosen scope

Lead, 2026-12-28, after plan-trimmer. Where this differs from the body below, this wins.

| Item | Decision | Why |
|---|---|---|
| A1 flight render cache | keep (typed, as planned) | required for drawing below cockpit |
| A2 shared drawing | keep, two files: drawing/Art.kt (adapter, host, colors, button) and drawing/Scenery.kt (stars, sky, rock, city) | finer files buy nothing |
| B ShopFlow | keep; add only VM cases not already covered; extract test files only if GameViewModelTest.kt would pass 800 lines | current finding |
| C worked steps | keep; WorkedStep lives in math/Problem.kt | one tiny type |
| D1 pilot art and mission label | keep; no BeforeRanks.kt rename | no item asks for it |
| D2 score display | narrowed: one formatter beside displayBest in PlayerSession.kt; remove GameViewModel.best | the raw-total leak is already fixed |
| E gallery playback split | deferred (stays dk-24c26531) | mockup tooling only |
| Package regroupings | dropped | churn without removing a dependency |
| F docs and items | keep; no GOTCHAS.md note | |
| Installed APK check | keep; the lead runs it on a Folkvangr emulator (-gpu host) after the ANU build, not the developer | Owner asks acceptance |

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | “starting at 3 AM i want you to start getting more work done, we have plenty of backlog to work through” — owner, 2026-12-28, task brief | A–F | Inspect the implemented diff against the five tracked items. Exercise an installed debug APK with earned shop points, saved pilots and actual ranked questions. Confirm unchanged play, purchases, corrections and scores after reopening. | kept |

## Goal

Complete one bounded structural cleanup at `8d30b4d`. Give shared drawing, cockpit rendering state, shop interactions and worked corrections clear owners while preserving every existing player-visible behavior, saved-data contract and accessibility description.

Diagnosis: none (planned structural refactor with no reported malfunction).

## Placement

Paths below are relative to `src/android/app/src/main/kotlin/com/dirtyredz/astromath/` unless otherwise specified. Test paths mirror that prefix under `src/test/kotlin/`.

### A. Shared drawing and cockpit art — dk-2dde3ea1, dk-a00bd0e7

The split remains useful. `cockpit/SpaceArt.kt` has 191 lines covering unrelated responsibilities. Its size is no longer the concern. Shared drawing already serves all five games. Tempo itself has moved to `shop/SidekickArt.kt`, with hub motion in `hub/TempoArt.kt`. Leave both there.

| File | Responsibility and change |
|---|---|
| `drawing/Art.kt` | Extract the native Canvas adapter, reusable paint, path and shader caches, transformations and geometric/text primitives. Preserve public visibility required by existing public extensions. |
| `drawing/Palette.kt` | Extract the ten shared color constants unchanged. |
| `drawing/Illustration.kt` | Extract the Compose canvas host, remembered `Art`, default dimensions and scaling. |
| `drawing/Scenery.kt` | Extract seeded stars, `sky` and `rock`. Move `city` here from `hub/ShipArt.kt` because multiple independent screens use it. |
| `drawing/ButtonArt.kt` | Extract the existing canvas `button` visual used by teaching and Sum Patrol pause. |
| `cockpit/FlightRenderCache.kt` | Own the deck-height-dependent `WindowFrame` and reusable `DashboardText` formerly held by general-purpose `Art`. |
| `cockpit/Aurora.kt`, `cockpit/Dashboard.kt` | Consume the flight cache. Retain the existing frame construction, text fitting and instrument rendering. |
| `cockpit/CockpitScreen.kt`, `cockpit/PatrolController.kt`, `cockpit/FlightCanvas.kt` | Create and pass the flight cache along the existing screen-to-draw path. |
| `cockpit/AsteroidArt.kt` | Absorb the private `burst` effect used only by beam and explosion artwork. Pass cached number formatting through asteroid and impact drawing. |
| `cockpit/jump/JumpArt.kt` | Pass the same number cache through incoming asteroid drawing. |
| `cockpit/FlightSpace.kt` | Import shared drawing. Keep flight scenery, gradients and the distinct `flightBurst` effect local. |
| `hub/ShipArt.kt` | Retain this home for the hub-only canopy extracted from `SpaceArt.kt`. |
| `learning/AnswerPod.kt` | Move `cockpit/TargetArt.kt` here. Its sole consumer is the correction card. |
| `cockpit/SpaceArt.kt` | Retire after extraction. No compatibility aliases. |

Update drawing imports in every remaining consumer:

- `MathApp.kt`, `board/BoardChrome.kt`, `session/StationPause.kt`, `settings/SettingsScreen.kt`.
- `bonus/{RushArt,RushScreen}.kt`, `catching/{CatchScene,CatchScreen,PlanetArt}.kt`.
- `moon/{MoonArt,MoonScene,MoonScreen}.kt`, `reactor/{ReactorArt,ReactorScreen}.kt`.
- `hub/{ShipHub,TempoArt}.kt`, `learning/CorrectionView.kt`.
- `players/{BeforeRanks,CadetArt,CadetSwitches,Customize,Locker,PilotSheet,PlayerEditor,PlayerPicker}.kt`.
- `results/{Results,StationResults}.kt`, `shop/{ShopScreen,SidekickArt}.kt`.

Remove obsolete `hub.city` imports. Retain genuine cockpit imports in `MathApp.kt`.

### B. Shop interaction state — dk-a00bd0e7

The finding is current. `GameViewModel` owns the interaction flow and `ShopScreen` reconstructs the pending action from ownership. The older instruction to fold this into dk-fa45d771 is stale. That review is complete.

| File | Responsibility and change |
|---|---|
| `shop/ShopFlow.kt` | New observable state holder for selection, review, pending action, failure, valid transitions and Back behavior. Reuse `Shop`, `Sidekick`, `ShopAction` and `Shop.canBuy` from `ShopCatalog.kt`. |
| `session/GameViewModel.kt` | Own one flow instance, route guards, coroutine lifetime, serialized writes and installation of refreshed sessions. Remove `ShopStep` and the independent preview/step fields. |
| `shop/ShopScreen.kt` | Consume the flow's presentation state and guarded callbacks. Keep rendering, copy, accessibility, geometry and enabled states here. |
| `MathApp.kt` | Wire the shop route to its state and callbacks. Keep phone Back and board exit behavior intact. |

The holder must have no database, coroutine dispatcher or `GameViewModel` dependency. The existing store queue and transaction remain authoritative for purchases.

### C. Worked corrections — dk-eab025d7

The finding is current. `CorrectionView.kt` independently determines captions from the expression subtype, step count and index.

| File | Responsibility and change |
|---|---|
| `math/WorkedStep.kt` | Define `WorkedStep(caption: String, equation: String)` and one shared projection for the existing equation-only spoken sequence. |
| `math/Problem.kt` | Change `Expression.steps` to ordered worked steps. Construct each caption beside its equation in all eight expression families. Preserve `RankedProblem`'s cached list. |
| `learning/CorrectionView.kt` | Remove `RankedProblem.caption(index)`. Render the supplied pair, using the index only for numbering, placement and final-row highlighting. |
| `cockpit/CockpitScreen.kt`, `catching/CatchScreen.kt`, `moon/MoonScreen.kt`, `reactor/ReactorScreen.kt` | Use the shared equation-only projection in existing accessibility descriptions. |

Keeping teaching captions with expression construction introduces English text into the math model. This is consistent with its existing prompts and worked equations. A localization framework would exceed this batch.

### D. Local pilot cleanup — dk-a8b3df86

| File | Responsibility and change |
|---|---|
| `players/PilotPictureArt.kt` | Extract `Art.badge` and its six picture variants from `players/PilotSheet.kt`. Keep the existing `jet` and shared `rock` drawings. |
| `players/PilotSheet.kt` | Retain sheet layout, controls, identity rows and rank visuals. |
| `players/DeviceBests.kt` | Rename `players/BeforeRanks.kt` and move the device-bests mission label from `players/PlayerPicker.kt` beside the historical standings presentation. |
| `game/ScoreDisplay.kt` | Move existing `displayBest` normalization here and provide one formatter for the repeated points-over-maximum display. |
| `session/PlayerSession.kt` | Continue returning normalized ranked bests and preserving raw historical records. Import the extracted normalization. |
| `players/PlayerPicker.kt`, `results/Results.kt`, `results/StationResults.kt` | Use the shared formatter where the existing display includes a denominator. Retain each screen's distinct wording. |
| `session/GameViewModel.kt` | Remove the test-only `best` convenience property. |

The picture callers in `MathApp.kt`, `players/PlayerEditor.kt`, `players/PilotSheet.kt` and `results/Results.kt` retain their existing signatures.

### E. Mockup playback checks — dk-a8b3df86

- `docs/mockups/gallery/playback.mjs` — extract the flight and legacy motion playback assertions and their common evaluation/retry loop. Keep each preview's assertions local.
- `docs/mockups/export.mjs` — retain export selection, generation, gallery assembly, customization checks and review packaging. Pass its mode flags into the extracted playback checks.
- Keep `docs/mockups/capture.mjs` unchanged. Its shared browser lifecycle is already implemented under dk-9bc8228f.

This overlaps the live dk-24c26531. Coordinate its disposition if E ships.

### F. Layout and backlog reconciliation — dk-2e02ee49 and related items

`STRUCTURE.md` and `docs/ARCHITECTURE.md` are the living documentation homes.

**Recommend dropping all proposed package regroupings.** The current Kotlin root has 17 package directories and three files. The historical counts of 13 and 14 are stale. `cockpit/` has 13 files plus `jump/`.

- `game/` already houses shared ranked rules. Nesting cockpit, learning and results there obscures the distinction between game rules and station presentation.
- `ship/`, `hangar/`, `flight/` and `patrol/` would rearrange working feature boundaries and mirror-test paths without removing a dependency.
- `cockpit/rendering/` would divide the existing geometry, engine, jump and drawing collaborators. A cuts the meaningful dependency first.
- Moving players and settings would also invalidate source paths checked by `src/android/app/packaging.test.mjs`.

Accept a wider package root in exchange for recognizable feature homes and a small, genuinely shared drawing package.

## Sequence

1. **essential — A1. Isolate flight caches.** While `Art` still lives in cockpit, create the remembered flight cache in `CockpitScreen`. Pass it through `PatrolController.draw`, `flightView` and `flightScene`, then into Aurora, dashboard, asteroid, shield-hit and jump/arrival helpers. Remove both flight-specific fields from `Art`. Update direct test callers. Preserve cache reuse across frames and invalidation when deck height or displayed problem changes.

2. **essential — A2. Extract shared drawing.** Move primitives, palette and Compose hosting together. Migrate the complete import inventory in Placement. Relocate scenery, canopy, burst, button and answer pod. Remove the empty original files. Preserve drawing order, shader parameters, random seed 712, transforms, text alignment and default sizing. Verify `drawing/` imports no application feature package, `shop/` imports no cockpit drawing symbols and `learning/` no longer imports cockpit.

3. **essential — B. Extract the shop flow.** Start with transition tests. Represent preview and purchase review explicitly, with saving and failure carrying the actual `ShopAction`. Derive the available gallery action from the current shop snapshot in the holder. Keep one source of truth for ownership and balance in `PlayerSession`.

   Preserve these transitions exactly:

   | Event | Existing outcome to retain |
   |---|---|
   | Enter shop | Preview equipped companion. |
   | Select affordable unowned item | Buy opens confirmation without writing. |
   | Confirm BUY | Disable confirmation while saving. Success keeps the previously equipped companion. |
   | EQUIP owned, unequipped item | Save directly with the gallery disabled. |
   | BUY failure | Keep session unchanged. Try again returns to confirmation without writing. |
   | EQUIP failure | Keep session unchanged. Offer Back to shop. |
   | Back | Preview exits. Review or failure returns to the same preview. Saving ignores Back. |

   Reject stale selections, duplicate submissions, wrong-route actions, unaffordable purchases and invalid equipment requests. Capture pilot ID and mark saving synchronously before launching through `viewModelScope` and `stored`. Install the complete returned session on success. Preserve the separate non-cancellable policy for completed rounds. `ShipHub` continues to open `Screen.SHOP`.

4. **essential — C. Couple captions and equations.** Migrate producers, correction rendering and all four speech consumers in one buildable step. Preserve the exact branch precedence for arithmetic, grouped and ungrouped equations, zero offsets, signed substitution, quadratic shifts and each power task. Keep existing punctuation, Unicode minus handling, dots, reveal pod, progress, card bounds and Reactor's submitted-row heading. Leave Comet Rush's independent teaching unchanged.

5. **essential — D1. Extract pilot art and standings presentation.** Move picture drawing and the mission label to the specified homes. Preserve picture IDs, appearance, text, ordering, roster disambiguation and touch targets.

6. **optional — D2. Consolidate score presentation.** Move normalization and centralize repeated score formatting. Retain raw stored totals, nullable bests, whole-hit rounding, the score ceiling, launch-grade bests and the denominator-free station-best label. Remove `GameViewModel.best` and change its test callers to query `session.best(player)` directly.

7. **optional — E. Separate gallery playback verification.** Extract only the playback checks and shared polling loop. Preserve the existing 100-attempt, 15 ms polling behavior, preview timing, failure messages and exporter flags. Keep generated files in their present locations.

8. **essential — F. Reconcile docs and items.** Apply the layout decisions, document the implemented boundaries and distinguish completed findings from outstanding work. Use Docket commands for item changes after `docket guide`, claim in the implementation worktree and release when finished. Keep partially addressed items open or split their remaining work through Docket. Do not resolve the open discussion note without owner agreement.

## Tests

- **`cockpit/DashboardTest.kt`** — adapt direct render calls to the flight cache. Retain native SDK 35 frame hashes `1443806865` and `2048962739`, repeated-frame equality, cache reuse, all seven companions, three viewport sizes and correction bounds. Check cache replacement on deck-height change. Never regenerate expected hashes for this refactor.
- **`cockpit/MissDrawTest.kt`, `hub/ShipHubTest.kt`** — migrate cache arguments and color imports. Retain bolt ordering, three numbered asteroids, timeout behavior, station proportions and touch-floor checks.
- **`shop/ShopFlowTest.kt`** — new transition tests for every row in B, invalid requests, selection locks, retry, failure action identity and re-entry.
- **`session/ShopSessionTest.kt`** — extract the existing queued-write shop test from `session/GameViewModelTest.kt`, already 798 lines. Add delayed EQUIP failure, duplicate writes, Back during both writes and unchanged session on failure. Reuse its existing `Guest` fixture. Extract `queuedIo` into test-only `session/QueuedIo.kt` for both suites.
- **`storage/ShopStoreTest.kt`** — retain native SQLite coverage of exact-price purchases, rollback, duplicate charges, restart and pilot isolation. No storage implementation changes.
- **`math/WorkedStepTest.kt`** — new literal expected caption/equation pairs covering all eight expression families and alternate branches. Include negative values, grouped equations, single-step arithmetic, tens decomposition, zero shifts and all three power tasks. Verify spoken output includes only equations with the existing separator.
- **`math/ProblemGeneratorTest.kt`, `math/RankedPatrolTest.kt`, `catching/CatchEngineTest.kt`, `reactor/ReactorEngineTest.kt`** — migrate string-specific assertions without weakening them. Extend the existing curriculum traversal to check nonempty captions and equations, one to three rows and the answer in the final equation. Retain `moon/MoonEngineTest.kt`'s existing paired-list equality checks.
- **`game/ScoreDisplayTest.kt`** — if D2 ships, move the existing legacy normalization assertions here. Cover 72 → 60, 48 → 40, zero and exact score text. Preserve `session/PlayerSessionTest.kt`'s raw history assertions. Update VM-only best accesses in `session/GameViewModelTest.kt` and `storage/GameDatabaseTest.kt`, leaving `CommittedRun.best` and existing session lookups alone.
- **E** — exercise the actual headless gallery playback checks. No new browser harness or generated golden files.

## Verification

From the repository root with Node 22:

```powershell
npm ci
npm run lint
npm run format:check
npm run check:unused
npm test
dk check
```

If E ships, run `node docs/mockups/export.mjs --review` and `node docs/mockups/export.mjs --motion` in a disposable checkout with the documented headless browser. Check the 31 review pairs, 24 motion pairs, standalone review links and playback assertions. Exclude regenerated artwork from the implementation diff.

Android verification runs on ANU only. Submit `anu_sync`, await success through `anu_job`, then submit `fastCheck` and `androidDebug` serially through `anu_run`, awaiting each result. Confirm the checked revision, JVM and lint reports and debug APK. No local Gradle or emulator runs.

On the resulting APK:

- Earn 180 points through three perfect ranked rounds. Purchase Ripple for 140, verify 40 remain and Tempo stays equipped, then equip Ripple. Reopen, switch pilots and return. Confirm balance, ownership and companion persistence.
- Exercise Sum Patrol arrival, hit, miss, impact, retry, reveal, jump, pause and resume. Check Motion ON and OFF and unchanged board footer behavior.
- Trigger actual corrections in Sum Patrol, Catch, Moon and Reactor. Compare captions, equations, spoken descriptions and retry/continue behavior. Check Reactor retains the submitted-row heading.
- Check pilot pictures, duplicate-name presentation, Device bests, before-ranks history where available, ranked results and Comet Rush results.

Inspect the final import graph and diff for residual cockpit drawing dependencies, duplicate shop state, index-derived captions, accidental package migrations, schema changes and generated assets.

Planning was read-only. No builds or tests were run. `dk list` and `dk show` returned `DOCKET_NOT_A_REPO` despite Git recognizing the worktree at `8d30b4d`. The five tracked item files were read directly. Recheck Docket state and claims in the implementation environment before item writes.

## Validation

Validation: none (structural refactor with identical behavior and no comparative outcome claim).

## Docs

- `STRUCTURE.md` — label nested Kotlin paths as illustrative organization within the enforced `src/android/` home. Document `drawing/`, flight cache ownership, shop flow, paired corrections and implemented pilot extractions. Refresh the structural debt list with remaining work.
- `docs/ARCHITECTURE.md` — distinguish the remembered shared drawing adapter from cockpit render caches, shop interaction state from VM persistence, and paired correction data from visual and spoken presentation.
- `docs/GOTCHAS.md` — add the pending-action distinction if useful alongside the existing shop transaction constraints. Preserve the documented queue and score rules.
- `docs/DECISIONS.md` — record the shared drawing dependency direction and decision to retain feature packages.
- `docs/FEATURES.md` — unchanged. No feature or player contract changes.

## Open questions / assumptions

- **Owner discussion outstanding — dk-a8b3df86.** The open note's factual premise is verified. `PlayerStore` remains in `storage/GameDatabase.kt` and references session types. `BonusReceipt` also lives in storage and is consumed by Rush. Moving the interface alone would leave a dependency in that direction. Leave the contract and note untouched pending owner agreement on a separate boundary change.
- **Records key.** The original `GameDatabase.records(grade)` location is stale. `storage/PatrolStore.kt` now owns positional bindings in `patrolRecords` and `savePatrol`. The remaining concern is real, but the queries intentionally differ. Device standings select Sum Patrol and legacy history, while saves include four ranked activities and frozen launch data. Defer a typed storage-key change to a dedicated persistence slice.
- **Legacy scores.** The reported raw-total leak is already addressed by `displayBest` at legacy display sites. D2 addresses the remaining duplicated formatting only.
- **Pilot names and pause controls.** Pending and Customize still use `pilot.identity`. The cockpit no longer displays a pilot name. Sum Patrol alone retains the older pause controls, while the other four stations use `StationPause`. Changing duplicate-name labels, switch semantics, dimensions or button styling would be player-visible. Leave these findings outstanding.
- **Test-only APIs.** `GameViewModel.cadet` is already gone. `StationCatalog.kt` now defines the production `Station` enum used throughout navigation, launches, persistence and results. Keep it. Only the VM's `best` shortcut remains test-only.
- **Mockup relocation.** The root still contains 157 tracked HTML files and 153 PNGs. Existing gallery links, review packaging and historical documents depend on those paths. Defer relocation separately. E captures the useful code separation without asset churn.
- **Scope.** A–D1 and F form the recommended batch. D2 and E can be trimmed independently. One developer should be able to complete this comfortably within the stated context budget without broad package moves, storage redesign or changes to player-facing behavior.