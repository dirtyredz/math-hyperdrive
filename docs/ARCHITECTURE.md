# Architecture

## Offline Android client

- MainActivity hosts MathApp. GameViewModel routes the hub, shop, locker, settings, all five games, pause, save and results.
  It owns GameAudio and enables playback only while foreground and unmuted.
  All five games use StationPause. Settings and Pause share the device Sound and Motion preferences.
- Play, Fly, the cargo hatch, the lunar airlock, the engine room and ranked replay use the same [ranked rules](plans/astro-math-ranks.md#chosen-scope).
  RunEngine keeps six ordered integer questions, attempts and points. A timeout counts as
  a missed attempt even without a wrong number. The correction card uses dots for small
  sums and differences and expression steps for the other families. Each expression pairs
  a caption with its equation in WorkedStep. RankedProblem caches the rows and the four
  ranked games read just the equations aloud.
  RankCatalog maps completed questions to 52 levels and calculates the 25–20 second approach.
  ProblemGenerator.rankedPatrol takes the number of already saved patrols. PatrolMix reserves
  slots 1 and 4 for review and introduces the new band in 0, 0, 1, 3, 4, 4 progression slots.
  Curriculum supplies bounded integer expressions for each band. Keep the generated patrol
  for retries so questions and choices stay fixed.
- ShipHub draws the equipped sidekick, stars and a drifting rock on a separate layer. TempoMotion advances
  only on resumed frames. Motion OFF needs frames only while a tap reaction is active.
  The two upper station canvases use the available button height. Below 92 design units
  their icons sit beside the text so the canvas can scale uniformly.
  The hub shows one meter segment per saved patrol in the current rank. After completion
  the total replaces the meter. Results pairs the launch-grade score with the earned rank.
- GameViewModel starts the ranked station frozen in PatrolLaunch on replay, using the
  refreshed pilot. ActiveGame shares pause, resume and save completion. MathApp
  routes the concrete controller to its screen.
- StationController shares resumed time, cues and receipt delivery across Freight, Moon and Reactor.
  For Moon and Reactor, Pause ticks to the event time and settles a resolved sixth before navigation changes.
  The lunar airlock opens MoonController. MoonRoute supplies aim and jump geometry.
  MoonEngine submits once at touchdown, bounces on misses and guides a revealed
  answer without another attempt. Motion OFF cuts committed jumps to landing.
  MoonScreen shares the correction card, pause panel and station results with Freight.
- The cargo hatch opens Freight Snake. Its activity stays `planet-catch` for bests and earnings.
  Its ranked generator filters for nonnegative answers within each slot. Each warehouse
  layout and its reflection reserve a route through two pickups that sum to the answer.
  The longer aisle splits the first pickup across two crates. Reversing restores pickups.
  The step onto the dock submits once and invalidates the rest of the gesture.
  Feedback timers start after drawing and pause in the background. During CHECK,
  crates enter the door or hit the closing gate and recoil. Rejected loads spill
  and back out before retry or teaching. Accepted loads lock and add a car before advancing.
  On Pause or Home, FreightController freezes the presentation and queues a quiet
  write through GameViewModel if the sixth answer has resolved. Results waits for delivery.
  The normal save resends that receipt after the last locked load.
  PatrolStore recognizes the retry, so only one receipt earns credit.
  Leaving Pause for the hub resends the receipt and opens the hub only after it commits.
  FreightScreen acknowledges each presentation after drawing. FreightLayout maps the
  post-footer area to cells and controls. FreightInput queues crossed boundaries from
  a drag that starts on the resting engine, or one step from a swipe starting anywhere
  else, including letterbox margins, or from a tap on a square next to the engine, with each car following
  the trail. Motion OFF and accessibility actions step directly. After rejection, make-ten has its own lesson and other questions use
  the shared correction card.
- The hyperdrive opens RushController. RingCourse freezes eight trios at the launch level.
  RushEngine allows 4,400 ms to confirm Fly. Expiry clears steering and shows the
  working without a chosen number. Try again restarts the same trio from the far pose.
  Motion OFF settles a locked choice on resume. Pause and background advance to the event
  timestamp and settle the eighth match before changing screens. RushScreen shares
  RushLayout with RushArt and uses StationPause. RushController exposes the selected lane
  as Compose state so accessibility follows steering even with Motion OFF. The rail groups
  three tabs with local coordinates and keeps Fly through separate. Replay generates a fresh course.
- BonusStore keeps the latest flight ID and cumulative stars in one row per pilot.
  The transaction adds eight to the stored total; the caller passes no total. Banking
  the latest flight again adds nothing. Earlier flight IDs are not kept, so storage does
  not reject them. The store queue below keeps an older pending flight from landing after
  a newer one. GameViewModel updates only the active session's bonus total and shows it
  on the saved bonus result.
- The engine room opens ReactorController (0.1.22).
  ReactorCountdown spends resumed editing time. ReactorChamber overlays repaired parts
  and clock-driven effects. Expiry locks input for 1.5 resumed seconds before RunEngine.restart.
  EquationPuzzle retains the ranked choices and rejects extra parts that allow a second
  solution or invalid arithmetic. Advanced expressions keep the prompt fixed.
  ReactorLayout shares chip bounds between drawing and input. Short screens with room above the
  minimum touch size use tighter chip rows during play and reserve more space for teaching. ReactorEngine keeps draft history
  across pause and retry. Only Submit calls RunEngine.answer. A false row passes null
  and supplies its own correction heading. On reveal, the solution replaces the draft
  on the board while the card still shows the submitted row.
- Play, Fly and Sum Patrol replay each create a PatrolController with a frozen launch and a private CockpitEngine.
  CockpitScreen sends it gestures, frame ticks and presentation reports. The controller tracks
  resumed time, publishes frames and selects cues. Once the sixth question resolves with a
  shield left, a pause or background reaches DONE and hands one RunCommit to GameViewModel
  before navigation changes. The view
  model retries that same receipt and signals COMPLETE after installing the session and entering Results.
- CockpitEngine starts Play, Fly, replay, restart and retry with a locked 390 ms ARRIVAL.
  The engine ends ARRIVAL two display refreshes early, so the AIM frame lands at 390 ms on screen.
  Settlement opens AIM with the launch rank’s 20–25 seconds of resumed time. Only AIM accepts a new press.
  The ARRIVAL and AIM clocks hold until their view is on screen. PresentedFrame listens to the
  window's FrameMetrics, finds the frame that drew the view and reports when the renderer finished it
  (intended vsync plus total duration, the same path on every supported API). The engine
  charges from that time, however late the report arrives, after every entry to either and
  each pause. Renderer completion precedes panel scanout, typically by a few refreshes.
  Pause and background tick up to their edge first. A report still undelivered at a pause
  is dropped, so that sliver is not charged.
  Release ticks the clock first, so expiry wins a tie. FlightGeometry uses one 412-wide
  projection for the incoming, selectable and frozen field, shots and controls.
  Input opens with the rocks still far away, at 0.68 scale. Over the rank deadline they grow to 1.12,
  the outer pair dropping 72 units and spreading 20 each, the middle one dropping 42.
  Motion OFF holds the full-sized ready triangle.
  Aurora scales the lower 40% vertically to fit the console. FlightGeometry anchors
  both beams to the raised housing and keeps the correction action above it.
  Stars, trails and planets share resumed flight time across misses, teaching and retries.
  The shared drawing package owns the remembered Art, paths, gradients and common scenery.
  CockpitScreen remembers a FlightRenderCache for the canopy frame and dashboard text.
  Canopy rails depend on deck height. The equation depends on the displayed problem
  and whether its answer is visible, including the incoming question during JUMP.
  The right counter shows the launch level. Functions use a definition above the requested
  value. Numbered corrections use the same expression as the solved display.
- A correct shot freezes the field for the beam and fragments. The simultaneous bursts
  reveal the score. Between questions a 1,100 ms JUMP moves to the next planet,
  previews RunEngine.next at 710 ms and advances once at settlement. Continue after
  reveal takes the same passage without bursts or points. Retry keeps the scene.
  FlightSpace mirrors three views for the second half of the patrol. Motion OFF skips
  ARRIVAL and cuts directly between scenes after a 360 ms solved hold on success
  or immediately on Continue. Final resolution goes to DONE without a passage.
- On a wrong answer, MISS draws the beam behind all three asteroids for 1,000 ms.
  Its tip passes the original target position at 450 ms. All three accelerate from
  the start of the shot to separate shield contacts at 1,600 ms. Each draw allows
  up to 100 ms during the beam, then the approach is uncapped.
  Expiry starts a 600 ms MISS from the last drawn AIM positions without a beam or
  shot cue. Each draw allows up to 50 ms so a stall cannot skip the rush.
  Both clocks start on the first MISS draw. Motion OFF shows a still three-rock
  impact at expiry or after a 900 ms still beam for a wrong answer.
  One impact costs one shield and lasts 500 ms before teaching while shields remain.
  Each tick changes timed phase at most once and starts the next phase at age zero.
  The third impact enters GAME_OVER for 1.5 seconds, then resets RunEngine on the same
  question list and restores three shields. Only DONE triggers a save.
- MathApplication owns the one GameDatabase. No ViewModel closes it. Every load and
  write holds the store's fair mutex while it runs on the IO dispatcher, so calls run in
  request order across ViewModels. A reopened app loads the pilot after the writes an
  earlier screen left pending.
- GameDatabase opens patrol.db v4 on the IO dispatcher. Creation and v1 import seed one
  guest from cadet preferences. Upgrading v2 preserves the roster and selection.
  The v3 upgrade adds only the empty bonus table.
  SQLiteOpenHelper migrates bests and seeds Tempo atomically. Sound and Motion remain
  device preferences.
- ShopStore subtracts recorded costs from the earnings PatrolStore totals across grades
  for rules 1 and 2 of Sum Patrol and rules 2 of Freight Snake, Moon Hop and Reactor Repair. Each purchase row grants ownership. Equipment references
  an owned item for the same pilot. Confirm and Equip each check the selected pilot,
  apply the change and reload PlayerSession in one transaction. ShopFlow owns the preview, review,
  saving and failure states. It checks actions against the current session and locks
  submissions before dispatch. GameViewModel guards navigation, serializes the write
  and installs the returned session. The gallery, hub and cockpit
  share SidekickArt.
- PatrolStore joins pilots to rules-2 receipt counts and reads ranked bests for the active
  earned grade on Sum Patrol alongside separate rules-1 history.
  PlayerSession keeps raw history and shares best normalization and score formatting. StationResults uses
  the receipt’s activity-specific launch-grade best. Each ranked receipt earns six questions.
  GameDatabase assembles PlayerSession inside the transaction.
  Ordinary loads can omit unavailable records and history but require counts and shop data.
  A profile edit or switch refreshes the roster and records before navigation resumes.
- PatrolLaunch freezes the pilot, saved count, grade, activity, mission, rules and run ID.
  Freight can attach its final score on interruption. Other ranked games wait for DONE.
  Inside GameDatabase’s transaction, PatrolStore checks the starting
  count, inserts the receipt and updates the launch-grade best if improved. GameDatabase
  requires a full session refresh including records on both saves and retries. CommittedRun exposes
  the original before/after ranks, grade change and first ladder completion. An exact
  retry returns the original result with the latest session. Pending saves live in memory.
  A finished round's write, ranked or bonus, is not cancelled when the ViewModel clears,
  whether it is still queued or already in its transaction.
  A process death before the write completes still loses it.

## Board sessions

MainActivity owns an opt-in BoardSession, the awake flag and one elapsed-time deadline.
User interaction and nickname edits reset it. Resume rechecks it after sleep. Recreation
restores a live timestamp or starts fresh. BoardChrome reserves a footer outside every route.
The footer, Android Back and idle expiry call finish(). Normal pause settlement and the
app-wide write queue preserve completed results across reopen. Partial runs earn nothing.

## In-app updates

Only Locker opens Settings. On phones Back returns to Locker. The phone-only part of SettingsScreen owns the check and
download coroutines while on screen. Checking requires a tap. Install downloads a
newer release. Leaving Settings cancels pending work.

- ReleaseUpdater reads the latest GitHub release and accepts only `vX.Y.Z` tags with the exact
  APK and SHA256SUMS URLs. It follows HTTPS redirects to GitHub hosts only, limits sizes and
  checks the hash. Development builds never check or download.
- PackageInspector reads both packages. An update needs the permanent release ID, a higher
  versionCode and the one active signer pinned from `releases/signing-certificate.json`.
- SettingsScreen checks permission after verification and on return from Android settings.
  In the foreground, UpdateInstaller hands the verified file to Android through a
  FileProvider limited to `cache/updates/`. Android asks the user to confirm.

## Android releases

On a `v*` tag push, the Windows `math-hyperdrive-ci` runner checks the tag, main ancestry and
version, runs fastCheck and builds an unsigned APK. The Actions artifact and GitHub draft
carry the same APK and run-specific provenance. The runner receives no release signing key.

After reviewing the tagged publisher and successful run, the supervisor invokes
`sign_android_release_profile` with `profile=astro-math`, the tag and numeric `runId`.
The publisher matches the draft to the run, checks previous signed versions, aligns and
signs with v3, checks the active signer and predecessor, and verifies downloaded outputs
before removing unsigned inputs. Prior APKs share one download slot. Each attempt removes
its local workspace on success or failure. Retry the same run after an interrupted asset replacement.

## Product direction

The [action plan](plans/astro-math-action.md) supersedes the original garden design.
Later slices use Star Sling's shared Worker and D1 service for accounts, family boards and World.

### Game-services client boundary (planned)

The client will reach these through a shared game-services plugin extracted from Star Sling:
accounts and recovery, the 13+ age gate, kids' names, family boards and the world leaderboard.
Math Hyperdrive builds no versions of its own. The plugin is not built or integrated yet
(dk-1d117372, blocked on star-sling dk-4f25f349).

_Living doc - refresh with /project-docs when it drifts._
