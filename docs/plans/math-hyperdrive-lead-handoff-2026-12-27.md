# Lead handoff 2026-12-27

Written by the outgoing lead at Skippy's request. A fresh lead runs the rest once Skippy says the disk has recovered.

## Next step (Skippy's ruling, decision (b))

1. Run one Astra check: earn a rules-1 (pre-ranks) best by playing a pre-ranks build, then upgrade to the candidate. Folkvangr emulator, `-gpu host`. No database edits. Plan: `math-hyperdrive-controller-storage.md`, "Validation" A3.
2. On PASS: merge `work/dk-7589b17e/s3` into `main`, push, tag, with **no further review round**. Attach the result to the plan's validation record. Send Skippy the tag and the green run id for signing. The last tag is v0.1.10.
3. On FAIL: stop and tell Skippy.

Launch, once, after Skippy's disk message (brief already written, throwaway worktree `validate-p3c` exists):

```
node ~/.claude/hooks/usage/cli.js decide diagnosis --repo C:/Users/dirty/projects/.worktrees/math-hyperdrive/validate-p3c --prompt-file C:/Users/dirty/projects/math-hyperdrive/.tmp/validate-p3c/brief.md --output-file C:/Users/dirty/projects/math-hyperdrive/.tmp/validate-p3c/report3.md
```

Run the returned `dispatch.command` as one background Bash. If it exits 2 again with plenty of disk, tell Skippy. Stay on the Astra lane.

### Launch failures so far

Three attempts around 4:05 AM CT exited 2 within a second of being accepted, with empty stderr and events (jobs `292b7d75`, `d42377bf`, third at `.tmp/validate-p3c/report2.md`). Two earlier runs of the same shape worked. Likely cause (Skippy): C: fell below 25 GiB free, so heavy launches are refused. A cleanup was running. Not confirmed.

## The 8 items

| Item | What | State |
|---|---|---|
| dk-e20be9b4 | Patrol controller | Done on candidate |
| dk-fb179ae4 | Patrol storage component | Done on candidate |
| dk-174c4184 | Patrol size in rank rules | Done on candidate |
| dk-9bc8228f | Shared mockup capture session | Merged to local `main` |
| dk-bcbf7dc2 | Mockup and handoff folders | Merged to local `main` |
| dk-f9d2924d | Publish temp cleanup | Merged to local `main` |
| dk-57c7363a | Unused wrong-answer pod mode | Done on candidate |
| dk-7589b17e | Ownership and boundary docs | Done on candidate |

Docket "done" for candidate items lives on the candidate branch until the merge. New follow-up on the candidate: dk-5bd6d967 (gallery grouping). dk-9425576c (wall board play) stays open for the owner; do not touch it.

## Candidate and branches

Candidate head for code: `f5c15be`. Branch `work/dk-7589b17e/s3` is at `7481432`; `src/`, `tests/` and `docs/mockups/` match `f5c15be`. Local `main` was `6ea70f8` before this note, unpushed (9 ahead of `origin/main`): plans, validation sections and the tooling merge.

Worktrees under `C:\Users\dirty\projects\.worktrees\math-hyperdrive\`:

| Path | Branch | SHA | Disposition |
|---|---|---|---|
| `work/dk-7589b17e/s3` | work/dk-7589b17e/s3 | 7481432 | Candidate, to merge |
| `work/dk-fb179ae4/s2` | work/dk-fb179ae4/s2 | 0bab339 | Contained in the candidate |
| `work/dk-e20be9b4/s1` | work/dk-e20be9b4/s1 | 66f8ee9 | Contained in the candidate |
| `work/dk-174c4184/sa` | work/dk-174c4184/sa | ec76b6b | Contained in the candidate |
| `work/dk-9bc8228f/sb` | work/dk-9bc8228f/sb | 639c83b | Merged to `main` |
| `visual-GLEBzs94hvuxDqv6` | visual/GLEBzs94hvuxDqv6 | 3e07e27 | Empty, delete |
| `validate-p3c` | detached | f5c15be | For the check above, delete after |
| `work/dk-79007520/sfix` | work/dk-79007520/sfix | ee77455 | From before tonight, already in `main` |
| `work/dk-9425576c/sshop` | work/dk-9425576c/sshop | 18891e7 | From before tonight, leave |

## Evidence

- Folkvangr queue (project id `astro-math`), on `f5c15be`: fastCheck `j-my5n4jmpb2bbd6a8` and androidDebug `j-my5n6uef911f0531`, both exit 0.
- Four structure lenses: P2 only, fixed in `2d40173..f5c15be`. Reports in `.tmp/review/`.
- Validator A and B: PASS (`.tmp/validate-p3/report.md`).
- Validator A2: PASS (`.tmp/validate-p3b/report.md`). Fly, both motion settings, correction, three-shield restart and the historical score matched on both builds, no crash. The historical best was **seeded into the database**, not earned by play.
- Sign-off: round 1 FAIL, round 2 FAIL, round 3 **ESCALATE TO SKIPPY** (`.tmp/review/signoff-r3.out.md`), on that seeded score only. There is no round 4.

## Standing notes (from RESUME.md and tonight)

- Android builds run on Folkvangr or ANU, never Valhalla. Emulator and validator runs on Folkvangr with `-gpu host`.
- The `folkvangr` MCP server had to be added to the lead's conversation by Skippy.
- ANU project id is `math-hyperdrive`; on Folkvangr it is still `astro-math`.
- App ID, signing profile name `astro-math` and key are unchanged.
- Release handoffs are now in `docs/handoffs/`.
