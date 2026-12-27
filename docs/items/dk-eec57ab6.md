---
id: dk-eec57ab6
type: task
created: 2026-12-26
status: done
since: 2026-12-27
area:
priority: P1
rank: zzn
parent:
fixes: []
blocked_by: []
relates: []
---
# Prove the in-app update with the release after v0.1.9


v0.1.9 is the first release with the in-app updater, so the upgrade from inside the app can only be proven against a later release. When v0.1.10 is published: on an installed v0.1.9, use Locker, Settings & updates, check, install, and confirm the new version and that pilots and scores survive.

Closes the real-data check of dk-6381d76f.

## Notes

### 2026-12-27T23:44:50.886Z · resolved · agent

Closed 2026-12-27: emulator run installed v0.1.9, used Settings & updates to check and install 0.1.10 (11); pilots, scores and active pilot unchanged (.tmp/upgrade-v0110-da856f6/report.md, section for dk-eec57ab6). Emulator, not a physical device.
