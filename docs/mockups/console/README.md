# Math Hyperdrive console studies

## Round 4 · Aurora and Solstice

[Compare phone and board layouts](../exports/console/round4/index.html), then scroll through both designs. The left tower shows shields. The right tower shows a four-digit score and a two-digit level. The raised center screen holds the question.

Run `node docs/mockups/console/export.mjs --round4` from the repository root with Node 22 and local Chrome or Edge. The exporter reuses the current and round 3 F images. Keep the six new PNGs beside `../exports/console/round4/index.html` for offline review.

## D and E · Wraparound cockpits

[Review all six images](../exports/console/redo.html) or compare [phones](../exports/console/phone-redo.png) and [portrait boards](../exports/console/board-redo.png).

The reference frames the view with a roof rail and side posts. Its raised instrument towers flank a central display, with rows of lamps and angled wings coming forward on each side. These studies use that spatial arrangement in the lower 40% of a portrait frame. The canopy clears the existing flight-long asteroids, which carry all three answers. The left wing shows radar and the right shows attitude. Both towers repeat the same shield count, with two of three banks lit. The reference artwork, controls and separate bottom strip are omitted.

| Direction | Renders | Jetpack Compose approach |
| --- | --- | --- |
| D · Titanium | [Phone](../exports/console/phone-d.png) · [Board](../exports/console/board-d.png) | Cache the angular frame, brushed plates and vent slots with drawWithCache. Use mirrored Canvas paths and edge gradients for the projecting wings. Draw the amber question and lower counters in separate beveled wells, then illuminate the shield segments from one count. |
| E · Eclipse | [Phone](../exports/console/phone-e.png) · [Board](../exports/console/board-e.png) | Extend the tower side faces and draw the receding louvers behind the glass. Clip cyan light, score, level and prompt to one inset rounded rectangle. Add a translucent diagonal reflection. Transform the two wing instruments independently and keep prompt text at its natural aspect ratio. |

Run `node docs/mockups/console/export.mjs --redo` with the setup below. This checks the script-free review page's image list, renders D and E, and leaves the first round intact.

## A through C · First round

Compare [phone at 412 × 915](../exports/console/phone-comparison.png) or [portrait board at 1080 × 1920](../exports/console/board-comparison.png). All six use the signed answers from the existing flight-long scene. The pilot is on question five with two shields left. The clock and pause switch sit on the overhead rail.

| Direction | Static SVG previews | Jetpack Compose approach |
| --- | --- | --- |
| A · Avionics | [Phone](../exports/console/phone-a.html) · [Board](../exports/console/board-a.html) | Draw concentric metal rings and graduated ticks on Canvas. Rotate the needle to each shield count. Light individual line segments for the counters. |
| B · Panoramic | [Phone](../exports/console/phone-b.html) · [Board](../exports/console/board-b.html) | Clip a blue gradient and translucent reflections to one sloping glass path. Lay out live text and shield paths across it. This gives the widest prompt area and largest shield marks. |
| C · Salvage | [Phone](../exports/console/phone-c.html) · [Board](../exports/console/board-c.html) | Tile a small original grain texture over painted plates. Cache scratches and scan lines with drawWithCache. Light two amber lenses with radial brushes and cross out the failed one. The narrower tube leaves less room for long text. |

Elite Dangerous informed the sightline to the instruments, Star Citizen the inset glass and cast shadows, and Alien: Isolation the wear around service panels. The artwork is original. Only the project's own asteroid layer and its ore gradient carry over from flight.mjs.

Run `node docs/mockups/console/export.mjs` from the repository root with Node 22 and local Chrome or Edge on Windows. The headless exporter checks text bounds and PNG dimensions. It writes to `../exports/console/`. If flight.mjs changes its SVG grouping, check the incoming layer selection in panels.mjs.
