# Decisions

## 2026-12-29 - Share a disposable signer across debug builds

ANU isolates Android homes by work directory. Their generated keys differed, so Android
rejected in-place upgrades during validator comparisons (dk-3b479ee6). The debug build
of `.dev` now uses [validator.keystore](../src/android/app/validator.keystore) with
the standard public Android debug credentials. Anyone can sign a development update.
Use this identity only on test devices.

This fresh key is unrelated to the retired 0.1.2 signer and the release lineage.
Release builds remain unsigned in Gradle and the vault broker signs them separately.

## 2026-12-28 - Freight Snake

The owner approved the [warehouse study](mockups/exports/freight-snake/) at 6c5e8dc
to replace Cargo Catch with Freight Snake.
The [replacement plan](plans/2026-12-28-freight-snake.md#chosen-scope) keeps
`planet-catch` for historical scores and credit. [Dock arrival](plans/2026-12-28-freight-door.md#chosen-scope)
submits the load even during a drag. The dock finishes rejecting the
whole load before teaching. An interrupted sixth can save quietly so Results
waits for the player to complete the delivery.
Swipes steer from anywhere on the play area, per the 0.1.26 owner play check (dk-a4f80b90).

## 2026-12-28 - Wrong cargo pod

The owner chose [option A](mockups/exports/wrong-catch/index.html) so the player can see which
pod they caught before the lesson opens. Keep the number readable under the red X,
then split just that pod. The 1.2 seconds delay teaching only. The attempt still counts at contact.

## 2026-12-28 - Cargo Catch and Comet Rush

The owner selected [concept C and the Rush study](mockups/exports/catch-restyle/index.html) and named the station Cargo Catch.
Use the study’s text-free layers for detailed machinery while keeping questions and answers live.
Keep `planet-catch` so historical receipts, bests and earnings still belong to the same station.

## 2026-12-28 - Reactor Repair countdown

The owner approved the second study (f21114e) at 12:34 PM CT. The [chosen scope](plans/2026-12-28-reactor-meltdown.md#chosen-scope)
supersedes the elapsed timer and two-state chamber. Export transparent layers from
the approved source with `node docs/mockups/reactor-meltdown/sprites.mjs` to keep
the detailed metal and fire while letting danger change independently of repairs.

## 2026-12-28 - One attempt per approach

The [owner change](plans/2026-12-28-planet-comet-miss.md#chosen-scope) supersedes free
returns so a missed row gives immediate feedback. An empty basket costs one ranked
attempt across all three planets. Letting rings pass without Fly requires a retry.
Catch still scores only first successes and Rush still awards eight cosmetic stars
after eight matches. Motion OFF remains untimed.

## 2026-12-28 - Shared Android drawing

Shop and cockpit both use drawing for canvas primitives and scenery. Keeping flight caches
with the cockpit lets the gallery share sidekick art with flight without importing flight code.
Retain the existing feature packages and matching tests. Grouping them under ship, patrol
or rendering would move files while leaving the same dependencies. See the
[tidy batch](plans/2026-12-28-tidy-batch.md#chosen-scope).

## 2026-12-28 - Family HQ board sessions

Follow Star Sling's explicit Boolean opt-in and fixed 180-second idle return so the
shared launcher can resume the same locked task. Family HQ owns kiosk policy and
maintenance. Board Settings omits the updater to keep permission and installer screens
out of play. See the [launch contract](family-hq-handoff.md).

## 2026-12-27 - Three-asteroid impact

To avoid a jump at expiry, all three asteroids rush in from their last drawn positions
over 600 ms. A wrong shot starts their 1,600 ms approach as the beam fires. Either
impact costs one shield. Motion OFF skips the rush and keeps the wrong-shot beam
still for 900 ms. The owner confirmed the feel on installed v0.1.12 ([dk-ca789e24](items/dk-ca789e24.md)).

## 2026-12-27 - Comet Rush

The [approved bonus flight](plans/math-hyperdrive-comet-rush.md#chosen-scope) awards
eight cosmetic stars on completion. Unlimited retries earn the same celebration.
A separate per-pilot total and last flight ID keep storage bounded and isolate the
bonus from ranked questions, shop earnings and bests.

## 2026-12-27 - Reactor Repair

The [approved build depth](plans/math-hyperdrive-reactor-repair.md#chosen-scope)
uses three arithmetic sockets and one answer socket for advanced expressions.
Keeping definitions, units and bases fixed preserves the ranked question. Each
set of chips admits one true row so the original worked example always applies.

## 2026-12-27 - Moon Hop

The owner [approved one overhead problem](plans/math-hyperdrive-moon-hop.md#chosen-scope)
and three numbered rocks. Six separate forks preserve ranked review order and keep
two-line functions readable. Dragging chooses a destination with no time limit.
Motion OFF separates selection from confirmation. Each resolution fills one cell.
Only first tries score. Moon Hop shares rank and shop credit and keeps its own grade best.

## 2026-12-27 - Planet Catch

The owner approved the [numbered planets and rules A–C](plans/math-hyperdrive-planet-catch.md#chosen-scope).
Both games use the same ranked mix, so each saved six-question round counts equally for
promotion and pays one shop point per score point. Its personal
best appears on Results and Device bests stays on Sum Patrol.

## 2026-12-26 - Companion shop

The [approved screens](mockups/exports/shop/index.html) separate buying from equipping.
Confirming a purchase keeps the current companion flying. The selected companion
appears beside the cadet and opposite Pause. The [S2 scope](plans/astro-math-s2.md)
credits one point per saved score point, including earlier completed patrols.
Using receipts and recorded costs keeps retries and price changes from changing
past earnings or charges.

## 2026-12-26 - The rename keeps the Android identity

The project, folder and repository are Math Hyperdrive. These old names are deliberately kept:

- Android application ID `com.dirtyredz.astromath` (releases add `.debug`), the Kotlin package,
  the signing key, the `astro-math` signing profile, the key alias and the `ASTRO_MATH_*`
  variables, so installed copies keep updating in place with their pilots and scores.
- `G:\astro-math-runner`, the runner name `anu-astro-math` and the service
  `actions.runner.dirtyredz-astro-math.anu-astro-math`, which describe the installed runner,
  until it is reinstalled.

## 2026-12-26 - Locker settings and updates

The [approved settings entry](mockups/exports/settings/index.html) replaces the Locker switches.
Keep Pause shortcuts so changing Sound or Motion never requires leaving a patrol.
Updates follow the sibling apps' manual check and Android confirmation flow. The active
release signer must match the pin because the predecessor key is public.

The [rank screens](mockups/exports/ranks/index.html) use the earned title in Locker and the
level on Aurora's right tower. This supersedes the earlier grade counter.

## 2026-12-26 - Earned grades

The [ranks decision](plans/astro-math-ranks.md#chosen-scope) supersedes Grade 1 starts,
grade selection and uniform 25-second attempts. Every pilot begins at Cadet I. Six
saved patrols earn one rank regardless of score. Four ranks earn a grade. Approach
time falls by 100 ms per level to a 20-second minimum in both motion modes.
Rules 2 separates earned play from selectable-grade records within SQLite v2.

## 2026-12-26 - Aurora console

The owner chose [round four F](mockups/exports/console/round4/phone-f.png) for its rounded,
layered finish. It supersedes the Review 07 frame and instruments on both
phone and [board](mockups/exports/console/round4/board-f.png). One shield bank leaves room for
score and grade on the right and a higher, two-line question display in the centre.

## 2026-12-25 - Review 07 cockpit

The owner approved [forward flight and the integrated console](plans/astro-math-cockpit.md#chosen-scope-lead-2026-12-25-overrides-everything-below).
Removing grips, the energy meter and crew overlays leaves the windscreen clear for
borderless numbered rocks. The console shows score, shields and the pilot’s grade.
Answer time begins when all three targets settle so the fly-in costs no thinking time.

## 2026-12-25 - Local pilots

The [approved S2-P scope](plans/astro-math-s2.md#chosen-scope-overrides-everything-below)
keeps guest play one tap away. Local IDs let children share a nickname, change pictures
and rename a pilot without losing scores. Grade and appearance belong to each pilot.
Sound and Motion stay shared so switching pilots cannot re-enable either setting.

## 2026-12-25 - Remove the committed debug keystore

With the release identity provisioned and `signing.lineage` recorded, nothing needs the old
key. Debug builds use the default Android debug key. History keeps the public key; the owner
accepted rotating away from it instead of rewriting history.

## 2026-12-25 - Preserve family installs through v3 rotation

Keep `com.dirtyredz.astromath.debug` permanently for releases so Android can update the
existing installation and retain its data. Raise minSdk to 28 for v3 rotation and isolate
development builds under `.dev`. API 26 and 27 cannot follow this migration.

The owner chose a dedicated self-hosted Windows runner for unsigned builds on reviewed
release tags. Keep fork workflow approval enabled and restrict tag creation to trusted
maintainers. A persistent runner can be compromised by untrusted workflow code even with
a tag filter. Never approve untrusted jobs on it. Signing stays with the vault broker.

## 2026-12-25 - Follow the Star Sling pattern

**Why:** Owner ask: same pattern for the board, accounts, family boards and worldwide scoreboard.
**Rejected:** not recorded.
See the planned [game-services client boundary](ARCHITECTURE.md#game-services-client-boundary-planned).

## 2026-12-25 - Portrait-first

**Why:** Owner ask: it must work on vertical devices (board and phones), not wide desktop screens.
**Rejected:** a wide, desktop-style layout.

## 2026-12-25 - An original game

**Why:** Supervisor constraint: nothing from Math Blaster (name, characters, art, music, levels, look).
The owner chose Math Hyperdrive for now. The package identifier remains provisional.
**Rejected:** copying or imitating the original.

## 2026-12-25 - S1 crew

The owner chose Tempo (concept 8) as the starting sidekick. Keep hair inside the helmet
and use small, single-colour emoji eyes. Other sidekicks and accessories wait for S2.

## 2026-12-25 - S1 cockpit

The owner approved the [asteroid approach](plans/astro-math-approach.md#chosen-scope)
after phone playtests. Each attempt now lasts 25 active seconds across K–5. A wrong tap
or timeout costs a shield. A single correct shot sends fragments into the other two
asteroids so the player clears the field without a separate dodge. Only first answers score.
The v0.1.1 playtest supersedes the action plan's recharge and music rules. Three impacts
restart the patrol. Keep sound effects and leave background music for a later design.
Compose Canvas provides the pseudo-3D flight view. Profile the
phone before reconsidering the renderer. See the [approved scope](plans/astro-math-action.md#chosen-scope).

Grade sets the question mix and separates local records. Default to grade 1 for instant play.
Family HQ's fixed 180-second idle deadline belongs to S3 board mode only.
