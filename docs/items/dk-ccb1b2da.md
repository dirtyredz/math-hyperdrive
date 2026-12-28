---
id: dk-ccb1b2da
type: bug
created: 2026-12-28
status: verify
since: 2026-12-28
area:
priority: P1
rank: zzw
parent:
fixes: []
blocked_by: []
relates: []
---
# Planet Catch: start planets higher, crash on miss as a failure, loosely aligned columns


Owner ask, 2026-12-28 11:05 AM CT (relayed by Skippy), verbatim: "plannet catch, the planets need to start farther up. planets shouldent be popping back up they should crash and count as a failure, the planets should be roughly closely aligned left ot right with each other but not exact."

Acceptance:
- Planets spawn farther from the catch line.
- A missed planet crashes and counts as a failure; it never pops back up.
- Planets' horizontal positions are roughly aligned with jitter, not identical.
- Before/after screenshots on the Folkvangr emulator.

## Notes

### 2026-12-28T17:33:51.233Z · open · agent

Lead installed check pending on Folkvangr for fec61eb (0.1.21 code 22). Compare phone and board openings against ca379c9, then verify one phone miss, explicit retry and saved result.

### 2026-12-28T17:52:55.601Z · open · agent

v0.1.21 signed and published 2026-12-28. Pending: owner play check.
