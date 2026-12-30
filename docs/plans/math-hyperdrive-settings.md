# Math Hyperdrive: settings page and in-app update (dk-6381d76f)

Draft by Astra, 2026-12-26. Second owner ask, same day, relayed by Skippy (verbatim): "Math hyperfrive stil has no menu page to update the game from inside".

## Chosen scope (lead, 2026-12-26; overrides everything below, including the amendment)

**Validation amended before measuring** (Skippy, 2026-12-26): where the target says Settings is one tap from the hub, read "reached from the Locker's Settings & updates, as approved in the mockups". The in-app upgrade is INCONCLUSIVE until a release later than v0.1.9 exists.

**Mockups APPROVED as shown** (owner Mailbox answer 2026-12-26, operation 95d210a4): `docs/mockups/settings/` at commit 20edd78 on `work/dk-6381d76f/smock` (now under `docs/mockups/exports/settings/`). Entry is the Locker's "Settings & updates" button. Version numbers in them are examples.

Ships in **v0.1.9 with console F**, the asteroid change (dk-b280af28) and ranks (dk-f987fad0): owner, verbatim, "Bulk menu page and tanks into the next release aswell". It no longer ships on its own. Build on a branch from console F. Take the version number from the merged tree.

Owner asks, both rows: "missing a settings page and update buttons"; "Math hyperfrive stil has no menu page to update the game from inside".

| Item | Decision | Why |
| --- | --- | --- |
| Mockups (phone, board), owner picks first | keep | ruling |
| `Screen.SETTINGS` with one entry point, the one in the mockup the owner picks (the draft mockup opens it from the Locker); Back returns there | keep | smallest shape that meets the ask |
| `settings/SettingsScreen.kt`: existing Sound and Motion, installed version and code, Check for updates, Install update, message line | keep | the asks |
| Port Star Sling's `ReleaseUpdater`, `PackageInspector`, `UpdateInstaller` into `settings/` with all their safety checks | keep | copy the sibling |
| Manifest permissions, restricted FileProvider, pinned signer in BuildConfig | keep | required to install safely |
| Ported `ReleaseUpdaterTest` with signer, package and version cases; one ViewModel navigation test; one packaging assertion | keep | cheap checks |
| Gear on every menu, settings host/route, paused-patrol state, Pause extraction | cut | hub-only entry makes them unnecessary |
| UpdateController, transport split, separate updates package, extra test files, progress percentage, compact mockup | cut | beyond the sibling and the ask |
| Real upgrade from inside the app to a newer published release | keep | only proof of the ask; needs a release after the first updater one |

Rename (dk-81950d0c): rename the GitHub repository **before** the first updater release, so the app is built with the final name and exact asset-URL checks still match.

## Amendment (lead; superseded where Chosen scope differs)

- Ships on its own from `main` (v0.1.8) if console F (v0.1.9) is still blocked when this is ready. The draft assumes F lands first; that is not required.
- Owner picks phone and board mockups before any build.
- The project is being renamed to `math-hyperdrive` (dk-81950d0c): the update check must use the repository name that exists at build time.

## Owner asks (verbatim)

| # | Owner's words (verbatim, with source) | Slice | Real-data acceptance check | Status |
|---|---|---|---|---|
| 1 | "missing a settings page and update buttons" — owner, Mailbox answer on installing v0.1.4, 2026-12-25, operation `cf38cccb`, [dk-6381d76f](../items/dk-6381d76f.md) | S1–S4 | On the installed app, a settings page opens, and its update control finds a newer published release and gets it installed. | kept |

## Goal

Give Math Hyperdrive a recognizable Settings page with shared Sound and Motion controls, installed version, manual update discovery and a verified, Android-confirmed upgrade that preserves local pilots and scores.

Diagnosis: none (new feature, never shipped in earlier versions).

**Felt target.** A parent can find Settings immediately from the ship, see which version is installed, check for an update and understand every subsequent action without visiting GitHub. A child can change Sound or Motion and return to exactly where they were. Play stays one tap away.

**Comparable apps inspected**

| App | Pattern to copy | Deliberate difference |
|---|---|---|
| Star Sling | `settings/{SettingsHost,SettingsRoute,SettingsScreen,ReleaseUpdater,PackageInspector,UpdateInstaller}.kt`. Header gear, separate settings route, manual Check and Install, GitHub Releases, verified APK and FileProvider. | Use Math Hyperdrive's existing device preferences, art and rotated signing identity. Omit Star Sling-specific help, music, backgrounds and board integration. |
| Family HQ | `family-command-center/src/android/phone/.../settings/updates/UpdateScreen.kt`, board `UpdatePanel.kt` and core `UpdatePresentation.kt`. Installed version, explicit progress, permission guidance, retry and foreground confirmation. | Its Worker, resumable transfer coordinator, Play distribution and managed-device installer serve requirements this app does not have. |
| GVM LED | `gvm-led/src/mobile/android/app/.../feature/settings/SettingsScreen.kt`, `SettingsUiState.kt` and `update/android/InstallLauncher.kt`. Scrollable settings, version and updates together, explicit permission and retry actions. | Retain Star Sling's two primary button labels and release contract for consistency with the sibling game. |

## Placement

`A` = `src/android/app/src/main/kotlin/com/dirtyredz/astromath/`  
`T` = `src/android/app/src/test/kotlin/com/dirtyredz/astromath/`

| Path | Responsibility |
|---|---|
| `A/MathApp.kt` | Compose the settings host inside the existing safe portrait viewport. Delegate Back handling to the host. Preserve the existing lifecycle gate. |
| `A/cockpit/PauseScreen.kt` | Extract `Pause` and its remaining `Control` helper from `MathApp.kt`. After F these controls belong exclusively to Pause. |
| `A/hub/ShipHub.kt` | Reserve header space for the gear and suspend Tempo animation while covered. |
| `A/settings/SettingsHost.kt` | Shared accessible gear, exclusive page presentation, focus management, Back and return to the originating menu. |
| `A/settings/SettingsRoute.kt` | Small settings navigation state and eligibility rules, separate from the gameplay screen. |
| `A/settings/SettingsScreen.kt` | Scrollable device settings and installed-version panel using existing game colours and shared switches. |
| `A/settings/UpdatePanel.kt` | Render update status and actions. Launch Android intents only from the visible page. |
| `A/updates/UpdateController.kt` | Single-flight check/download state, selected release, cancellation, retry and handoff state. Keep network work outside Compose rendering. |
| `A/updates/ReleaseUpdater.kt` | Adapt Star Sling's release discovery, candidate selection, bounded download and checksum verification. |
| `A/updates/GitHubTransport.kt` | Extract the sibling's HTTP request, redirect, timeout and streaming limits into the transport used by discovery and download. |
| `A/updates/PackageInspector.kt` | Installed and archive metadata, forward-version enforcement and active signer verification. |
| `A/updates/UpdateInstaller.kt` | Package-specific source permission and verified APK installer intents. |
| `src/android/app/build.gradle.kts` | Enable BuildConfig and derive the validated signer pin from `src/android/releases/signing-certificate.json`, following Star Sling. |
| `src/android/app/src/main/AndroidManifest.xml` | Internet and install-request permission, HTTPS-only traffic and restricted update FileProvider. |
| `src/android/app/src/main/res/xml/update_paths.xml` | Expose only the private `cache/updates/` directory. |
| `src/android/app/{version.properties,packaging.test.mjs}` | Advance the release version and floor after F. Guard the update packaging contract. |
| `T/settings/SettingsRouteTest.kt`, `T/updates/{ReleaseUpdater,GitHubTransport,PackageInspector,UpdateController,UpdateInstaller}Test.kt` | JVM and Robolectric coverage mirroring the new responsibilities. |
| `docs/mockups/exports/settings/` | Phone, compact phone and portrait-board review sheets and their source. |
| `STRUCTURE.md`, `README.md`, `docs/{ARCHITECTURE,FEATURES,DECISIONS,GOTCHAS}.md` | Document the new layout, interaction and release constraints. |

Reuse `players/CadetSwitches.kt`, `players/Cadet.kt`, `GameViewModel.configure` and `GameDatabase.configure` in place. Preserve Locker's installed-version lookup and its packaging assertion. Settings can display BuildConfig's name and code as Star Sling does.

**Tradeoff.** The new feature gets dedicated `settings/` and `updates/` homes while the existing device preference types remain under `players/`. This respects the approved S2 deferral of generic shared-settings extraction. Splitting the sibling updater's transport from release policy makes its network restrictions independently testable.

## Sequence

### S1 — essential — Settings entry and page

1. Start from merged console F, `work/dk-752c267f/sfconsole` inspected at `57313e6`. F reserves `0.1.9`, code `10`, and changes the cockpit, `GameViewModel`, tests, packaging floor and living docs. Reconcile against the actual merged revision before implementation. The updater has no dependency on F's renderer.
2. Prepare phone, compact and board mockups showing the hub gear, Settings, available update and permission guidance. Follow the existing visual review convention. The old `settings()` mockup in `docs/mockups/gallery/screens.mjs` depicts Pause and supplies no approved standalone Settings design.
3. Extract Pause and its control helper. Preserve its existing Sound, Motion, Resume and Leave patrol behaviour. F's `CockpitScreen` owns its own geometry-based controls.
4. Adapt Star Sling's `SettingsHost` and route. Offer a gear on Hub, Locker, pilot picker, Device bests, Results and Pause. Keep it away from active flight, editing, customization, loading, saving and failures. Use a minimum 48 dp target with the accessible name “Settings”. Reserve the hub title's space explicitly.
5. Keep the originating screen composed but unplaced while Settings is visible, following Star Sling. Suppress covered focus, semantics, input and hub animation. Preserve scroll positions. Both Back controls close Settings first. Returning to Pause must leave the patrol paused.
6. Show **Settings**, **For everyone on this device**, Sound, Motion, **Math Hyperdrive**, installed version name and code, and Back. Use existing `CadetSwitches(vm.settings, vm::configure)`. Preserve Locker and Pause shortcuts. Use a scrollable column so status messages and enlarged text cannot collide with controls.

**Slice check.** Navigate from every eligible screen and back. Change both settings, switch pilots and relaunch. Confirm the same values everywhere and unchanged one-tap Play.

### S2 — essential — Discover and verify a release

1. Enable BuildConfig and load the lowercase 64-hex certificate fingerprint from the committed public signing record. Missing or malformed pins fail the build. Preserve API 28 and both application IDs.
2. Adapt Star Sling's manual, unauthenticated [latest published release lookup](https://docs.github.com/en/rest/releases/releases#get-the-latest-release) against `https://api.github.com/repos/dirtyredz/astro-math/releases/latest`. No startup request, polling, account or token.
3. Accept stable `vX.Y.Z` tags only. Compare numeric components against the installed version name. Require exact `math-hyperdrive.apk` and `SHA256SUMS` browser download URLs under the selected tag in this repository. Freeze that candidate for installation.
4. Port Star Sling's HTTPS transport. Allow only `api.github.com`, `github.com`, `release-assets.githubusercontent.com` and `objects.githubusercontent.com`, with default HTTPS port or 443 and no user information. Validate every redirect. Keep six requests maximum, 10-second connect and 15-second read timeouts, 64 KiB text limits and a 150,000,000-byte streamed APK limit. Use cancellable IO work.
5. Download to a unique private cache file. Match the publisher's SHA-256 line with two spaces before `math-hyperdrive.apk`. Delete failed and cancelled downloads. Clean stale update files after 24 hours.
6. Inspect the installed package and downloaded archive. Both must be `com.dirtyredz.astromath.debug`, both must have the single active pinned signer, the archive version name must match the chosen tag, and its long version code must strictly increase. Use the [active APK signing certificates](https://developer.android.com/reference/android/content/pm/SigningInfo#getApkContentsSigners()) and reject the public predecessor as an active signer.
7. Gate update operations on the actual build type. `.debug` is the permanent release application ID. `.dev` builds show their installed version and explain that updates require a signed release.

**Slice check.** Exercise discovery and verification rules through deterministic tests. Confirm the existing publisher already supplies both required assets and marks the signed release latest. Leave the release workflow and publisher unchanged.

### S3 — essential — Update buttons and Android handoff

1. Add the permissions and restricted, non-exported, grantable `${applicationId}.updates` FileProvider used by Star Sling. Grant temporary read access only to the verified APK using the [FileProvider contract](https://developer.android.com/reference/androidx/core/content/FileProvider).
2. Connect `SettingsScreen` to `UpdatePanel` and its controller. Use these observable states.

| State | Visible action or feedback |
|---|---|
| Idle | Check for updates |
| Checking | Checking for updates… |
| Current | You're up to date. Check again remains available. |
| Newer release | Show the version and Install update. |
| Paused patrol | Allow checking. Disable installation and explain that the patrol must finish or be left first. |
| Permission required | Explain how to allow installs from Math Hyperdrive and return to Install update. |
| Downloading | Downloading and verifying… |
| Installer opened | Follow Android's instructions to finish. |
| Unavailable or failed | Explain whether checking, downloading or verification failed. Offer a safe retry. |

3. Disable duplicate actions during work. Preserve the candidate across the permission round trip. Check [`canRequestPackageInstalls()`](https://developer.android.com/reference/android/content/pm/PackageManager#canRequestPackageInstalls()) before downloading. Open `ACTION_MANAGE_UNKNOWN_APP_SOURCES` for this package when needed. Require another explicit Install tap on return.
4. Recheck eligibility immediately before launching `ACTION_VIEW` with APK MIME type and content URI. Only a resumed Settings page may launch Android's installer. Leaving Settings cancels outstanding work and prevents late launches. Handle denied permissions, unavailable system activities and cancelled installation without losing the game session or claiming success.
5. On reopening the app, display its actual installed version. A fresh check confirms whether the update landed.

**Slice check.** Verify offline play, permission denial, retry and cancellation. No installation is initiated from active gameplay or a pending save.

### S4 — essential — Signed rollout and real upgrade

1. Advance beyond both merged F and the highest published version. Assuming F ships as planned, the first updater release is `0.1.10`, code `11`, with packaging floor `> 10`.
2. Complete the implementation gates and review. Use the established reviewed-main tag workflow and self-hosted `astro-math-ci` runner. Skippy invokes `sign_android_release_profile` with `profile=astro-math`, the tag and successful numeric run ID. Follow the completed signing plan and the v0.1.4 handoff's signing recipe.
3. Verify the downloaded APK, SHA256SUMS, active certificate and API-28 rotation lineage. Install this first updater-bearing release through the existing manual distribution route over the previous signed app.
4. Publish the next authorized higher signed release through the same process. Assuming consecutive versions, this is `0.1.11`, code `12`. Use the first release's Settings page to discover and install it.

**Release dependency.** The first updater-bearing release alone cannot prove the owner's complete ask. Keep the real upgrade acceptance open until a newer published signed release exists. A draft, debug APK, local server or simulated version cannot close it.

### S5 — optional — Additional transfer feedback

Show percentage progress when a trustworthy content length is available. Retain indeterminate progress otherwise. The existing bounded download and verification rules remain identical.

## Tests

| Test | Required coverage |
|---|---|
| `SettingsRouteTest.kt` | Eligible menus, prohibited states, Back precedence, return to the originating screen, paused installation prohibition and unchanged patrol state. |
| `ReleaseUpdaterTest.kt` | Numeric ordering including `0.1.10` versus `0.1.9`, malformed and legacy tags, draft/prerelease rejection, missing or mismatched assets, checksum format and mismatch. |
| `GitHubTransportTest.kt` | Trusted HTTPS redirects, deceptive hosts, ports, credentials, excessive redirects, timeouts, empty and oversized streams, cancellation and partial-file cleanup. |
| `PackageInspectorTest.kt` | Correct permanent ID and forward update, wrong ID, `.dev`, same/lower code, tag mismatch, missing/multiple/untrusted signers, predecessor-only rejection and valid active signer with rotation history. |
| `UpdateControllerTest.kt` | Current, available, unavailable, failed and retry states. Duplicate taps, permission return, cancellation, backgrounding, install eligibility changes and stale-result suppression. |
| `UpdateInstallerTest.kt` | Robolectric checks for package-specific permission intent, provider authority, APK MIME type, temporary read grant, restricted cache path and missing activity handling. |
| `packaging.test.mjs` | Published version floor, unchanged IDs and minimum SDK, retained Locker version display, BuildConfig pin source, permissions and restricted provider configuration. |

Retain the existing `GameViewModelTest`, `CadetPreferencesTest` and `GameDatabaseTest` coverage. Use deterministic fixtures for failure-path unit tests. Installed-app acceptance uses real released artifacts and actual play.

## Verification

**Fast gate** — from the repository root with Node 22, in documented order.

1. `npm ci`
2. `npm run lint`
3. `npm run format:check`
4. `npm run check:unused`
5. `npm test`
6. `dk check`

**Android gate** — ANU only, during implementation.

1. Submit `anu_sync`, await success through `anu_job` and confirm the revision.
2. Submit `fastCheck` through `anu_run`, await completion and inspect Kotlin compilation, Android lint and JVM/Robolectric reports.
3. Submit `androidDebug` serially, await completion and verify the APK revision and hash.

Run no local Gradle, emulator or windowed tests on Valhalla.

**Visible checks**

- Inspect the 412 × 915 phone, 360 × 800 compact phone and 1080 × 1920 portrait-board layouts. Check header spacing, text wrapping, scrolling, accessible labels and unobstructed Play.
- Confirm correct Sound and Motion behaviour in Settings, Locker and Pause, including F's moving scenery and reduced-motion presentation.
- Pause during a live question, open Settings, return and resume. Confirm the clock did not advance while paused.
- Confirm no update traffic during ordinary offline play. Verify failed checks leave the app usable.
- Verify signed artifacts with SHA256SUMS, `apksigner verify --print-certs --min-sdk-version 28` and `apksigner lineage` using the existing release procedure.

Planning was read-only. No builds, tests, ANU jobs or emulator sessions ran.

## Validation

The independent `validator` under `agents/validator.md` owns measurement. The orchestrator records the baseline before developer dispatch against the merged post-F main revision.

- **Claim:** A parent can open Settings on the installed app, discover a newer published release and complete an in-place update while retaining local game data.
- **Metric:** Binary pass/fail for Settings discovery, correct newer-release identification, completed package upgrade and preservation of the selected pilot, grade, personal best, Sound and Motion. Record installed version name and code before and after.
- **Method:** Use the same dedicated Android 9+ test phone or approved Android test device for both observations. Record the installed package identity and version with `adb shell dumpsys package com.dirtyredz.astromath.debug`. Create two pilots through the app, complete a real patrol, record its best, select a pilot and disable Motion. Capture the hub, Locker and Pause. On the pre-change post-F build, attempt to reach Settings and perform the update. Repeat on the first signed updater-bearing release after the next release is publicly available. Tap Settings → Check for updates → Install update, complete Android's source permission and confirmation flow, reopen, inspect the installed package again and compare the recorded pilot data and preferences. Check again for the current-version message. Retain full SHAs, published asset hashes, screen recording and package evidence. An authorized device operator performs installation where required by the validator's operating restrictions. The validator independently evaluates the evidence.
- **Runs:** One deterministic run per revision. Preserve the pre-change observation and repeat the same acceptance steps on the signed candidate.
- **Target:** Settings reachable in one tap from the hub, correct published newer version offered, Android-confirmed upgrade completed under the same application ID, all recorded data retained and the subsequent check reports current. All conditions must pass.
- **Baseline:** pending

If the second release or authorized installed-device evidence is unavailable, report the upgrade result as INCONCLUSIVE. Keep the signed upgrade check outstanding independently of the pre-release UI and build gates.

## Docs

| File | Update |
|---|---|
| `STRUCTURE.md` | Register `settings/`, `updates/`, extracted Pause and corresponding test homes. |
| `docs/ARCHITECTURE.md` | Describe independent settings navigation, manual HTTPS update discovery, verification and Android handoff. Preserve F's gameplay lifecycle documentation. |
| `docs/FEATURES.md` | Document Settings entry, shared preferences, installed version and Check/Install flow. Retain Locker and Pause shortcuts. |
| `docs/DECISIONS.md` | Record the Star Sling distribution pattern, explicit user confirmation, active signer requirement and paused-install restriction. Clarify the superseded provisional package decision. |
| `docs/GOTCHAS.md` | Explain `.debug` release identity, `.dev` exclusion, public predecessor risk, permission return and the two-release acceptance requirement. |
| `README.md` | Explain the first manual upgrade into an updater-capable version, subsequent in-app updates and the existing verified manual fallback. |

The historical signing plan's original hosted-runner instructions are superseded by its completed status and chosen scope. The v0.1.9 handoff also predates the inspected F branch tip. Use the merged tree and current published version inventory for implementation.

## Open questions / assumptions

- **Release timing.** Assume F lands first as instructed. Reserve actual version numbers only after checking merged main and published releases. Skippy retains signing and publication authority. A dedicated second verification release requires the usual release authorization.
- **Settings scope.** Assume the existing Sound and Motion preferences are the complete initial settings set. Preserve the approved shortcuts and device-wide semantics.
- **Installation safety.** Assume manual, Android-confirmed sideloading on ordinary family devices. A paused patrol may check for updates but must finish or be left before installation.
- **Visual review.** Use the established phone and portrait-board review convention. The historical Pause mockup does not establish a standalone Settings design.
- **Docket access.** `dk show --json` and filtered `dk list --json` returned `DOCKET_NOT_A_REPO` in the planning sandbox despite successful Git worktree discovery. The tracked ticket body supplied the acceptance wording. No Docket items were changed.

**Out of scope:** automatic or background checks, startup prompts, silent installation, Play distribution, Family HQ managed-device integration, resumable downloads, new release manifests or backend services, account settings, parental PINs, music, Bigger numbers, Aim help, gameplay changes, ranks, database migrations and signing-key changes.