---
id: dk-ad7b1ed2
type: task
created: 2026-12-27
status: wip
since: 2026-12-28
area:
priority: P3
rank: zzzzzn
parent:
fixes: []
blocked_by: []
relates: []
---
# Reactor Repair: show Motion OFF in the heading and match the board reactor size

Seen by the validator on 2c98ae2 (v0.1.16), compared with docs/mockups/reactor/. Neither breaks a validation target.

- The resumed circuit heading omits "Motion OFF".
- The board reactor is smaller, with simpler surrounding wiring, than the board mockup.

Updated the resumed Motion OFF heading, board core size and chamber wiring. Added heading and layout tests.

What's left: Run ANU fastCheck and androidDebug on work/dk-ad7b1ed2/sfix. The ANU tools were unavailable during implementation.
