# Math Hyperdrive 0.1.19 · Android UI diagnosis

## 1. Symptoms

**A · dk-849c03bc — both top station buttons are vertically compressed.** The signed v0.1.18 release reproduced the report in board mode at 1080×1920. It also reproduced on ordinary launch at the same size. At 160 dpi the two titles were about half their normal height. The entire artwork changed shape, including the moon.

| Launch and display at 160 dpi | Button px | Planet Catch ink px | Moon Hop ink px | Moon interior px |
|---|---:|---:|---:|---:|
| [Board 1080×1920](captures/board-160.png) | 442×127 | 290×18 | 241×22 | 85×43 |
| [Ordinary 1080×1920](captures/phone-160.png) | 461×132 | 303×18 | 252×23 | 88×45 |
| [Board, taller display, same hub width](captures/matched-160.png) | 442×249 | 290×34 | 241×42 | 85×84 |
| [Board restored to 1080×1920](captures/repeat-160.png) | 442×127 | 290×18 | 241×22 | 85×43 |

All ten 1080×1920 launches at 120, 160, 240, 320 and 420 dpi showed distortion. At 120–320 dpi the ratio of vertical to horizontal drawing scale was 0.508–0.512 after rounding. At 420 dpi it was 0.683 on board and 0.609 on ordinary launch. An [824×1830 phone at 320 dpi](captures/tall-320.png) measured 0.966. See [all measurements](measure.csv).

**B · dk-3841015b — the release reports zero selected lanes after steering.** UIAutomator on Android 16 showed 0/6 correct post-tap selections in the signed release and 6/6 in the branch debug APK on board, across Motion on and off. The branch also passed 3/3 on ordinary phone launch after disabling Motion. All 15 Fly through labels matched the chosen number. The stock branch Robolectric test failed on the first tap equivalent despite correct Compose state.

| Left-to-right flags after each action | Start | Right | Left | Middle |
|---|---|---|---|---|
| Release selected | 000 | 000 | 000 | 000 |
| Release checked | 000 | 001 | 100 | 010 |
| Branch selected | 000 | 001 | 100 | 010 |
| Branch checked | 000 | 000 | 000 | 000 |

See [all lane readings](lanes.csv), [release right](captures/release-2.xml) and [branch right](captures/branch-2.xml).

## 2. Root causes

Kotlin paths start at `src/android/app/src/{main,test}/kotlin/com/dirtyredz/astromath/`. The [numbered source](source-lines.txt) and [branch diff](branch.diff) preserve the relevant revisions.

### A · The drawing height stays at 102 when the button shrinks

**High confidence.** `MathApp.kt:42–48,55–61` applies safe padding and caps the route width at 9/16 of the available height. `board/BoardChrome.kt:20–29` reserves a footer. At 160 dpi the remaining board hub was 1007×1790 px, equivalent to 732.35 units at design width 412. Both launch modes reach nearly the same aspect ratio at this resolution.

`hub/ShipHub.kt:21–30` places the compact deck at height − 365, reserves 76 units for the second row and sizes the first row at 45% of the remainder above 176, subject to the touch minimum and 102-unit cap. This gives 51.91 units on the board. `players/PilotSheet.kt:30–33` converts this to 127 px. Yet `ShipHub.kt:70–91` gives both illustrations a fixed 181×102 drawing space. `cockpit/SpaceArt.kt:26–34,118–126` scales the entire native canvas independently on both axes before drawing the text. The resulting factors are 442/181 = 2.442 and 127/102 = 1.245. Their ratio is 0.510.

Three controls separate this from a font or footer problem. The circular icon flattened with the type. Ordinary launch removed the footer and preserved the distortion. Holding hub width, APK, board extra and density fixed while increasing height restored the circle and title heights, then reversing the size reproduced the original measurements. The second row at `ShipHub.kt:92–106` kept its 442×186 bounds and Reactor Repair's 316×41 lettering. At 420 dpi the 58 dp floor increased both top buttons to 152 px, reducing the distortion.

### B · Android role mapping and a separate empty-node test failure

**High confidence in both mechanisms.** [Gradle dependency insight](build.log) resolved `androidx.compose.ui:ui-android:1.10.6`. In the [exact source JAR](ui-android-1.10.6-sources.jar), `androidMain/androidx/compose/ui/platform/AndroidComposeViewAccessibilityDelegateCompat.android.kt:604–609,693–701,3375–3387` maps Selected to `isSelected` for Tab and to `isChecked` with checkability for other roles. Lines 785–796 omit the redundant click action on a selected tab. This matches the device XML, including the change from Button to View class and the selected node's clickable=false.

The release's `bonus/RushScreen.kt:34–41` sets Selected from `RushController.selectedLane` and assigns Button. The branch at `20cbd08` assigns Tab and nests the lane targets under a selectable group at lines 35–69. The [four native role/group controls](control.xml) varied the role and group independently. Both Tab cases reported selected and both Button cases reported checked. Grouping supplied collection structure. The chosen lane already tracked changes with Motion off in `RushController.kt:23–26,45–49,65–66`. Board target bounds matched between APKs.

The [stock branch test](stock.kt) passed its Compose assertion and failed the Android assertion at line 61. In [the graphics probe](probe.xml), the default and explicit legacy modes both returned false for setting a nonempty Region and intersecting it with a contained rectangle. Compose had a placed 192×64 row and the rightmost tab had bounds (128,0)–(192,64). Android returned a host with zero children and lane objects with null description, null class, empty bounds and false flags.

The source connects those observations. `androidMain/androidx/compose/ui/semantics/SemanticsRegion.android.kt:24–44` delegates to Region. `commonMain/androidx/compose/ui/semantics/SemanticsOwner.kt:157–207,226–239` only descends through a successful intersection, retaining a root fallback. The delegate at lines 344–356, 502–535 and 550–555 looks up the virtual ID in that pruned map. With AccessibilityManager disabled, missing IDs receive empty node info. A non-null check alone accepts it. Native graphics restored both Region operations, host child count 1, populated lane nodes and correct selection through all three changes. AccessibilityManager stayed disabled and the same snapshot/looper sequence ran throughout. The branch's emulator result independently confirms the tab mapping.

## 3. What ran

- Diagnosis account Lorelei, 28 December 2026. Supplied detached worktree `diag0119` at `276a2dd`. `git rev-parse` returned Android tree `a0e5de400d44bdea677cb3feeb8c4f88bb2da55c` for HEAD, reported source `4e4054a` and tag `v0.1.18` at `1e551d8`. Downloaded the signed release with `gh release download v0.1.18 -p math-hyperdrive.apk` and verified its release digest.
- On Folkvangr only, extracted `git archive` of `20cbd08` into a disposable validator job. Gradle `:app:dependencyInsight --dependency androidx.compose.ui:ui-android --configuration debugRuntimeClasspath :app:assembleDebug` succeeded in 75 seconds. Ran `:app:testDebugUnitTest --tests com.dirtyredz.astromath.bonus.RushSemanticsTest` in three passes. Stock failed 1/1, the temporary graphics probe failed 2/3 with native passing, and the role/group control passed 4/4. Only the archived test fixture was instrumented.
- Ran one BelowNormal emulator with a locked port, `-gpu host`, API 36, serial `emulator-5554`. Launched with `am start -W -S`, using `--ez <package>.extra.BOARD_MODE true` only for board. Collected 49 PNG/XML pairs with `screencap` and `uiautomator dump`. Ran the lane sequence by tapping Comet Rush, Start flight, right, left, middle. Repeated with Motion off through Pause. See [exact commands](captures/commands.log), [capture inventory](hashes.csv), [environment](avd.log) and [separate evidence packet](evidence.md).
- Stopped the emulator, verified its processes exited and [removed the remote job](cleanup.log). Released both claims and returned both items to todo. The supplied worktree remains clean for the lead. No main edits, commits, pushes or release operations.

## 4. Draft fix specs

These are proposals for the developer after the lead's challenge. [Diagnosis](diagnosis.md) and [evidence packet](evidence.md) are separate. No UPHELD challenge report was supplied or produced in this stage. Record its path before advancing either spec. A REFUTED result returns to diagnosis. An UNPROVEN result calls for the missing measurement.

### A · dk-849c03bc

**Goal.** Preserve the 181-unit top button widths, existing touch rectangles, labels and artwork. Keep glyphs and circles proportional through the compact and tall hub layouts.

**Placement.** Keep one shared top-row drawing helper private to `hub/ShipHub.kt`, with small icon drawing functions if needed. Keep the surrounding layout and each station's semantics and action where they are. Use the existing `Illustration`, `Art.group` and `Art.label`. Leave the shared canvas, route sizing, footer and other buttons alone. The defect is local to the dimensions supplied by these two callers.

**Sequence and tests**

1. **Record the failing measurement first.** On the release at 160 dpi and hub width 1007 px, compare the two titles and moon against [the tall control](captures/matched-160.png). The compact moon's minor/major ratio is 43/85 = 0.506. Both title ink heights are under 55% of the tall control at the same width. Add native graphics coverage in `src/test/…/hub/ShipHubTest.kt` using the existing DashboardTest bitmap pattern. Exercise production drawing with the actual compact and full sizes, including the outer canvas scaling. A test of the icon in isolation would miss this defect.
2. Pass the actual `hatchHeight` as the design height for both 181-wide canvases. Size the frame to that height with its existing inset. Keep `hatchTop`, the touch floor and row spacing. Simply changing the scale would leave the old 81-unit title center outside a 52-unit panel.
3. Reflow the contents inside the frame. A proposed compact arrangement below 92 design units puts the icon centered at x≈26, y=H/2 in a box up to 36 units square, scaling both axes together. Allocate x=49…173 to the caption and title. Start their centers at H/2−11 and H/2+9, keep sizes 13 and 19, and use the existing uniform text fit to that width. Check both strings with the actual typeface. At larger heights retain the vertical stack, moving centers in proportion to H/102 and scaling only the icon uniformly. At H=102 the original positions and dimensions should be exact. Use one drawing path per icon across both arrangements.
4. Test both sides of the chosen threshold, the minimum measured height near 52, the high-density touch floor near 70, the 824×1830 phone case and H=102. Assert both labels, captions and icons fit within the frame without collisions. Keep the full clickable area and descriptions. The tradeoff is a change to the compact artwork arrangement that preserves readable type and the pilot space above it.

**Verification.** Repeat the signed baseline's five density pairs and the same-width height reversal on the candidate. Measure the new icon and text regions separately because [the original script](measure.ps1) assumes a vertical stack. Use actual drawing-space dimensions for the scale calculation. A short outer button is still expected. Require vertical/horizontal drawing scale within 1% of 1 and the moon interior's minor/major ratio at least 0.95. For both titles, keep the width/height ratio within 10% of the tall reference and at least 90% of its ink height at the same hub width (at least 31 and 38 px respectively at 160 dpi). Require unchanged touch bounds within 1 px rounding, normal taps into both stations, no footer overlap and unchanged lower-row layout. Preserve the tall control's stack.

**Docs.** Add the two 160 dpi reference sizes and verified compact behavior to the existing board-mode validation notes. Record the post-fix screenshots and measurements with dk-849c03bc when available. No new architecture document is needed.

### B · dk-3841015b

**Goal.** Expose exactly one selected Android lane after steering and none before selection. Keep the same state, lane geometry, gesture handling and confirmation action.

**Placement.** Use `bonus/RushScreen.kt`'s existing `laneChoice` and `Rail` and the mirrored `bonus/RushSemanticsTest.kt`. Reuse the device-tested branch shape in `20cbd08`. No controller, engine, dependency or custom accessibility delegate work is indicated.

**Sequence and tests**

1. **Reproduce with a populated node first.** Run the branch's provider test with SDK 35 and `@GraphicsMode(GraphicsMode.Mode.NATIVE)` against the current Button implementation. Require three distinct IDs with expected Choose descriptions, a class and nonempty screen bounds before reading flags. Keep the original semantics assertion, no-animation setup and three changes. The right lane must fail the desired selected assertion on release behavior even though its checked flag is true. Preserve the existing fast derived-state regression test alongside this provider test. The two levels detect different failures.
2. Adopt the existing branch's Tab role on each selectable lane. Keep `selected = index == controller.selectedLane`, the number description, token-guarded semantic click and drag handling. Keep the branch's single selectable group for the one-of-three collection metadata. Its children use rail-relative coordinates, subtracting the parent's 20-unit x offset and using local y=0. The role controls the flag. Grouping has a separate collection purpose and requires that coordinate adjustment.
3. Assert selected vectors 000 → 001 → 100 → 010, checked 000 throughout, and matching Fly through feedback on the live app. Include a change via the unselected node's accessibility click action as well as direct steering in test coverage. Verify a fresh ring clears selection, pause removes active lane actions, and the two other lanes remain actionable. A selected Tab loses its redundant click action and may be announced as a tab. Keep the separate Fly through button available. No extra overlay nodes or duplicate state.

**Verification.** On Folkvangr compare baseline and candidate with three changes each, Motion on and off, on board and ordinary phone. Sort the three Choose nodes by x and compare to the intended index, independent of generated numbers. Board success must rise from 0/6 to 6/6 post-tap selected vectors. Require 0 stray checked lanes and the correct action label after every change. Verify the initial 000 state, unchanged rail bounds within 1 px and a drag across the rail. Confirm the native provider test passes, including the nonempty-node checks. Check TalkBack wording and ability to switch lanes separately from the XML.

**Docs.** Record the Compose 1.10.6 role behavior and Robolectric 4.16.1 empty-node trap in `docs/GOTCHAS.md` with the native test reference. Attach the installed before/after dump paths to dk-3841015b during verification.

## 5. Open questions and assumptions

- The original validator's density and exact binary were unavailable. Shared Android tree identity, the signed release and five density pairs establish the reported symptom. Physical wall-board readability and reach remain unmeasured.
- The compact icon-left arrangement, 92-unit breakpoint and image tolerances are proposed design and acceptance choices. They have not been implemented or visually approved.
- The lane requirement prioritizes Android's selected flag. The branch exposes a tab role and removes the selected lane's redundant click action. Actual TalkBack speech and owner acceptance of the tab wording remain open.
- No production fix, acceptance comparison of a new candidate, review or independent challenge was performed.
