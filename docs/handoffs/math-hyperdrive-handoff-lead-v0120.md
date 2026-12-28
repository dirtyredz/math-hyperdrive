# Lead handoff 2026-12-28 (after v0.1.20)

## State

- **v0.1.20** (tag on `103ad73`): no early "All clear!" in the cockpit accessibility text, chain timing and
  impact each have one owner, Settings shows the version name only. Release run `52330803505` green;
  Signed and published 10:00 AM CT (profile `astro-math`, reported by Skippy).
- Validator compare PASS (`.tmp/validate-0120/report.md`), sign-off PASS (`.tmp/cleanup-batch/signoff2.md`).
  Structure lenses were not run (Skippy asked for sign-off only).
- The app is still not on the wall board.

## Queue

`dk-1d117372` is blocked on Star Sling `dk-4f25f349`. Otherwise check `dk list`.

## In verify (family phone and wall-board play)

`dk-849c03bc`, `dk-3841015b`, plus the items listed in the v0.1.18 handoff.

## Open branches and worktrees

- Merged: `cockpit` (`work/dk-bf154ca2/scockpit`), `fix0119`, `board`, `cleanup`, `fix0118` (left for the
  daily sweep); `sreactor`, `srush` (kept for their untracked review receipts).

## Traps

- The sign-off prompt must ask for a `VERDICT:` line or nothing is recorded.
- The anu MCP was not available to Codex jobs; they used the SSH fallback.

## Batch 3 (after the release)

- Pushed at `9075f17`, no release (no player-visible change): one owner for miss rules (dk-8230794b),
  unused grade field removed (dk-6e27e035), handoff moved (dk-933477b6). ANU `fastCheck` 158 passed,
  `androidDebug` passed, sign-off PASS. It ships with the next release.
- `dk-6e27e035` stays open: receipt retention is deferred (see its "What's left:" line).
- Branch `work/dk-8230794b/sbatch3` is merged; worktree `batch3` is left for the daily sweep.
- Next: the remaining unblocked items are P2/P3 tidy work (`dk list`); no lead handoff is pending on them.
