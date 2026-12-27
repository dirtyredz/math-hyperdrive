# Math Hyperdrive lead handoff (2026-12-26, about 3:20 PM CT)

Report to Skippy only. The public repo uses the GitHub no-reply email. Call the project Math Hyperdrive.
`.worktrees/` means `C:/Users/dirty/projects/.worktrees/astro-math/`.

## Released
v0.1.8 is signed, published, verified from the download and confirmed on the owner's phone (dk-cddaaf5d closed).

## v0.1.9 (next release)
Contents (owner: "Bulk menu page and tanks into the next release aswell"): console F, asteroid accelerates on a miss
(dk-b280af28), settings page with in-app update (dk-6381d76f), ranks (dk-f987fad0). Both mockup sets approved.

- Branch `work/dk-752c267f/sfconsole` at **`c1ff3fc`**, not merged or pushed. App code is **`033101e`** (the build under
  validation); `c1ff3fc` adds only `scripts/release/rename-repo.ps1`, a runner-script line and STRUCTURE.md.
- ANU on `033101e`: fastCheck `j-my4veu9h070e4c0e` (82 tests), androidDebug `j-my4vl39f9e50497b`, APK SHA-256
  `88ff3120a01fc5bd473d9c8850c9dbae2748169136f2b51c5b0efc816f42848d`.
- Plans: [astro-math-cockpit.md](../plans/astro-math-cockpit.md) (on the branch), [math-hyperdrive-settings.md](../plans/math-hyperdrive-settings.md) and [astro-math-ranks.md](../plans/astro-math-ranks.md) (on local
  `main`; main's copies are newer).

## Validation so far
- V3 countdown expiry: PASS 6/6 on 4d175f3 (`.worktrees/diagnosis-v3-4d175f3/v3-rescore.md`); no engine or clock change
  since. Other V3 parts (arrival, solved-to-next, taps, pause, board) not run.
- V5 work per frame: PASS on 57313e6; validator prep saw no reason to re-run.
- Session A on 033101e: INCONCLUSIVE, nothing failed. qemu crashed 5 times (0xC0000005); likely cause is that the kit
  never set `debug.hwui.renderer=skiavk` (not proven). Report `.worktrees/validation-v019/session-a/report.md`.
  The kit now sets it; record whether crashes stop.

## Queue
1. Session A re-run at about 4:30 PM CT on Folkvangr (preferred) or ANU after Star Sling; Skippy says which. As two
   dispatches, A1 then A2 (`.worktrees/validation-v019/RUNPLAN.md`). Kit host config is `hosts.ps1`; Folkvangr's `Dir`,
   `Sdk`, `Adb`, `Emulator`, `Node`, `Java`, `SystemImage`, `AvdPrefix` are unfilled until Skippy forwards the anu-mcp
   lead's report (anu-mcp dk-91a58e60).
2. Sessions B (ranks, seeded grades 6-12 approved by the owner) and C (board). Delete AVD disks after every session.
3. All PASS: review sign-off (ask Skippy), merge `sfconsole` to main, push, run `scripts/release/rename-repo.ps1`
   (dry-run first), ask Skippy to change `githubRepo` in onepassword-vault `android-signing-profiles.json` profile
   `astro-math` to `dirtyredz/math-hyperdrive`, tag `v0.1.9`, send Skippy the run id. Signing publishes, so have the
   signed upgrade from v0.1.8 checked before the owner installs.
4. After publish: owner install checks "Does a miss still look like a miss?" and dk-8364f831; dk-eec57ab6 (prove the
   in-app update with the release after v0.1.9); ANU folder cleanup dk-f998ca1c; rest of the rename dk-81950d0c (local
   folder, runner name and `G:\` paths; needs a fresh lead session).

## Rulings today (Skippy unless said)
- **V3 (B):** in-app presented AIM frame to expiry, original tolerance of two frames (about 268 ms); amended after the
  results, and the plan says so.
- **Bolt (A):** full 1000 ms bolt drawn under the asteroid, no hit effect; V4 amended before measuring.
- **Settings validation:** entry is "Settings & updates" in the Locker, not one tap from the hub.
- **R5:** in-app timing, two frames, amended before results.
- **Display lag:** shield loss shows 223-529 ms late on the emulator, both builds: phone check dk-8364f831.
- **Motion OFF stall:** first AIM frame took 2.7-2.8 s to draw on the new build against 0.6-0.7 s on v0.1.8 (emulator).
  Unexplained; session A1 measures it on both builds.
- **AVD cleanup:** dk-f998ca1c.
- **GitHub rename:** repo part only, before v0.1.9 is published; app ID and signing key unchanged.
- Standing: validator-PASS slices may sign off, merge, push and tag; FAILs, third sign-off rounds and target changes go
  to Skippy.

## Updated after 3:32 PM CT: nothing is running
- **Start session A on Folkvangr now** (Skippy): `ssh folkvangr` (account Folkvangr, key `~/.ssh/runner-box`, computer
  name `DESKTOP-SD91L5K`), tooling `C:\Tools\family-hq-ci` (Android 36 google_apis x86_64), work dir
  `C:\ci\validator\astro-math`, no `G:` drive. Temporary AVD per run, then delete it. Boot:
  `emulator.exe -avd <job> -port 5554 -no-window -no-snapshot -no-boot-anim -no-audio -gpu host`, then set skiavk. Stop:
  `adb -s emulator-5554 emu kill; adb kill-server`. Keep the ssh session open (the emulator dies with it), one emulator
  job at a time, the box reboots 6 AM CT. Full text: anu-mcp `docs/runbooks/folkvangr.md`. Put these in `hosts.ps1`.
  Report RELEASED after.
- **Probe APKs** in `validation-v019/apk/` (event names in `validation-v019/PROBES.md`, logcat tag `V3Edge`):
  - `probe-after-033101e-dev.apk` (commit `8fea41a`), SHA-256
    `9d8457b05de027049316d28ffec38d7440441beb682e9826845aa0e45691ce5d`.
  - `probe-before-v018-dev.apk` (commit `a7e843e`), SHA-256
    `7b69a9a0074d1f7165b457e9f9e79e9ad8a51b417d506eec54f3847836c771e4`.
  - Uninstall between probe and clean APKs. v0.1.8 has no ARRIVAL phase.
- **Companion shop** built at `91a2252` on `work/dk-9425576c/sshop`: Node 17/17, **Kotlin not compiled** (Folkvangr
  tools were unavailable to the builder; astro-math is not mapped there), not validated. Report
  `.tmp/astra/shop-build-report.md`. Not part of v0.1.9.
- Branch table corrections: `sshop` is at `91a2252`; `tmp/v3probe-after` `8fea41a` and `tmp/v3probe-before` `a7e843e`
  (worktrees `v3probe-after`, `v3probe-before`) are throwaway; never merge.

## Companion shop (dk-9425576c, S2-S; release after v0.1.9)
Screens approved by the owner (`docs/mockups/shop/` at `8d46cdb`). Must not merge into v0.1.9. Its Kotlin will likely be
uncompiled; compile it on Folkvangr or a free ANU, then validate after v0.1.9.

## Branches and worktrees
| Branch or worktree | SHA | State |
| --- | --- | --- |
| `main` | this commit | ahead of `origin/main` by docs and items only |
| `work/dk-752c267f/sfconsole` | `c1ff3fc` | v0.1.9 candidate, in validation |
| `work/dk-9425576c/sshop` | `7f0b860` at writing | in flight (Astra) |
| `work/dk-9425576c/sshopmock` | `8d46cdb` | approved shop mockups; sshop copies the folder |
| `work/dk-f987fad0/sladder`, `work/dk-6381d76f/supdate` | `23bf7d8`, `ead4df7` | merged into sfconsole |
| `work/dk-f987fad0/smock`, `work/dk-6381d76f/smock` | `f30e643`, `ab28942` | mockups; folders copied into sfconsole, not merged |
| `work/dk-752c267f/smock2`, `work/dk-752c267f/scockpit` (worktree `cockpit`) | `14db770`, `d716bdb` | contained in sfconsole |
| `work/dk-cddaaf5d/ssky` | `139820a` | shipped in v0.1.8 |
| `tmp/v3probe-after` (worktree `v3probe-after`) and `tmp/v3probe-before` | from `033101e`, `139820a` | throwaway, in flight; never merge |
| `tmp/v5-before`, `tmp/v5-after`, `tmp/v5-after-57313e6` | `879b7a5`, `1bcbe4f`, `7804ab2` | throwaway; delete |
| detached `diag-clock`, `diag-v3`, `val-fconsole`, `val-ssky` | | can be removed |

`validation-*` and `diagnosis-*` folders are evidence, not worktrees. Delete merged and contained branches after v0.1.9
ships.
