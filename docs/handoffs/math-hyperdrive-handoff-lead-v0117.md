# Lead handoff 2026-12-27 (after v0.1.17)

## State

- **v0.1.17** Comet Rush: tag on `a2eaea8`, release run `52232150212`. Signing is Skippy's, profile `astro-math`.
- All four S2 stations are built. `dk-32ca5b8d` is in verify.

## Queue

1. `dk-44b2f64f` board mode, Family HQ launch and wall-board check.
2. `dk-ad7b1ed2`, `dk-e90a06e5` (P3): cosmetic and accessibility gaps in Reactor Repair and Comet Rush.

## In verify (family phone and wall-board play)

`dk-eea0dea8`, `dk-fd4c0f5c`, `dk-8b7a8e2c`, `dk-4149fe3d`, `dk-907f5d41`.

## Open branches and worktrees

- No unmerged branches. Worktrees `sreactor` and `srush` are merged; each holds an untracked review receipt the gate protects, so they were not removed.
- Empty validation folders under the worktree home are not registered worktrees; Windows refused their removal.

## Traps

- **Harness:** a sign-off receipt from a worktree does not carry to the merge on main, so main needs its own claim and sign-off (file a Docket item in the harness repo).
- The push is refused while an item named in commits since the last release has no current status or "What's left:" line.
- The app has one app-wide store (`MathApplication`); never close it from a ViewModel. New writes go through its queue.
