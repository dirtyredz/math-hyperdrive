# Lead handoff 2026-12-28 (after v0.1.18)

## State

- **v0.1.18** board mode, Reactor Repair and Comet Rush fixes: tag on `1e551d8`, release run
  `52297202058` green, draft release up. Skippy signs with profile `astro-math`.
- Family HQ already released its tile (Board 0.1.57, `dk-a7da3602` there). Its installed-board
  check waits for the signed 0.1.18.

## Queue

1. `dk-849c03bc` (P2): stretched Planet Catch and Moon Hop button text at 1080x1920. Reported by
   the Family HQ validator; not reproduced here.
2. `dk-3841015b` (P3): Comet Rush lane should report `selected`, not only `checked`.

## In verify (family phone and wall-board play)

`dk-44b2f64f`, `dk-ad7b1ed2`, `dk-e90a06e5`, `dk-eea0dea8`, `dk-fd4c0f5c`, `dk-8b7a8e2c`,
`dk-4149fe3d`, `dk-907f5d41`.

## Open branches and worktrees

- Unmerged, filed on `dk-3841015b`: `work/dk-e90a06e5/ssel` (worktree `lanesel`).
- Merged: `board`, `cleanup`, `fix0118` (left for the daily sweep); `sreactor`, `srush` (kept for
  their untracked review receipts).
- The `validate-0118` folder may remain as an empty directory Windows would not delete.

## Traps

- The ANU project is `math-hyperdrive`. `anu_run` of an older commit needs `anu_sync` of it first.
- Compose reports `selected` as `checked` for non-tab roles; `Role.Tab` still did not set
  `isSelected` in the Robolectric test.
- A sign-off needs an independent compare PASS against the scope the release claims. Narrow the
  plan before validating, and measure the old build too.
- Start sign-off with `cli.js review-launch codex-review` so the push gate records it.
