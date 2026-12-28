# Math Hyperdrive on Family HQ

| Field | Contract |
| --- | --- |
| Tile | Math Hyperdrive · proposed 🚀 · `math-hyperdrive` |
| Release component | `com.dirtyredz.astromath.debug/com.dirtyredz.astromath.MainActivity` |
| Boolean extra | `com.dirtyredz.astromath.debug.extra.BOARD_MODE=true` |
| Development | Package `com.dirtyredz.astromath.dev`, same activity class, Boolean `com.dirtyredz.astromath.dev.extra.BOARD_MODE=true` |
| Release target | `dirtyredz/math-hyperdrive` · `v0.1.18` (19) · `math-hyperdrive.apk` and `SHA256SUMS` |
| Signer SHA-256 | `656fc72a0d5e15276c514fb986519ce691ee3d64aa2c2bc23ff6365a3a45e0e9` |
| Return | Back to Family HQ, Android Back or 180 seconds idle finishes the activity |

The MVP shorthand `<applicationId>/.MainActivity` resolves incorrectly. The release
package keeps `.debug` while the activity class uses the unsuffixed Kotlin namespace.

## Family HQ requirements

- Add package visibility, append the tile to Profiles and include the release package in
  controlled lock task packages. Preserve unrelated entries and restore the maintenance allowlist.
- Use the shared Star Sling play gate from the resumed activity. Refresh managed lock state
  and verify lock task permission. Launch explicitly in the same task without clearing it.
  Report missing installation, busy, unlocked, policy and launch failures and release the gate on failure.
- Suspend the Profiles countdown during play. On return release the gate and refresh idle state.
- Install through authorized maintenance outside play. Coordinate updates through the same gate
  with a separate package and signer check. The game hides its installer on the board.
- Test tile order, intent, gate exclusion, policy readback and restoration. On the locked
  1080 × 1920 wall board check one-handed reach across five stations, awake screen and all three exits.
  Reopen after each and compare completed scores, rank and shop balance. Check unfinished play
  earns nothing and idle return takes 180–185 seconds after touch or typing. Record results on dk-44b2f64f.
