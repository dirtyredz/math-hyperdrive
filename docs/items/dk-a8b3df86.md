---
id: dk-a8b3df86
type: task
created: 2026-12-25
status: todo
since: 2026-12-28
area:
priority: P3
rank: y
parent:
fixes: []
blocked_by: []
relates: []
---
# Tidy the local-pilots review notes

Non-blocking structure review notes on S2-P (2026-12-25):
- records key is not typed; records(grade) and complete() can drift at S2-L (GameDatabase.kt).
- raw legacy totals leak to UI; give one display-ready best and score format (Results.kt, PlayerSession.kt).
- use the roster-aware pilot name on loading, save-error, customize and cockpit views.
- pause screen still uses old controls (CadetSwitches, Art.button); move to PilotButton.
- StationCatalog and GameViewModel.cadet/best now only used by tests (revisit at S2a).
- move pilot picture art out of PilotSheet.kt; mission label out of PlayerPicker.kt.
- mockups: move playback checks out of export.mjs; put exports in a subfolder.

Pilot pictures and the mission label now live with their presentations. Score text is shared, legacy totals already use displayBest, and the VM best shortcut is gone. Station is used in production and the cadet shortcut was already removed.

Flight studies are grouped in docs/mockups/gallery/flight/ with their playback checks in playback.mjs, and PatrolStore builds its best-score reads and writes from one typed record key.

What's left: Roster-aware pilot names on the pending and Customize screens and PilotButton on the Sum Patrol pause screen (both change what is shown), and moving the generated mockup exports into a subfolder (a large move of tracked files and links).

## Notes

### 2026-12-26T01:30:09.050Z · open · agent

Sign-off P2 (2026-12-25): PlayerStore contract lives with the SQLite code but uses session types; move it to session/ and have storage implement it.
