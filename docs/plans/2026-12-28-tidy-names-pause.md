# Tidy: pilot names, Sum Patrol pause, sprite exporter (dk-a8b3df86, dk-42241b1c)

Owner asks: none new; these are structure review notes from the backlog (dk-a8b3df86) and the Freight Snake deferral (dk-42241b1c).

## Scope

Loading and Customize show the roster-aware pilot name; the Sum Patrol pause screen uses the shared PilotButton controls and keeps every action; two pause toggles tapped in one frame both persist; the archived sprite exporter generates Rush sprites only. Moving the mockup export folders stays out.

## Validation

- Claim: the loading and Customize screens show the same roster name as the other screens, and the Sum Patrol pause screen keeps every action on phone and board.
- Metric: names shown; each pause action's result; pause control touch targets at least 48 dp.
- Method: independent validator, Folkvangr disposable API 36 AVD, -gpu host, installed debug APKs, pilots created through the app. Same steps on both SHAs at 720x1600@320 and 1080x1920@160. The same-frame double tap cannot be driven on a device; the JVM test `MathAppTest` covers it.
- Runs: one deterministic pass per layout per SHA.
- Target: two pilots with the default name are told apart on loading and Customize; every baseline pause action still works; no control under 48 dp.
- Baseline: 564ea4b, measured by the same compare run.
