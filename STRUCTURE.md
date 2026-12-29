# Math Hyperdrive - structure

Math Hyperdrive is a local Android arcade game.

## Architecture at a glance

The native Android app opens into a ship hub. Later slices connect to a shared Worker + D1
server, following the sibling project Star Sling. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Layout

Nested Android packages and files illustrate responsibilities within the enforced Android home.

```
docs/             living docs, plans and Docket items
docs/plans/       product and implementation plans
docs/handoffs/    release and lead handoffs
docs/mockups/     static portrait review sheets, SVG sources and headless PNG exporters sharing capture.mjs
docs/mockups/gallery/  shared SVG artwork and gallery sources
docs/mockups/gallery/flight/  approach, flight and motion studies with their playback checks
docs/mockups/{catch,console,moon,ranks,reactor,rush,settings,shop}/  study sources and review pages
docs/mockups/catch-restyle/  approved recovery and tunnel study, scene.mjs and sprites.mjs Android exporter
docs/mockups/wrong-catch/  Cargo Catch reaction study, standalone comparison and phone frame exporter
docs/mockups/freight-snake/  approved cargo train, script-free review page, scene.js and PNG and WebP exporter
docs/mockups/reactor-meltdown/  approved study, chamber.mjs layers and sprites.mjs Android exporter
anu.commands.json ANU Android gates
knip.json         unused-code check configuration
src/android/      Gradle setup, catalog and wrapper
  releases/       APK provenance, staging, publication and public signing records
    publish-work.mjs  temporary publish workspace and prior release verification
  app/            application build, version and Node packaging tests
    src/main/     manifest and resources
      res/drawable-nodpi/          station backings, machinery and effects
      kotlin/com/dirtyredz/astromath/
        MainActivity.kt, MathApp.kt   lifecycle and navigation
        board/BoardSession.kt, BoardChrome.kt  idle deadline and reserved Family HQ footer
        MathApplication.kt           the one app-wide store
        hub/, players/, results/      ship and sidekick motion, pilot picker/editor, locker and debrief
        hub/ShipHub.kt               active pilot, cargo hatch, lunar airlock, engine room, hyperdrive and six-round rank meter
        results/Results.kt, StationResults.kt  station bests, shop earnings and promotions
        drawing/Art.kt, Scenery.kt   canvas adapter, palette, Compose host, buttons and shared scenery
        drawing/StationPanels.kt, StationSprites.kt  steel panels and filtered bitmap drawing for Catch and Rush
        shop/                        sidekick catalog, shared art and gallery
        shop/ShopFlow.kt             selection, review, pending action, failure and Back
        math/, game/                 curriculum and run rules
        game/RankCatalog.kt          earned levels, grade titles, patrol size and ranked approach duration
        math/PatrolMix.kt            six ordered review and progression slots
        math/Problem.kt, Curriculum.kt  integer expressions, captioned steps and bounded rank bands
        catching/CatchEngine.kt      single drop, empty-net and wrong-pod timing, rim geometry, lane selection and resolutions
        catching/CatchController.kt  basket and lane input
        catching/CatchScreen.kt, CatchScene.kt, CargoArt.kt  touch, pause, pods and recovery net
        freight/FreightBoard.kt, TrainRoute.kt  constructive warehouse and reversible pickups
        freight/FreightEngine.kt, FreightController.kt  delivery, practice and interrupted score protection
        freight/FreightScreen.kt, FreightLayout.kt, FreightInput.kt  safe-area projection, tracing, swipes and accessible steps
        freight/FreightScene.kt, WarehouseArt.kt, DockArt.kt, FreightLesson.kt  train, dock feedback and make-ten retry
        moon/MoonEngine.kt, MoonRoute.kt  landings, assistance, aim and arc geometry
        moon/MoonController.kt, MoonScreen.kt  gestures, tap confirmation and resumed frames
        moon/MoonScene.kt, MoonArt.kt  lunar surface, pilot, rocks and feedback
        reactor/EquationPuzzle.kt, ReactorEngine.kt  chip constraints, drafts, attempts and settlement
        reactor/ReactorController.kt, ReactorScreen.kt  session clock, taps and pause
        reactor/ReactorCountdown.kt  round balance, danger thresholds and meter
        reactor/ReactorLayout.kt, ReactorArt.kt  shared targets, status and countdown
        reactor/ReactorChamber.kt, ReactorDeck.kt  layered machinery, chips and feedback
        bonus/RingCourse.kt, RushEngine.kt   grade-band triples, steering and crossings
        bonus/RushController.kt              bonus receipt, pause and completion
        bonus/RushScreen.kt, RushArt.kt, RushLayout.kt  rail, tunnel, teaching and bonus results
        cockpit/, learning/          flight simulation, art, input and teaching
        cockpit/PatrolController.kt  launch, flight clock, input, presentation, cues and completion
        cockpit/FlightGeometry.kt    uniform viewport, targets, controls and shot sequence
        cockpit/FlightSpace.kt       planetary views, stars and resumed trail motion
        cockpit/PresentedFrame.kt    when the frame holding a draw finished rendering
        cockpit/FlightRenderCache.kt   deck frame and dashboard text reused across draws
        cockpit/Dashboard.kt         live status, two-line prompts, score and level
        cockpit/Aurora.kt            round-four F canopy, raised display, towers and trim
        cockpit/AsteroidArt.kt       numbered ore, shots, fragments and shield impact
        cockpit/Miss.kt              missed shot path and incoming asteroid timing
        cockpit/jump/                passage, arrival timing and art
        learning/CorrectionView.kt, AnswerPod.kt  dots, numbered worked steps and reveal art
        settings/SettingsScreen.kt   shared controls, version and manual update states
        settings/                    release check, verified download and Android install handoff
        players/PilotPictureArt.kt   pilot picture badges
        players/BeforeRanks.kt       device mission label and historical standings
        players/Player.kt            earned rank and saved patrol count per pilot
        session/GameViewModel.kt     screen transitions, pilot session, settings, audio lifetime, queued writes, retries
                                     and the ActiveGame lifecycle for all five stations
        session/StationController.kt, StationPause.kt  Catch, Moon and Reactor clocks, cues, settlement and pause controls
        session/PlayerSession.kt     roster, normalized bests, score text and raw history
        session/                     launch receipts, promotion results and session refresh
        storage/GameDatabase.kt      SQLite v4 schema, profiles, sessions and transactions
        storage/PatrolStore.kt       roster with ranked counts, bests, receipts and earnings
        storage/BonusStore.kt        last flight ID and lifetime stars per pilot
        storage/ShopStore.kt         balance, purchases and equipped sidekick
        audio/                       synthesized effects
    src/test/     JVM tests mirroring main Kotlin packages, including native SQLite under Robolectric
                  board/ covers session timing and the activity launch flag
scripts/owner/    owner-run PowerShell steps
scripts/ci-runner/ Windows runner setup and capacity hook
.github/workflows/ tag-triggered unsigned Android build
tests/releases/   draft asset recovery and publish cleanup tests
src/script-run/   Node script wrapper (copied template)
```

**Enforced homes:**

- `docs/` - living docs, plans and Docket items
- `scripts/ci-runner/` - Windows runner setup and capacity hook
- `tests/releases/` - release script tests
- `.github/workflows/` - tag-triggered release build
- `scripts/owner/` - owner-run steps; `owner-run.ps1` 1.0.0 and its example, copied from `~/.claude/templates/scripts`
- `src/script-run/` - canonical Node script wrapper, `script-run` 1.1.0, copied verbatim; do not edit
- `knip.json` - unused-code check configuration
- `src/android/` and `anu.commands.json` - Android client, tests and remote build commands

## Where to find things

- Product plan: [docs/plans/astro-math-mvp.md](docs/plans/astro-math-mvp.md)
- Board integration: [Family HQ handoff](docs/family-hq-handoff.md)
- Space arcade design: [action plan](docs/plans/astro-math-action.md) and [mockup review](docs/mockups/README.md)
- Cargo Catch: [S2a plan](docs/plans/math-hyperdrive-planet-catch.md), [0.1.23 restyle with Comet Rush](docs/plans/2026-12-28-catch-restyle.md)
- Moon Hop: [S2b plan](docs/plans/math-hyperdrive-moon-hop.md)
- Reactor Repair: [S2c plan](docs/plans/math-hyperdrive-reactor-repair.md), [meltdown redesign](docs/plans/2026-12-28-reactor-meltdown.md) in 0.1.22, installed check pending
- Comet Rush: [S2d plan](docs/plans/math-hyperdrive-comet-rush.md), implemented for 0.1.17, installed validation passed
- Local pilots and progression: [S2 plan](docs/plans/astro-math-s2.md)
- Work items: `dk list` (see [AGENTS.md](AGENTS.md))
- Commands and fast gate: [CLAUDE.md](CLAUDE.md)

## Structural debt

Last full review: 2026-12-26 (four lenses, P2 and P3 findings, nothing blocking).

Keep the feature packages flat. Grouping hub, players and settings under ship or hangar
would change tested paths without removing dependencies. Game and math own shared rules.
Cockpit, learning and results own presentation. Cockpit drawing stays beside its geometry
and engine. The shared drawing package removes the shop dependency on cockpit.
See the [tidy batch](docs/plans/2026-12-28-tidy-batch.md) and dk-a8b3df86 for remaining work.

_Living doc - refresh with /project-docs when it drifts._
