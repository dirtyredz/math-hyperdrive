# Math Hyperdrive lead handoff v019c (2026-12-26, about 6 PM CT)

Report to Skippy only. Call the game Math Hyperdrive. Read v019b for rulings and older branches.
`.worktrees/` = `C:/Users/dirty/projects/.worktrees/astro-math/`; `val/` = `.worktrees/validation-v019/`.

## Candidate
`work/dk-752c267f/sfconsole` at **d086f97** (not merged or pushed). fastCheck (86 tests) and APKs built on Folkvangr
(`val/build-d086f97/`). Added today: arrival clock fix (f2d65b1, d086f97), "Before ranks" list (63617fc).

## Checks
| Check | Result | SHA | Report |
| --- | --- | --- | --- |
| A1 missed shot, V3 other parts | PASS (A1 overall FAIL on arrival only) | 033101e | `val/session-a1/` |
| Arrival (357-423 ms, guards) | PASS | d086f97 | `val/session-arr2/` |
| A2 settings UI | PASS | 033101e | `val/session-a2/` |
| A2 upgrade, old scores | PASS | 63617fc | `val/session-a2c/` |
| C board | PASS | 63617fc | `val/session-c/` |
| B ranks | **PENDING** (on ANU) | 63617fc | `.tmp/astra/val-b-report.md` |

## Review gate (Skippy approved)
`gate-cli take` done in the sfconsole worktree (claim in flight). Lenses running (componentization, abstraction,
topology, simplicity; Sol, read-only); reports `.tmp/astra/lens-*-report.md`. A successor gets no completion
notices: check the files.

## Left, in order (Skippy's answer e268c77d)
1. B PASS (FAIL: stop, report). Fix lens P0/P1 if any, file the rest with `dk add`.
2. Sign-off (`decide codex-review`, `review-signoff` body; brief it with the checks above and Validation amendments).
   Plans may need `Baseline:` lines (A1 report 279.58 ms arrival; A2b 0 of 3 old scores).
3. `gate-cli.js clear`, merge to main, push (public repo: GitHub no-reply email).
4. `scripts/release/rename-repo.ps1` (dry-run first); **tell Skippy at once** (vault profile "astro-math" must point
   at `dirtyredz/math-hyperdrive` before signing). App ID and signing key unchanged.
5. Tag `v0.1.9`; send Skippy the CI run id when green. **Never publish or sign**; Skippy does.
6. After publish: owner checks (a miss still looks like a miss; dk-8364f831 display lag), dk-eec57ab6, ANU and
   Folkvangr folder cleanup dk-f998ca1c, rest of rename dk-81950d0c.

## ANU / Folkvangr
ANU sync of new commits times out until anu-mcp 0.7.27 (their dk-8d2917c6); build on Folkvangr over ssh
(`git archive` + scp, own Gradle home). Folkvangr takes several jobs at once (owner, via Skippy); second emulator on
port 5556, never `adb kill-server` while another runs. Folkvangr's anu tool does not map astro-math yet.
Validators run via `decide diagnosis`; briefs in `.tmp/astra/val-*.md`.

## Branches
| Branch or worktree | SHA | State |
| --- | --- | --- |
| `main` | this commit | docs/items ahead of origin |
| `work/dk-752c267f/sfconsole` | d086f97 | in flight (lead) |
| `work/dk-9425576c/sshop` | 91a2252 | filed dk-9425576c: **Kotlin never compiled**; next release; ANU jobs cancelled, build on Folkvangr or after 0.7.27 |
| `work/dk-9425576c/sshopmock` | 8d46cdb | filed dk-9425576c (approved mockups) |
| `work/dk-f987fad0/sladder`, `work/dk-6381d76f/supdate`, `smock2`, `scockpit` | 23bf7d8, ead4df7, 14db770, d716bdb | in sfconsole; delete after ship |
| `work/dk-f987fad0/smock`, `work/dk-6381d76f/smock` | f30e643, ab28942 | mockups copied into sfconsole; delete after ship |
| `work/dk-cddaaf5d/ssky` | 139820a | landed (v0.1.8) |
| `tmp/v3probe-before`, `-after`, `-after2`, `-after3`, `tmp/v5-*` (3) | | throwaway; never merge; delete |
| detached `diag-*`, `val-*` worktrees | | remove after ship (check no validator is using `val-b*`) |

Also filed: dk-1d117372 (adopt shared game-services plugin; do not build own boards/accounts).

## Update about 7 PM CT: sign-off FAIL (round 1)
Report `.tmp/astra/signoff-report.md`. All validators incl. B passed. Docs commit 7b33204 is HEAD of sfconsole.
Missing evidence only: V5 frame work (builder running: `tmp/v5-after-d086f97`, `val/v5/`, then a validator), board
arrival (validator running, `val/session-brd/`), ranks review curve (asked Skippy, correlation 72b41652: owner OK to
narrow, or longer seeded prompt pass). Then sign-off round 2 (a third round goes to Skippy). Shop build queued on ANU
(j-my54smnn3965ac74, j-my54sq2fed2f4a0c).
