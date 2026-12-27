# Math Hyperdrive lead handoff v019c (2026-12-26, about 8 PM CT)

Report to Skippy only. Call the game Math Hyperdrive. Read v019b for rulings and older branches.
`.worktrees/` = `C:/Users/dirty/projects/.worktrees/astro-math/`; `val/` = `.worktrees/validation-v019/`.

## State: v0.1.9 is built, not published
- `main` and tag `v0.1.9` at `ba08e56` (pushed). versionCode 10.
- CI release run **52040550383** green; artifact `unsigned-v0.1.9-52040550383-1`.
- Repo renamed to `dirtyredz/math-hyperdrive`; runner `anu-astro-math` online.
- **Skippy signs and publishes.** The vault signing profile "astro-math" githubRepo must be
  `dirtyredz/math-hyperdrive` first. App ID and signing key unchanged.
- Sign-off PASS at `a8a8003` (`.tmp/astra/signoff3-report.md`); `ba08e56` adds only a test-name citation fix.
- V5 first scored FAIL by the validator's improvement rule; Skippy ruled it ceiling-only after the results
  (cockpit plan `## Validation`), and a fresh re-score passed (`val/v5/rescore.md`).

## Left, after publish
1. Signed v0.1.8 → v0.1.9 upgrade keeps pilots and scores.
2. Owner checks: a miss still looks like a miss; dk-8364f831 (shield display lag); dk-55a7241f (smoothness).
3. dk-eec57ab6 (in-app update to the next release), dk-f998ca1c (AVD and folder cleanup on ANU and Folkvangr,
   including `G:\astro-math-validate\v5-rerun`), dk-81950d0c (rest of rename).
4. Companion shop, dk-9425576c, for the next release: `91a2252` passes `fastCheck` and `androidDebug` on ANU.
   Not validated, reviewed or merged.
5. Filed from the lenses (P3): dk-2e02ee49, dk-eab025d7, dk-ac780364, dk-6e27e035. Also dk-1d117372 (adopt the shared
   game-services plugin; do not build own boards or accounts).

## Lessons
- Launch reviews with `usage/cli.js review-launch`; a plain `dispatch.js` run records no sign-off.
- Stopping the background task does not stop a managed Codex job; check its process tree and remote shells.

## Branches
| Branch or worktree | SHA | State |
| --- | --- | --- |
| `main` | ba08e56 + this commit | landed |
| `work/dk-752c267f/sfconsole` | ba08e56 | landed; delete |
| `work/dk-f987fad0/sladder`, `work/dk-6381d76f/supdate`, `dk-752c267f/smock2`, `scockpit` | 23bf7d8, ead4df7, 14db770, d716bdb | landed; delete |
| `work/dk-cddaaf5d/ssky` | 139820a | landed (v0.1.8); delete |
| `work/dk-f987fad0/smock`, `work/dk-6381d76f/smock` | f30e643, ab28942 | mockups copied into main; delete |
| `work/dk-9425576c/sshop` | 91a2252 | filed dk-9425576c (next release) |
| `work/dk-9425576c/sshopmock` | 8d46cdb | filed dk-9425576c (approved mockups) |
| `tmp/v3probe-before`, `-after`, `-after2`, `-after3`, `tmp/v5-before`, `-after`, `-after-57313e6`, `-after-d086f97` | | throwaway; never merge; delete |
| detached `diag-v3` (dirty), `val-b-probe-before`, `val-b-probe-after` | | throwaway; remove |
