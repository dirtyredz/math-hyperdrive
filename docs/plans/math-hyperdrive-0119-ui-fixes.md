# 0.1.19: stretched station buttons and Comet Rush lane selection

Owner asks (verbatim, 12-28): "starting at 3 AM i want you to start getting more work done, we have plenty of backlog to work through".

Tickets: dk-849c03bc, dk-3841015b. Diagnosis and fix specs: math-hyperdrive-0119-ui-diagnosis.md (both diagnoses UPHELD by an independent challenge).

## Chosen scope
- Keep: section 4A of the diagnosis (top station buttons draw at their real height, compact reflow) with its tests.
- Keep: section 4B (Role.Tab in a selectable group, native-graphics provider test) with its tests.
- Keep: version 0.1.19 and the matching doc updates.
- Cut: TalkBack wording check and physical wall-board readability (family checks).

## Validation
Independent before/after on a Folkvangr emulator (-gpu host): before is the signed v0.1.18 APK, after is the candidate debug APK.
- A (dk-849c03bc), board and ordinary launch at 1080x1920, at 120, 160, 240, 320 and 420 dpi, measured from screenshots: the Moon Hop moon interior minor/major ratio is at least 0.95 (before: about 0.51 at 160 dpi). At 160 dpi, board, both titles have at least 31 px ink height and a width/height ratio within 10% of the same title on the tall control at the same hub width (before: 18 and 22 px). Both buttons keep their touch bounds within 1 px, open their station on tap, do not overlap the footer, and the lower row is unchanged.
- B (dk-3841015b), Comet Rush from uiautomator dumps: initially no lane is selected; after each of three lane changes exactly the chosen lane has selected=true and no lane has checked=true; Motion on and off, board and ordinary launch (before: 0 of 6 on board). The Fly through label matches the chosen number.
- B, rail drag (from diagnosis section 4B, added to the compare after sign-off round 1): on board at 1080x1920, a continuous drag along the rail that starts on one lane and ends on another moves the choice to the end lane on both APKs; the Fly through label matches it, and on the candidate exactly that lane reports selected=true.
