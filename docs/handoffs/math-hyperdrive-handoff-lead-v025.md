# Lead handoff 2026-12-28 (after v0.1.25)

## State

- **v0.1.25 (Freight Snake) is published**, signed by Skippy (CI run 52434936094, tag `97ad832`).
- Owner play check is in Needs You: `mh-0125-freight-snake-play-1228`. Skippy relays the answer.
  - Good: close dk-c9499c35 (now `verify`) and dk-2b76a57e.
  - Not good: diagnose what was reported before changing anything.
- The tidy slice (roster pilot names, Sum Patrol pause buttons, Rush-only sprite exporter) is on
  `main` at `5abd1be`, **not released**. Batch it into the next release.
- Nothing is running.

## Old Mailbox answers

The Cargo Catch idea, both Freight Snake mockup entries and the 0.1.24 play check were delivered
again several times. All are handled; do not redo them.

## Waiting on the owner or a decision

- Station items in `verify` (dk-32ca5b8d, dk-44b2f64f, dk-eea0dea8, dk-fd4c0f5c, dk-8b7a8e2c,
  dk-4149fe3d, dk-849c03bc, dk-ad7b1ed2, dk-e90a06e5, dk-3841015b): owner play checks.
- dk-6e27e035 and the P3 ideas: owner call.
- dk-86ede3ba: moving the ANU runner folder and service needs an elevated re-registration.
- dk-55a7241f: jank measurement on the real phone and wall.
- dk-1d117372: blocked on star-sling dk-4f25f349.

## Open, not urgent

- dk-a8b3df86: only the mockup export folder move is left.
- dk-3b479ee6: validator compare runs. Debug APKs from different build slots sign with different
  certificates, and validator runs cannot fetch build outputs. Work around: the lead downloads the
  APKs, and the validator re-signs both with one throwaway key or uses a fresh AVD per SHA.

## Traps

- Astra runs may not have the folkvangr tools: run `fastCheck` yourself after them.
- `developer-light` can be redirected to a detached Astra job with no notification, and once started
  in the wrong folder with a missing worktree. Launch `dispatch.js` directly with an existing
  worktree.
- Release-drift refuses a tag while a worked-on item is `wip`: set it to `verify` first.
- Sign-off needs a validator PASS on the reviewed code, also after a sign-off fix, and a named plan
  with an Owner asks line. `gate-cli.js clear <root>` runs alone, after Skippy has read the verdict.

## Branches and worktrees

- All `work/*` branches are merged except `work/restyle-mock` (superseded study; its directory is
  already on `main`; not merged on purpose).
- Merged worktrees are left for the daily sweep.
