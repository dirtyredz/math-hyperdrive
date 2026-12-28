# Lead handoff 2026-12-27 (after v0.1.16)

## State

- **v0.1.16** Reactor Repair: tag on `32f8def`, release run `52219072342`, signed and published by Skippy.

## Queue

1. **S2d Comet Rush** (`dk-32ca5b8d`): waiting on the owner (Needs You `mh-comet-rush-review-1227`). No build before approval.
2. `dk-44b2f64f` board mode, Family HQ launch and wall-board check.
3. `dk-ad7b1ed2` (P3): two cosmetic gaps in Reactor Repair.

## In verify (family phone and wall-board play)

`dk-eea0dea8`, `dk-fd4c0f5c`, `dk-8b7a8e2c`, `dk-907f5d41`.

## Open branches and worktrees

- `work/dk-32ca5b8d/srush` (worktree `srush`, `f367bde`): Comet Rush plan and mockups, not merged. It is in flight on the owner's approval.
- Worktree `sreactor`: merged. It keeps an untracked review receipt that the gate protects, so it was not removed.
- Empty or leftover validation folders under the worktree home are not registered worktrees.

## Traps

- A sign-off run in a worktree did not clear the gate after merging: main needed its own claim and re-check.
- The push is refused while an item named in commits since the last release has no current status or "What's left:" line.
- A `Validation: none` item still needs an `Owner asks:` line, or sign-off fails.
