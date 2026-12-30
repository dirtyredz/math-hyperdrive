# Gotchas

- Board launches use the suffixed package for the Boolean extra and the unsuffixed
  activity class. See [Family HQ](family-hq-handoff.md). Software keyboards can bypass
  onUserInteraction, so count nickname edits explicitly. Keep game clocks separate from
  idle time and disable nested Back handlers such as the picture picker's on the board.

- **Math Blaster is off limits** -> this is an original game -> take no name, character, art, music,
  level or look from it.
- SQLite v4 imports `cadet` preferences even if patrol.db never existed. Ignore the old
  `eyes` colour. Map `emoji` to hearts or dots. Preserve legacy palette indices when
  changing display order. Only `muted` and `reduced` stay live in preferences.
  Import v1 bests as rules 1. Never seed receipts from them. Existing pilot.grade
  is historical and immutable. New rows use -1 when there was no grade preference.
  Count rules-2 receipts per pilot. A failed count must fail loading.
  Keep receipts append-only. Duplicate validation counts earlier rows for the pilot
  in insertion order so a late retry can recover its original promotion.
- The shop counts rules-1 and rules-2 Sum Patrol receipts and rules-2 Freight Snake, Moon Hop and Reactor Repair receipts
  for mission `six`. Ranks count rules 2 across the four ranked games. Keep Device bests on Sum Patrol.
  Always subtract the price paid. A pilot edit must preserve the equipped companion.
  Load the shop outside the optional leaderboard fallback so a failed read cannot show
  an empty wallet or reset equipment.
- Never insert Comet Rush into ranked receipts. The rank query counts every rules-2 row.
  Keep the same flight ID on save failure. Settle an eighth match
  even when the pause tick itself crosses the ring.
- Compose UI 1.10.6 maps Selected on a Button to Android checked. Use Tab for selected.
  A selected tab loses its redundant click action, so keep Fly through separate.
  Robolectric 4.16.1 can return empty provider nodes under legacy graphics. Follow
  RushSemanticsTest and use native graphics, checking descriptions, classes and bounds first.
  For changes after input, use ComposeHost to advance a test-local Compose frame
  before reading semantics. Idling the Android looper alone can leave the old labels in place.
- **A finished write can outlive its screen** -> closing the database in `onCleared` breaks the
  transaction, and a new screen can load before the write lands -> never close the app's store,
  and send every load and write through GameViewModel's `stored` so they run in request order.
- Freight accepts zero answers to keep four band-40 slots possible. Reversing into
  the first car undoes the actual pickup. A second miss resolves the ranked score
  but leaves the delivery unfinished. Keep the lesson and practice through pause.
  Resolve points on arrival for quiet saves, show them after entry.
  Acknowledge each new presentation token after drawing, including on resume.
  On a resolved sixth, Pause and Home queue a quiet save and freeze the presentation.
  Reuse the receipt after delivery. FreightSessionTest interrupts check, spill and backup
  to catch premature Results and double credit.
- Reactor ticks before input, so expiry wins a tie with Submit.
  Explosion is never done. Only six repairs can settle a ranked receipt.
- A second miss resolves the question before Continue. Moon and Reactor must settle
  the sixth answer on pause or background, including a landing at the pause timestamp.
  Reactor must check the entire row. A correct total with a wrong sign is a miss.
  Keep the submitted row for teaching even while showing the fitted solution.
  A guided hop after reveal must never call RunEngine.answer again.
- In flight, scale both axes from the 412-unit width. The 246-unit offset belongs only
  to the incoming projection. Aurora starts its 350-unit grid at 60% of the safe height.
  The muzzle and teaching controls use the raised lip, 69 grid units above that origin.
  Undo the grid’s vertical scale for text.
  Keep 58 × 58 dp minimum targets distinct and the missed beam’s full width clear
  of all three frozen hulls, including at the end of AIM on the board.
  Reject presses begun before settlement. Discard frame overshoot at phase changes.
  JUMP includes its own arrival. Motion OFF skips standalone arrivals, holds successful
  clears for 360 ms and cuts immediately on Continue.
  Six first hits earn 60. Older bests store only totals. Display whole tens capped at 60
  without rewriting records. An old 60 could represent five first hits plus bonuses or six hits.
- **The fly-in ends far away, not full size** -> `incoming` progress multiplies the AIM-zero pose,
  so changing `project` alone leaves a size jump at the handoff if that is lost. The deck bounds the
  near pose; make room for the approach by moving the far pose back, not the near one down
  (dk-79007520: clearance had cut outer travel to one unit).
- Release ID `com.dirtyredz.astromath.debug` preserves 0.1.2 (code 3) installs.
  Debug builds now use `com.dirtyredz.astromath.dev`. The unrelated 0.1.0 and 0.1.1
  certificates cannot follow this rotation.
- The 0.1.2 certificate SHA-256 is
  `8fa7ea2a18666f3eb362709ac4064a1d2ec79652d1944ad6205a4bc44506a8db`.
  Anyone can sign competing updates for unmigrated installs with that public debug key.
  It is gone from the tree but stays in git history. Never use it again.
- Debug builds share the public `app/validator.keystore` across ANU work directories.
  Replacing a machine-signed `.dev` install requires a one-time uninstall that deletes
  local saves. Only install trusted test APKs because anyone can use this debug key.
- `signing.lineage` cannot be recreated without the removed debug key. Retain it on
  every release and keep rotation at API 28. Only legacy `vX.Y.Z-sN` tags skip signed
  history checks. Verify an in-place update with saved cadet and grade bests on owner
  devices before rollout (dk-18199fe3).
- Raise versionCode above the last published code and update the floor in packaging.test.mjs.
  ANU owns Android verification. The Node gate does not compile Kotlin or validate an APK.
- **Installed apps keep the repository name they were built with** -> release URLs must match it
  exactly -> rename the repository before the first updater release (dk-81950d0c). Change `repo` in
  `ReleaseUpdater.kt` and `releases/contract.mjs` together. packaging.test.mjs compares them.
- A development build skips update requests. Validate the full install path with two
  published signed releases. Granting install permission returns to Settings and still
  requires Android's install confirmation. A cancelled installer leaves Install available.
- **Android 9 and 10 return no signer for an APK file with `GET_SIGNING_CERTIFICATES` alone** ->
  every update would be refused -> keep `GET_SIGNATURES` in PackageInspector.
- **`src/script-run/` is a verbatim template copy** -> local edits are lost on the next copy -> change the
  canonical file in `~/.claude/templates/scripts`.
- **A frame-commit callback registered inside `draw` misses that frame** -> Android captures the
  list before drawing, and the callback carries no timestamp -> listen before the traversal and use
  the frame's own timing (`PresentedFrame`).
- **Validator runs fill both disks** -> their scripts live in scratch folders, not the repo -> every
  validator or diagnosis brief must have the run delete decoded frames (`*.rgb`) after measuring and
  its emulator AVD disks and build caches when it finishes, on failure too. Keep the mp4, reports and
  evidence. Never clean a folder holding `.anu-workspace.json`.

_Living doc - refresh with /project-docs when it drifts._
