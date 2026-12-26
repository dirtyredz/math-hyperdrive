# Math Hyperdrive

An original math arcade game for kids, built portrait-first for the family wall board and phones.

The [Android app](docs/FEATURES.md) includes the ship hub, local pilot profiles and Sum Patrol.
Test builds are under [Releases](https://github.com/dirtyredz/math-hyperdrive/releases). Accounts, family boards and World are later slices.

## Installing updates

Once your signed build has **Locker → Settings & updates**, tap **Check for update**,
then **Install** if a newer release is available. If Android requests permission, allow
installs from this app and return to confirm installation. Use the manual steps below
to get the first build with Settings or if the check is unavailable.

Signed releases require Android 9 (API 28) or newer. Download `math-hyperdrive.apk` and
`SHA256SUMS` from the official Releases page above. Compare the APK's SHA-256 with the
listed value before installing. The old test signing key is public, so avoid mirrors.

For 0.1.2 and 0.1.3, install over the existing app to keep the cadet and scores. If Android
refuses the update, stop and report it. Uninstalling deletes local saves. New development
builds install separately.

## Tooling

```powershell
npm ci
npm run lint
npm run format:check
```

See [CLAUDE.md](CLAUDE.md) for the full fast gate and [STRUCTURE.md](STRUCTURE.md) for the layout.
