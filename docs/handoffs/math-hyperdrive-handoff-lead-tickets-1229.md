# Lead handoff 2026-12-29 (no-owner-step tickets)

## State

- `main` = `5e375de`, pushed. No release and no version bump (Skippy): it rides the next one.
  v0.1.28 (29) is still the published build.
- Done: dk-e9938497 (Freight bounds check), dk-a8b3df86 (mockup exports now in
  `docs/mockups/exports/`). Its two open notes were left as notes.
- Open: dk-3b479ee6. Debug builds now share `src/android/app/validator.keystore`; two ANU work
  directories gave the same signer. Left: validators fetching build outputs (harness work).
- dk-dd740c5d is closed; the owner said tap-to-move "Feels right".
- ANU on `41b5161`: fastCheck 206 tests, 0 failures. Sign-off PASS on round 3 (rounds 1 and 2
  failed on doc path text only).
- dk-86ede3ba: left on purpose (Skippy): cosmetic gain, release runner risk.
- Nothing is running.

## Waiting on the owner or a decision

- Station items in `verify`: owner play checks.
- dk-6e27e035 and the P3 ideas: owner call.
- dk-55a7241f: jank measurement on the real phone and wall.
- dk-1d117372: blocked on star-sling dk-4f25f349.

## Traps

- A `developer-light` dispatch that mentions mockups can be redirected by a hook to an Astra job
  that sends no notification and has no ANU tools; the lead then runs the ANU checks.
- A sign-off reply without a `VERDICT:` line records nothing; ask for it in the prompt.

## Branches and worktrees

| Branch | State |
| --- | --- |
| `work/dk-e9938497/stickets` | landed (`5e375de`); worktree removed |
| `work/dk-dd740c5d/{stap,sbump,sfix}` | landed |
| `work/restyle-mock` (`5ebfca2`) | superseded study, not merged on purpose |

No branch is in flight or newly filed. Older merged worktrees are left for the daily sweep.
`fix0118` holds ignored `.tmp` data, so the sweep will keep it.
