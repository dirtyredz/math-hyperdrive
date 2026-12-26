# Math Hyperdrive console studies

Compare [phone at 412 × 915](phone-comparison.png) or [portrait board at 1080 × 1920](board-comparison.png). All six use the signed answers from the existing flight-long scene. The pilot is on question five with two shields left. The clock and pause switch sit on the overhead rail.

| Direction | Static SVG previews | Jetpack Compose approach |
| --- | --- | --- |
| A · Avionics | [Phone](phone-a.html) · [Board](board-a.html) | Draw concentric metal rings and graduated ticks on Canvas. Rotate the needle to each shield count. Light individual line segments for the counters. |
| B · Panoramic | [Phone](phone-b.html) · [Board](board-b.html) | Clip a blue gradient and translucent reflections to one sloping glass path. Lay out live text and shield paths across it. This gives the widest prompt area and largest shield marks. |
| C · Salvage | [Phone](phone-c.html) · [Board](board-c.html) | Tile a small original grain texture over painted plates. Cache scratches and scan lines with drawWithCache. Light two amber lenses with radial brushes and cross out the failed one. The narrower tube leaves less room for long text. |

Elite Dangerous informed the sightline to the instruments, Star Citizen the inset glass and cast shadows, and Alien: Isolation the wear around service panels. The artwork is original. Only the project's own asteroid layer and its ore gradient carry over from flight.mjs.

Run `node docs/mockups/console/export.mjs` from the repository root with Node 22 and local Chrome or Edge on Windows. The headless exporter checks text bounds and PNG dimensions. It writes only in this directory. If flight.mjs changes its SVG grouping, check the incoming layer selection in panels.mjs.
