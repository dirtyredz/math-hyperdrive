import { fileURLToPath } from "node:url";
﻿import { mkdirSync, writeFileSync, unlinkSync } from "node:fs";
import { capture } from "../capture.mjs";
import { defs } from "../gallery/art.mjs";
import { materials } from "./metal.mjs";
import { combustion } from "./combustion.mjs";
import { backing, machinery, effect } from "./chamber.mjs";

const out = new URL(
  "../../../src/android/app/src/main/res/drawable-nodpi/",
  import.meta.url,
);
mkdirSync(out, { recursive: true });
process.chdir(fileURLToPath(out));
const frames = new Map();
function layer(name, art) {
  const id = "reactor_" + name;
  writeFileSync(
    id + ".html",
    `<!doctype html><style>body{margin:0}svg{display:block;stroke-linejoin:round;stroke-linecap:round}</style>
    <svg width="880" height="496" viewBox="-220 -124 440 248">${defs}${materials}${art}</svg>
    <script>document.querySelectorAll("canvas").forEach(${combustion})</script>`,
    { flag: "wx" },
  );
  frames.set(id, [880, 496]);
}
try {
  layer("calm", backing(0, 30));
  layer("warning", backing(0, 12));
  layer("critical", backing(0, 5));
  layer("safe", backing(6, 30));
  for (let n = 0; n <= 6; n++) layer("parts_" + n, machinery(n));
  layer("sparks", effect(12));
  layer("fire", effect(5));
  layer("blast", effect(0));
  await capture(frames, { transparent: true });
} finally {
  for (const id of frames.keys()) unlinkSync(id + ".html");
}
