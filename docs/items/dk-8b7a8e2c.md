---
id: dk-8b7a8e2c
type: feature
created: 2026-12-27
status: verify
since: 2026-12-27
area:
priority: P2
rank: zzzy
parent: dk-32ca5b8d
fixes: []
blocked_by: []
relates: []
---
# Reactor Repair station

Implement and validate S2c per docs/plans/math-hyperdrive-reactor-repair.md, including constrained arithmetic, advanced answers, sixth-answer settlement and mixed progression.

Implemented for 0.1.16 (17). On 2c98ae2: ANU fastCheck j-my6pm0oeb5d3b74a (133 tests, 0 failures) and androidDebug j-my6pt4ib893b77e6 passed; sign-off PASS; independent installed validation PASS on Folkvangr (-gpu host). The advanced one-socket layout was not reached in installed play; unit tests cover it.

What's left: family play on the physical phone and mounted board (audio and reach included). Two cosmetic differences from the mockups seen by the validator: the resumed circuit heading omits "Motion OFF", and the board reactor is smaller with simpler wiring.
