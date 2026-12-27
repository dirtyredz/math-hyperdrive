# Math Hyperdrive lead handoff v0110 (2026-12-26, about 8:30 PM CT)

Report to Skippy only. Call the game Math Hyperdrive. Read v019c and v019b for rulings and older branches.
`.worktrees/` = `C:/Users/dirty/projects/.worktrees/math-hyperdrive/` after the folder rename.

## Do first: dk-79007520 (priority one for 0.1.10)

Owner, v0.1.9 on the phone: "the asteroids are coming in quick but are stopping directly in front of me instead of
further away and slowly getting close ocer time". Dispatch a diagnosis (never a guess), then a fix with a real-path
test. Skippy suspects the arrival change `d086f97`; unproven. It goes ahead of the shop if the shop cannot ship
without it.

## State

- v0.1.9 is signed and published. Owner confirmed pilots and scores kept. Emulator upgrade v0.1.8 to v0.1.9: PASS
  (`.tmp/upgrade-v019/evidence/`); old scores show under "Before ranks" and pilots start at Cadet I, as intended.
- Unanswered owner checks: dk-8364f831 (shield lag), dk-55a7241f (smoothness), dk-eec57ab6 (update screen now,
  in-app update at 0.1.10).
- Folder rename (dk-81950d0c): `scripts/release/rename-folder.ps1` is merged into local `main`; Skippy runs it. (done 2026-12; script since removed)
  Afterwards: the `anu-mcp` edits need commit, build and Folkvangr queue reinstall (the script prints the commands).
  The ANU registration step has never run for real, so check it.
- Local `main` is ahead of `origin/main` and unpublished. The release gate still has the two rename script files
  pending sign-off.

## Shop, 0.1.10

`work/dk-9425576c/sshop` at `a4ae602` (main merged, versionCode 11). ANU `fastCheck` `j-my57dtuh82844705` (92 tests)
and `androidDebug` `j-my57dvw60671510f` passed. Left: the S2-S validator block in [astro-math-s2.md](../plans/astro-math-s2.md) (record its
baseline; upgrade continuity needs a release-ID build, a `.dev` install cannot show it), sign-off, merge, tag, and
send Skippy the tag and green run id.

## After 0.1.10 and the rename

dk-fa45d771: first full structural review (Skippy approved). Also dk-f998ca1c (AVD cleanup) and the P3 items in v019c.

## Branches

| Branch or worktree | SHA | State |
| --- | --- | --- |
| `main` | this commit | landed locally, unpublished |
| `work/dk-9425576c/sshop` | a4ae602 | in flight: next lead (0.1.10) |
| `work/dk-9425576c/sshopmock` | 8d46cdb | filed dk-9425576c (approved mockups, copied into sshop) |
| `work/dk-f987fad0/smock`, `work/dk-6381d76f/smock` | f30e643, ab28942 | mockups copied into main; delete |
| `tmp/v3probe-before`, `-after`, `-after2`, `-after3`, `tmp/v5-before`, `-after`, `-after-57313e6`, `-after-d086f97` | | throwaway; never merge; delete |
| detached `val-b-probe-before`, `val-b-probe-after` | | throwaway; remove |

Removed this session (merged): `sfconsole`, `supdate`, `sladder`, `smock2`, `scockpit`, `ssky`, `srename`, `diag-v3`.
