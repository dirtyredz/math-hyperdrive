# Backlog batch 3 (dk-8230794b, dk-6e27e035, dk-933477b6)

## Chosen scope

Lead decision, 2026-12-28, after plan-trimmer. Build only this; the sections below are background and lose where they differ.

| Item | Choice | Why |
|---|---|---|
| B1: miss kind, duration and draw-step limits owned by `Miss.kt`, used by all five consumers; remove expiry `fired = 1` and the `viewPresented` motion default; fix only the test calls that stop compiling, plus a two-line status assertion for both kinds if cheap in `DashboardTest` | kept | dk-8230794b |
| One short `DECISIONS.md` entry (points at dk-ca789e24) and one supersession line in each of the two cockpit plans | kept | stale docs in dk-8230794b |
| B2: remove the unused grade field on `Player` and its projected column; grade tests read `pilot.grade`; keep the full `Player` equality that guards cursor positions | kept | dk-6e27e035 |
| B3: `git mv` the 2026-12-27 lead handoff into `docs/handoffs/`, contents unchanged | kept | dk-933477b6 |
| B4 receipt retention | cut (deferred) | This batch adds no store and no writes. A cap would break the exact-retry guarantee and no growth impact has been shown. dk-6e27e035 stays open with a "What's left:" line. |
| New practice-retry, stale-timeout and grade-case tests; installed upgrade validation | cut | Existing tests cover the unchanged behaviour. |
| Version bump / release | cut | Internal only. |

Validation: none (refactor and docs; no schema or behaviour change, no release)

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "starting at 3 AM i want you to start getting more work done, we have plenty of backlog to work through" — owner, 2026-12-28, via Skippy | B1–B4 | Verify the disposition of all three items against `main`. Play installed patrols through wrong shots and expiry, reopen existing earned pilot saves, and check the tracked handoff location. | kept |
| 2 | "bound practice receipt growth" — task brief, dk-6e27e035 | B4 | On a pilot with more than 313 genuinely completed rounds, preserve lifetime questions, earnings, bests and original retry outcomes across upgrade and reopening. | needs owner OK |

**B4 needs owner OK.** The proposed 313-row limit cannot preserve the current arbitrary-late retry contract. The item itself conditions compaction on demonstrated usage. Proceed with B1–B3 independently.

## Goal

Give cockpit misses one owner for classification and timing, remove the unused historical-grade projection, and put the misplaced handoff in its documented home. Preserve gameplay, appearance, sound, accessibility and every existing save.

Diagnosis: none (structural review follow-ups and document placement, with no reported malfunction).

### Verified scope

Inspected `main` at `571a318`, following published v0.1.20. Docket CLI discovery returned `DOCKET_NOT_A_REPO` in this sandbox, so the evidence below uses the tracked item bodies directly. No item writes occurred.

`A/` means `src/android/app/src/main/kotlin/com/dirtyredz/astromath/`. `T/` means the corresponding `src/test/kotlin/com/dirtyredz/astromath/` under the Android app.

| Item | Current evidence | Disposition |
|---|---|---|
| dk-8230794b | `A/cockpit/CockpitEngine.kt:55–57,131–145`, `AsteroidArt.kt:103`, `Dashboard.kt:50`, `PatrolController.kt:100` independently classify misses. `CockpitScreen.kt:101–103` does so for accessibility too. `Miss.kt:3–19` already owns travel and beam geometry. | Keep classification and timing consolidation, including the fifth consumer. |
| dk-8230794b | `CockpitEngine.kt:121` assigns `fired = 1` on expiry. `Miss.kt:19` suppresses timeout bolts before using the target. `CockpitEngine.kt:104` defaults motion, while `PatrolController.kt:76` supplies it explicitly. | Keep both removals. Preserve the actual shot assignment at `CockpitEngine.kt:195`. |
| dk-8230794b | `docs/DECISIONS.md:137–144` records the original shield rule. `docs/plans/astro-math-cockpit.md:175,192,365` and `astro-math-ranks.md:454–456` retain obsolete impact sequences. `docs/FEATURES.md:53–58` and `docs/ARCHITECTURE.md:95–106` already describe the shipped behavior. | Keep the decision and supersession notices. Drop redundant living-doc rewrites. |
| dk-6e27e035 | `A/players/Player.kt:18` declares the field. `A/storage/PatrolStore.kt:16–27` populates it. The only readers are `T/storage/GameDatabaseTest.kt:57,74,145,147,154,159,203,211`. | Keep removal from the model and projection. Preserve the database column. |
| dk-6e27e035 | The item's writer location is stale. `A/storage/GameDatabase.kt:151–154` owns the transaction, but `PatrolStore.kt:64–94` appends receipts and `:16–19` recounts them. `docs/items/dk-6e27e035.md:21` explicitly conditions compaction on real usage. `.tmp/astra/signoff-report.md:13` records no demonstrated impact. | Growth confirmed. Retention decision in B4. |
| dk-933477b6 | `docs/plans/math-hyperdrive-lead-handoff-2026-12-27.md:1,70` exists only under plans. `STRUCTURE.md:14–15` assigns handoffs their own directory. The only tracked filename reference is `docs/items/dk-933477b6.md:17`. | Keep the move. No live links need repair. |

## Placement

| Path | Responsibility and change |
|---|---|
| `A/cockpit/Miss.kt` | Extend the existing miss model with the internal miss kind, its single derivation from the attempted answer, duration and draw-step limits. Extract those rules from the engine. |
| `A/cockpit/CockpitEngine.kt` | Retain phase transitions, elapsed time, first-draw bookkeeping and shield settlement. Consume the shared miss rules. Remove the expiry assignment and presentation default. |
| `A/cockpit/{AsteroidArt,Dashboard,CockpitScreen,PatrolController}.kt` | Consume the shared kind for drawing, status, spoken descriptions and cues respectively. Keep presentation wording in its existing consumer. |
| `T/cockpit/{CockpitEngineTest,ApproachTest,MissDrawTest,FlightGeometryTest,PatrolControllerTest}.kt` | Adapt direct engine and miss-model calls. Extend existing coverage where needed. |
| `A/players/Player.kt` | Remove the unused final constructor property. Earned progression remains derived from `savedPatrols`. |
| `A/storage/PatrolStore.kt` | Remove the historical grade from the roster projection and adjust cursor positions. Retain all receipt queries. |
| `T/storage/GameDatabaseTest.kt` | Verify immutable historical grades directly in native SQLite and exercise delayed practice retries. |
| `docs/DECISIONS.md`, `docs/plans/astro-math-cockpit.md`, `docs/plans/astro-math-ranks.md` | Record the approved impact behavior and identify superseded instructions. |
| `docs/handoffs/math-hyperdrive-lead-handoff-2026-12-27.md` | Rename the existing file from `docs/plans/`, preserving its contents. |

No new production files. `CockpitEngineTest.kt` is already 724 lines, so extend existing cases economically. Keep all files below approximately 800 lines.

## Sequence

### B1 — essential — Consolidate cockpit miss rules

1. In `Miss.kt`, introduce an internal two-value kind for wrong shot and timeout. Derive it once through a cockpit accessor used only in miss, impact and teaching contexts. `RunEngine.kt:29–42,46–59` already maintains the attempted value and clears it between questions. Avoid another mutable field.
2. Move kind-dependent duration and draw-limit decisions out of `CockpitEngine.tick`. Retain the existing first-draw hold, shared allowance between draws, discarded overshoot and live Motion setting.

   | Behavior | Wrong shot | Timeout |
   |---|---|---|
   | Motion ON | 1,600 ms simultaneous approach, beam visible for 1,000 ms | 600 ms from last drawn AIM positions, no beam |
   | Draw allowance | 100 ms while last drawn age is below 1,000 ms, then uncapped | 50 ms throughout |
   | Motion OFF | 900 ms still beam | Immediate impact |
   | Shot cue | MISS | None |

   Keep the 450 ms beam reach, one shield per impact, 500 ms impact hold and existing restart rules. Keep one authoritative animated-shot duration in `Miss.kt`, including any duration exposed through `Phase.MISS`.

3. Replace independent null checks in all five consumers. Preserve the nullable answer passed by `FlightCanvas.kt:33` to shared teaching code. Other stations use that answer as teaching data.
4. Remove only the expiry assignment. Require explicit motion in engine `viewPresented`. Update direct test calls and helpers to pass the applicable setting. Leave the controller's two-argument presentation wrapper and its production callers unchanged.
5. Record the decision and supersession notices with this slice.

### B2 — essential — Remove the historical-grade projection

1. Convert the affected migration and profile tests to read `pilot.grade` by pilot ID.
2. Remove the unused grade field on `Player` and the selected `grade` column in `pilotsWithProgress`. Shift the four cadet fields to cursor positions 3–6 and saved patrols to 7.
3. Preserve SQLite v4, all upgrade paths, imported grades, the `-1` sentinel on new pilots and the grade-excluding profile update in `GameDatabase.kt:103–108`. No existing row needs rewriting. `PlayerEditor.kt:82` and guest construction at `GameDatabase.kt:69` already use the remaining constructor arguments.
4. Extend the existing ladder test to establish the delayed practice-retry contract described below.

### B3 — essential — Move the lead handoff

Rename `docs/plans/math-hyperdrive-lead-handoff-2026-12-27.md` into `docs/handoffs/` unchanged. Preserve the historical instructions and evidence. Do not edit the Docket body to remove its account of the original location.

### B4 — optional — Practice retention decision, pending owner OK

**Proposed bound if the retry contract changes:** retain all rules-1 receipts, the first 312 rules-2 receipts per pilot in insertion order, and one rolling practice receipt per pilot. Maximum 313 rules-2 rows per pilot. Derive 312 from `RankCatalog.kt:9–14`.

The rolling row would need the lifetime practice count, cumulative eligible practice earnings as a 64-bit value, and the latest receipt's complete identity, score, starting ordinal and original best outcome. The independent best, purchase, equipment and bonus tables remain intact.

The reader audit establishes why a lifetime count alone is insufficient.

| Reader | Required information |
|---|---|
| `Player.kt:17–24`, `ShipHub.kt:36–37,58`, `PatrolMix.kt:13–31` | Exact uncapped lifetime saved count for questions, completion and review rotation. |
| `PatrolStore.kt:51–58`, `ShopStore.kt:24–40` | Exact eligible earnings across the four ranked stations, including historical Sum Patrol credit, less recorded costs. |
| `PatrolStore.kt:36–48,84–93` | Separate grade and activity bests, including historical records. |
| `PatrolStore.kt:68–82`, `GameDatabase.kt:65–68` | Every prior run ID, its original ordinal, frozen launch fields, score, improvement flag and result best. |

After practice rounds 313 and 314, replacing 313 makes its original retry outcome unrecoverable and removes its unique-ID protection. `GameViewModel.kt:72–77,180–216,232–269` retries one pending receipt, but the underlying store explicitly supports earlier retries. `docs/GOTCHAS.md:15–17` and `docs/ARCHITECTURE.md:128–133` document that guarantee.

**Current safe retention is append-only, with no finite row cap.** No finite rolling window can preserve every currently supported lookup. Keep B4 open until real usage justifies compaction and the owner accepts a narrower practice-retry guarantee. Do not introduce a migration, counter, pruning job or alternate ledger in this batch.

The tradeoff is continued growth after ladder completion in exchange for preserving every existing save and retry guarantee.

## Tests

- **Cockpit:** Adapt `ApproachTest.kt:22,25`, `MissDrawTest.kt:29`, and the presentation helpers and direct calls in `CockpitEngineTest.kt:15–23,56,63,141,158,161`. Adapt direct `Miss` construction in `FlightGeometryTest`, `MissDrawTest` and `CockpitEngineTest`.
- **Miss classification:** Extend the existing wrong-then-timeout case at `CockpitEngineTest.kt:690–706` to verify a previously fired outer target cannot produce a timeout beam or wrong-shot message. Check both kinds' status and spoken descriptions. Retain `MissDrawTest.kt:33–78` and `PatrolControllerTest.kt:84–128` as timing, layering and cue guards.
- **Historical grades:** In `GameDatabaseTest`, check preference-only and v1 imports retain 5, the populated v2 pilots retain 5 and 3, and a new pilot retains `-1` after editing and reopening. Preserve assertions for appearance, selection, historical bests, progression and balances.
- **Practice:** Extend `GameDatabaseTest.kt:297–353` through at least 314 completed patrols. Retain receipt 313, reopen, retry it after 314, and verify the original result with the latest session, unchanged balance, 1,884 questions and no second ladder completion. Retain the existing promotion retry and conflicting-ID checks at `:466–514`.

## Verification

The implementer must run the documented Node 22 gate from the repository root.

```powershell
npm ci
npm run lint
npm run format:check
npm run check:unused
npm test
dk check
```

Run `docket guide` before the first item write, claim the relevant work in the implementation worktree, and release claims when finished. Keep dk-6e27e035 open for the unresolved retention portion.

On ANU, submit `anu_sync`, await successful completion through `anu_job`, then submit `fastCheck` and `androidDebug` serially through `anu_run`. Verify the synchronized revision, test and lint reports, and debug APK. No Gradle, emulator or windowed tests on Valhalla.

Check the tracked rename preserves the handoff contents, all historical-grade production references are gone, and cockpit miss classification has one owner. Confirm installed wrong shots and expiry retain identical visible and spoken feedback in both Motion settings.

No builds or tests were run during planning.

## Docs

- `docs/DECISIONS.md` — record the 2026-12-27 three-asteroid decision and installed v0.1.12 owner confirmation from `docs/items/dk-ca789e24.md:18–29`.
- `docs/plans/astro-math-cockpit.md` — add a short supersession notice covering the serial approach, selected-rock impact and immediate animated expiry instructions at `:175,192,260,365`.
- `docs/plans/astro-math-ranks.md` — supersede the older miss and timeout sequence at `:454–456`. Preserve historical owner asks and validation records.
- `FEATURES.md`, `ARCHITECTURE.md`, `GOTCHAS.md` and `STRUCTURE.md` — unchanged. Their shipped behavior, storage contract and layout remain accurate.

## Open questions / assumptions

- **Owner ruling required for B4.** May practice receipts older than the latest practice completion cease supporting exact retries and historical ID-conflict detection? Until approved, preserve every receipt and leave the retention portion open.
- Assume this is a cleanup batch without a release bump, schema migration, new feature or visual change. B1–B3 can proceed without waiting for B4.