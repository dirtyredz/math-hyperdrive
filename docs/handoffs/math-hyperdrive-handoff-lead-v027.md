# Lead handoff 2026-12-29 (after v0.1.27)

## State

- **v0.1.27 (28) is published**, signed by Skippy: CI run 52495486188, tag `bf2a3b8`.
  https://github.com/dirtyredz/math-hyperdrive/releases/tag/v0.1.27
- It steers Freight Snake from a swipe anywhere, including one starting on Pause (dk-a4f80b90,
  `verify`). Sign-off PASS in round 3; emulator compare 2/6 start points before, 6/6 after.
- Owner play check raised by Skippy: `mh-0127-swipe-check-1229`.
  - Good: close dk-a4f80b90.
  - Not good: diagnose what was reported before changing anything.
- dk-18ff72b3 (dock door delivery) is closed: the owner approved it on 0.1.26.
- Nothing is running.

## Old Mailbox answers

The 0.1.24 wrong-catch answer was delivered again. Freight Snake replaced that game; do not redo it.

## Waiting on the owner or a decision

- Station items in `verify`: owner play checks.
- dk-6e27e035 and the P3 ideas: owner call.
- dk-55a7241f: jank measurement on the real phone and wall.
- dk-1d117372: blocked on star-sling dk-4f25f349.

## Traps

- ANU has no emulator command. Send validators to Folkvangr (`ssh folkvangr`, `-gpu host`; reboots
  6 AM CT); drivers are in `.tmp/validate-a4f80b90/`.
- Command Deck refuses a heavy job when C: has under 25 GiB free; the dispatch exits 2 with no
  report. The reason is in `~/.claude/codex-jobs/records/<job>/`.
- A host restart kills a validator: resume with `dispatch.js --resume <report>.job.json`.
- Sign-off needs an "Owner asks (verbatim)" **table** in the ticket, not a prose quote.
- Release-drift refuses a tag while a worked-on item is `wip`: set it to `verify` first.

## Branches and worktrees

| Branch | State |
| --- | --- |
| `work/dk-a4f80b90/sswipe` | landed (`4613cc6`) |
| `work/dk-a4f80b90/sbump` | landed (`ee0b0b8`) |
| `work/dk-a4f80b90/sreview` | landed (`0c7962b`) |
| `work/restyle-mock` (`5ebfca2`) | superseded study, its directory is on `main`; not merged on purpose |

No branch is in flight or newly filed; none was deleted. Merged worktrees are left for the daily
sweep.
