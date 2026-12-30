# Cargo recovery and Comet Rush restyle (dk-f2aa2a52)

## Chosen scope

Lead, 2026-12-28, after plan-trimmer. Where this differs from the body below, this wins. One developer. 0.1.23 (24).

| Item | Decision | Why |
|---|---|---|
| Approved frames: rescue-open/catch/miss, rush-open/miss (the rescue theme in scene.mjs; cell-* and ore-* are rejected) | spec | owner pick |
| sprites.mjs with a layer argument on the existing paint(); 2 opaque backings + transparent pod, net, burst, question housing, comet, hoop, fighter, no numerals; approved PNGs unchanged after re-export | keep; no layers.mjs extraction | paint() is one closure |
| CargoArt.kt replaces PlanetArt.kt; CatchScene/CatchScreen rework; Rush restyle incl. intro, teaching, miss, buttons; gameplay and gestures unchanged | keep | owner asks |
| StationPanels.kt shared panel helper | keep | two users |
| RushSprites.kt split | optional, only if RushArt.kt grows | |
| Title | "Cargo Catch" unless Skippy relays an owner no; storage key planet-catch stays | Skippy default |
| Tests | existing only: DashboardTest, RushLayoutTest, ShipHubTest, packaging floor, plus one net-on-screen assertion in CatchEngineTest (amended at sign-off) | |
| Docs | FEATURES, DECISIONS, STRUCTURE, one rendering line in ARCHITECTURE plus its Planet to Cargo Catch rename, one line in mockups README | |
| Cut | APK size report, developer installed review | validator covers it |

## Validation

Replaces the body section. Independent validator on a Folkvangr emulator (-gpu host), one walkthrough per layout.
- Baseline: the two opening screens of the pre-change build (main after v0.1.22), phone and board.
- Candidate: the five states, phone and board, compared with the five approved PNGs; no clipping or obscured numerals.
- Retry, one failure per unanswered approach, Motion OFF, pause and the board exit.

---

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "i want me mock up created the feel is still off your fix works and is correct but isn't what i want,  something other then planets,  the style is too cartoonish" (2026-12-28, play check of 0.1.21) | S1–S3 | Compare installed gameplay with the five approved frames. Generated questions use parachute pods, industrial machinery and metallic flight artwork. | kept |
| 2 | Mailbox answer 2026-12-28 1:12 PM CT: Planet Catch concept "C: cargo pods / recovery net"; Comet Rush restyle "Build it too". | S2–S3 | Play both stations on phone and board. Capture a successful recovery, an empty-net crash, an approaching trio and a missed trio with teaching. | kept |

## Goal

Ship the approved Cargo recovery and Comet Rush artwork in Math Hyperdrive 0.1.23 (24), preserving the complete 0.1.21 gameplay contract, accessibility, progression and existing saves.

**Diagnosis: none (owner-approved visual redesign following confirmation that gameplay is correct).**

## Placement

Paths below use `K` for `src/android/app/src/main/kotlin/com/dirtyredz/astromath/` and `T` for the corresponding `src/test/kotlin/com/dirtyredz/astromath/` package.

| Path | Responsibility |
|---|---|
| `docs/mockups/catch-restyle/`, `docs/mockups/exports/catch-restyle/` | Bring the complete approved study from `work/restyle-mock` at `5ebfca2` into main, including its review page, reference PNGs, `export.mjs`, `scene.mjs` and `atmosphere.mjs`. |
| `docs/mockups/catch-restyle/layers.mjs` | Extract reusable material, scenery and object painters from `scene.mjs`. Keep review composition and example content in `scene.mjs`. |
| `docs/mockups/catch-restyle/sprites.mjs` | Export the approved text-free layers through existing `docs/mockups/capture.mjs`, following Reactor's exporter. |
| `knip.json` | Register `docs/mockups/catch-restyle/{export,sprites}.mjs` alongside existing entries. |
| `src/android/app/src/main/res/drawable-nodpi/` | Generated `catch_*.png` and `rush_*.png` resources only. |
| `K/drawing/StationPanels.kt` | Shared dark glass panels, steel bevels and illuminated accents used by both redesigned stations. Keep their palette local to these helpers. |
| `K/catching/CargoArt.kt` | Replace and remove `PlanetArt.kt`. Own remembered cargo bitmaps, their drawing anchors, live pod numerals, recovery net and impact rendering. |
| `K/catching/CatchScene.kt` | Replace the terrain, cartoon ship and helmet basket with recovery scene composition, prompt, status, feedback and slider. |
| `K/catching/CatchScreen.kt` | Remember the artwork, supply it to the scene, remove obsolete companion drawing input and update spoken descriptions. |
| `K/bonus/RushSprites.kt` | Extract tunnel, comet, hoop and fighter rendering from `RushArt.kt`, with screen-local remembered resources. |
| `K/bonus/RushArt.kt` | Compose gameplay phases, introduction, status, teaching, progress and steering using the new artwork. |
| `K/bonus/RushLayout.kt` | Own sprite placement and clearance alongside existing projection and control geometry. |
| `K/bonus/RushScreen.kt` | Supply remembered art and restyle its existing `Action` buttons to match the rail. Preserve semantics and gesture handling. |
| `K/hub/StationCatalog.kt`, `K/hub/ShipHub.kt`, `K/MathApp.kt` | Apply the assumed display name and consume the catalog title consistently in the hub and pause route. |
| `T/cockpit/DashboardTest.kt`, `T/bonus/RushLayoutTest.kt`, `T/hub/ShipHubTest.kt` | Adapt existing drawing, clearance and accessible-title checks. |
| `src/android/app/version.properties`, `src/android/app/packaging.test.mjs` | Release version and existing version-code floor. |

Leave `catching/CatchEngine.kt`, both controllers, `RushEngine.kt`, `RingCourse.kt`, shared correction logic, session, storage and `reactor/` untouched. Existing `StationResults` and pending-save views already consume the catalog title.

## Sequence

### S1 — essential — Preserve and export the approved artwork

1. Import the study directory from `5ebfca2`. Merge its Knip entry into current main, retaining the Reactor exporters. Preserve the original review page and all five approved PNGs as independent visual references.
2. Extract painters shared by the browser review and sprite exporter. Both browser scripts must receive the extracted functions when serialized. Preserve the seeded landscape, grain, material gradients, lamps and atmospheric lighting. Keep `landscape()`'s opaque pixel writes off transparent object canvases.
3. Export only these reusable layers.

   | Station | Opaque backing | Transparent objects |
   |---|---|---|
   | Catch | Ice mountains, mist, stars, skyline and perspective deck | Parachute pod, recovery net, shell burst, winged question housing |
   | Rush | Indigo nebula, stars, speed streaks and concentric steel tunnel | Comet, illuminated hoop, silver fighter with exhaust |

   Use the original 720×1600 backing resolution and tightly bounded objects with room for their glows. Keep alpha clean and record each object's logical origin in its drawing code. Ship one reusable burst and vary its presentation across lanes.

4. Follow `ReactorChamber.kt` for `remember(resources)`, filtered bitmap drawing and reusable bounds. Keep equations, numerals, selection, indicators, buttons and feedback live. Draw shared glass panels procedurally.

**Tradeoff.** The two detailed backings increase APK size and decoded memory. They preserve the approved atmospheric texture without generating noise during gameplay. Avoid full-screen state variants, animation sheets, additional density copies, a new asset pipeline or a global cache. Report the actual APK difference.

### S2 — essential — Build Cargo Catch

1. Wire `CatchScreen` to the new renderer in both active and paused routes. Replace the illustrated pilot, companion ship, crystals and planetary artwork with the approved industrial recovery scene. Retain pilot identity and equipped companion elsewhere in the app.
2. Use the existing 412-unit safe viewport and `CatchField` anchors. Register the deck track to the net and resize or crop decorative background bands to accommodate the board. Keep the status, winged prompt, pause target and slider separate. Fit both single-line and two-line questions.
3. Preserve the three high, staggered starts, existing lane offsets, 6,300 ms descent and single rim sampling. The source canopy rises 141 pixels above its numeral and the hull extends 61 pixels below it. Fit the complete silhouette between the existing opening-row top and rim using the same progress. Replace the old globe clipping rectangle so the canopy remains visible. Keep the opening aligned to the existing ±55-unit acceptance interval and the slider's entire drag range.
4. Match the three approved poses.
   - **Opening.** Orange-and-white parachutes, steel pods, dark numeric windows, parked orange net and polished slider.
   - **Caught.** Seat the selected pod behind the foreground net, illuminate its lamps green and show the solved expression and check badge. Award text is `+10 points` only for `FIRST`. Show `Corrected!` for `CORRECTED`. Preserve the 1,200 ms hold.
   - **Miss.** Show three orange shell bursts at the rim during the existing 450 ms crash and retain `Missed the catch!`. A selected wrong pod follows its existing teaching path. Preserve retry, second-miss reveal and Continue. Fit compact pod artwork below the teaching action without covering the working.
5. Preserve untimed Motion OFF lane selection and separate Catch confirmation. Use a visible selected outline, spoken pod numbers and net instructions. Keep question, selected value, correction and solved descriptions accurate. Suppress unnecessary motion and retain the existing paused semantics behavior.
6. Apply **Cargo Catch** as the assumed display title through `Station.CATCH.title`, including hub accessibility, gameplay and pause. Preserve `Station.CATCH`, `planet-catch` and every receipt, best and earnings key.

### S3 — essential — Build Comet Rush

1. Replace the tunnel, cartoon comet, hoops and fighter. Anchor the backing's vanishing point to `RushLayout.horizon`, preserving circular geometry across aspect ratios. Give the comet its approved blue-white trail and keep existing resumed-time motion. Use the new artwork in the introduction too.
2. Treat `rush-open.png` as the first live approach following **Start flight**. Retain the tested `.58` to `1` hoop projection, lane spread, 4,400 ms approach, 600 ms crossing and 980 ms match hold. Fit the fighter and exhaust between the current rings and rail on the shorter board. Keep selected and matched markers distinct.
3. Recreate the glass header, gold counting dots, eight progress slots, numbered steering tabs and bottom actions. Keep actual prompt, working, level, choices and counters from the engine. Fit signed numbers, three-digit values and two-line prompts.
4. Match `rush-miss.png` with three near hoops above the teaching card, numbered counting guide when applicable, working, **Try again** and Pause. Preserve the different heading for a confirmed wrong number. Retry the same trio from far away.
5. Preserve `Rail`'s local-coordinate gesture mapping, selected `Role.Tab` semantics, disabled Fly state and separate confirmation. Motion OFF remains untimed with immediate confirmed crossing and still decorative art. Retain the existing eight-star results and replay behavior.

### S4 — essential — Integrate and release-check

Set `versionName=0.1.23` and `versionCode=24`. Update the packaging test to require a code above 23, identifying 0.1.22 as its predecessor. Update the living docs and run the gates below. Keep concurrent Reactor board fixes outside this change.

## Tests

Use existing files only.

- `T/cockpit/DashboardTest.kt` — replace the removed `planet` and `shipPrompt` calls. Check that the actual new question well separates both lines and the narrower pod window contains the complete signed label, including `-99`. Preserve unrelated cockpit pixel assertions.
- `T/bonus/RushLayoutTest.kt` — adapt existing clearance checks to the actual fighter, comet and hoop bounds. The named risk is the taller fighter overlapping near rings or the steering rail on short layouts. Retain the approach sweep and existing touch-size checks.
- `T/hub/ShipHubTest.kt` — update the expected accessible cargo-hatch title and retain compact and tall layout checks.
- `src/android/app/packaging.test.mjs` — update the existing version assertion.

Run existing `CatchEngineTest`, `RushSessionTest`, `RushSemanticsTest`, `RingCourseTest`, session and storage coverage unchanged. These already exercise the gameplay contract, retries, selection, settlement and rewards.

## Verification

- Regenerate the review and Android resources with `node docs/mockups/catch-restyle/export.mjs` and `node docs/mockups/catch-restyle/sprites.mjs`. Check that the approved reference compositions survive the extraction and that Android resources contain no example questions or answers.
- From the repository root with Node 22, run `npm ci`, `npm run lint`, `npm run format:check`, `npm run check:unused`, `npm test` and `dk check`.
- On ANU, use `anu_sync`, await successful `anu_job`, then submit `fastCheck` and `androidDebug` serially through `anu_run`, awaiting each result. Verify the revision, JVM and lint reports, APK version and APK byte difference against main.
- Review the installed accessibility descriptions, pause/resume, Motion OFF controls, teaching clearance and Family HQ footer. Leave comparative installed validation to the independent validator. No Gradle or emulator work on Valhalla.

## Validation

- **Claim:** Both installed stations reproduce the approved artwork while retaining the existing single-approach gameplay.
- **Metric:** Five matching visual states per layout, visible clipping or overlap, and failures per unanswered approach.
- **Method:** Independent `validator` under `agents/validator.md`. Use matching ANU debug APKs and disposable API 36 Folkvangr emulators with `-gpu host`, one at a time. Phone 824×1830 at 320 dpi, board 1080×1920 at 160 dpi. Launch with `adb -s <serial> shell am start -W -S -n com.dirtyredz.astromath.dev/com.dirtyredz.astromath.MainActivity`, appending `--ez com.dirtyredz.astromath.dev.extra.BOARD_MODE true` for board. Capture baseline openings and candidate gameplay using real generated questions. Record Catch opening, first-try success and parked crash, then Rush opening and expiry. Compare extracted frames side by side with the corresponding approved PNGs, excluding system bars. Retry both, inspect Motion OFF and pause, and confirm the board exit remains accessible. Retain evidence and clean scratch RGB frames, disposable AVD disks and job caches even on failure, respecting `.anu-workspace.json`.
- **Runs:** One deterministic walkthrough per SHA per layout.
- **Target:** All five candidate states visibly match their approved materials, silhouettes and composition on both layouts. No obscured numerals, controls or teaching. One failure per unanswered approach, no automatic return, same choices on retry and untimed Motion OFF.
- **Baseline:** pending

## Docs

- `docs/FEATURES.md` — describe Cargo Catch, parachute recovery, empty-net crashes and the redesigned Rush presentation.
- `docs/ARCHITECTURE.md` — document remembered sprite rendering and update current Catch terminology while retaining the existing timing and persistence contracts.
- `docs/DECISIONS.md` — record the December 28 concept C and Rush approval, sprite choice and stable historical activity key.
- `STRUCTURE.md` — register the study, exporter, shared panel helpers and replacement feature renderers. Remove the obsolete `PlanetArt.kt` entry.
- `docs/mockups/README.md` — link the approved study and its two regeneration commands.

No new `GOTCHAS.md` entry is warranted.

## Open questions / assumptions

- **Should Planet Catch become Cargo Catch?** The former title describes objects that have disappeared. Assume **Cargo Catch** for all player-facing text, subject to owner preference. The storage identity remains `planet-catch` either way.
- **Artwork scope.** The five approved states govern gameplay. Extend their visual language to introduction, selection, correction and success states while retaining shared pause, results and correction behavior. The approved recovery composition supersedes the cartoon pilot and companion inside that playfield.
- **Source revision.** Main at `5f5c2f7` contains Reactor 0.1.22 but lacks the approved study. Import its directory from `5ebfca2` without replacing main's newer configuration.
- **Docket.** `dk list` and `dk show` returned `DOCKET_NOT_A_REPO` despite Git recognizing the checkout. The readable `dk-f2aa2a52` body predates the approval supplied in this brief. Run `docket guide` before the first item write, claim the item in the implementation worktree and release it when finished.
- **Planning boundary.** No files changed, builds run or installed behavior verified in this planning session.