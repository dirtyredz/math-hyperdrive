# Lead handoff 2026-12-29 (after v0.1.28)

## State

- **v0.1.28 (29) is published**, signed by Skippy: CI run 52572057094, tag `3c2d718`.
  https://github.com/dirtyredz/math-hyperdrive/releases/tag/v0.1.28
- It moves the Freight Snake truck when a square directly next to it is tapped (dk-dd740c5d,
  `verify`). Sign-off PASS after one fix (a double tap overshot); emulator compare 0/21 adjacent
  taps before, 21/21 after. Motion OFF and a real phone were not measured.
- Skippy raises the owner phone check in Needs You.
  - Good: close dk-dd740c5d.
  - Not good: diagnose what was reported before changing anything.
- dk-a4f80b90 (swipe from anywhere) is closed: the owner said it works on 0.1.27.
- Nothing is running.

## Old Mailbox answers

Answers about the Freight Snake mockup, the cargo catch concept, the dock door delivery and the
0.1.26 swipe report may be delivered again. All are shipped; do not redo them.

## Waiting on the owner or a decision

- Station items in `verify`: owner play checks.
- dk-6e27e035 and the P3 ideas: owner call.
- dk-55a7241f: jank measurement on the real phone and wall.
- dk-1d117372: blocked on star-sling dk-4f25f349.

## Follow-ups filed

- dk-e9938497: keep the Freight board bounds check in one place.
- dk-a8b3df86: reopened; the mockup export move is still to do (the worktree sweep had closed it).

## Traps

- ANU has no emulator command. Send validators to Folkvangr (`ssh folkvangr`, `-gpu host`; reboots
  6 AM CT). The host must have no other emulator running, or the verdict is INCONCLUSIVE.
- Run `gate-cli.js take` before sign-off and launch it with `cli.js review-launch codex-review`.
  A sign-off run any other way records no receipt and has to be repeated.
- Sign-off needs an "Owner asks (verbatim)" **table** in the ticket, not a prose quote.
- Release-drift refuses a tag while a worked-on item is `wip`: set it to `verify` first.

## Branches and worktrees

| Branch | State |
| --- | --- |
| `work/dk-dd740c5d/stap` | landed (`8982785`) |
| `work/dk-dd740c5d/sbump` | landed (`b42bcf6`) |
| `work/dk-dd740c5d/sfix` | landed (`fd81421`) |
| `work/restyle-mock` (`5ebfca2`) | superseded study, its directory is on `main`; not merged on purpose |

No branch is in flight or newly filed; none was deleted. Merged worktrees are left for the daily
sweep. `fix0118` holds ignored `.tmp` data, so the sweep will keep it.
