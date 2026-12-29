# Lead handoff 2026-12-28, 7:03 PM CT (Freight Snake)

## State

- v0.1.24 is released (tag `a6cbc18`). The owner's play check rejected Cargo Catch (feels like Sum
  Patrol; an end screen beat the destruction). **That Mailbox answer is fully handled**: ideas, pick,
  mockup and approval followed. It may be delivered again; do not redo it.
- Owner picked **Freight Snake** and approved the mockup "as shown" (dk-c9499c35). The current Cargo
  Catch is not patched (dk-2b76a57e stays open until Freight Snake ships; diagnosis in
  `.tmp/ideas/diag/report.md`).
- Plan with `## Chosen scope`: `docs/plans/2026-12-28-freight-snake.md`. All owner asks kept
  (Skippy was told none was cut or narrowed).
- Release rule from Skippy: 0.1.25 (26) ships when validator PASS and sign-off PASS. Tag it and send
  Skippy the tag and CI run ID (signed with profile astro-math). No separate OK needed.

## In flight: slices S1 + S2

- Astra (medium, account Lorelei, lane large-coding), job `47bcc256-b685-4ddf-88e4-557f3f9c9de7`,
  started 6:58 PM CT. Report: `.tmp/snake/s12-report.md` (with `.job.json`, `.events.jsonl`).
- Worktree `.worktrees/math-hyperdrive/snake`, branch `work/dk-c9499c35/sbuild`.
- At 7:03 PM: S1 committed (`dd66f13`); S2 uncommitted (FreightEngine, FreightController, tests,
  StationController and GameViewModel edits).
- The old lead closing may stop the job. Check for a live process and the report first. If it died,
  redispatch S2 on the same worktree with `.tmp/snake/s12-brief.md`, keeping the uncommitted work.

## Next

1. S3 (screens, controls, accessibility), then S4 + S5 (replace Cargo Catch, version, docs).
2. ANU-style builds on the **folkvangr** MCP, project `math-hyperdrive` (`fastCheck`, then
   `androidDebug`); ANU was backed up. Add the server with `control_session` action `mcp` if missing.
3. Independent validator (Astra, diagnosis lane, `agents/validator.md`), then sign-off.

## Traps

- Sign-off: `cli.js review-launch codex-review`; after reading PASS run
  `gate-cli.js clear <root>` **alone** (chaining it gets denied). Clear before any further commit.
- Tag: create it in one command and push it in the next, or the push gate refuses.
- Astra mockup and build runs tend to set their Docket item done; reopen it.
- The review publisher runs no scripts: review pages must be static images.
- A validator must cover question 6 with Pause and Home (the earlier one stopped at question 5).
- TaskStop leaves the Codex child process running; kill its tree.

## Open branches and worktrees

- In flight: `work/dk-c9499c35/sbuild` (above).
- Approved, ships inside sbuild: `work/dk-c9499c35/smock` (`6c5e8dc`, worktree `snakemock`).
- Superseded study, not merged: `work/restyle-mock` (its directory is already on main).
- All other `work/*` branches are merged; their worktrees are left for the daily sweep.
- Local `main` is 4+ docs-only commits ahead of origin (items and plan), not pushed. Push them
  before merging sbuild so sign-off's range stays clean.

## Backlog

`dk list`. Open from this stretch: dk-7e27d798 (catch jump; moot once Freight Snake ships),
dk-42241b1c (sprite exporter), dk-a8b3df86 and dk-86ede3ba (tidy leftovers). Station items in verify
wait on the owner's play checks.
