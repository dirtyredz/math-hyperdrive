import { writeFileSync, unlinkSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { capture } from "../capture.mjs";
import { paint } from "./scene.mjs";
import { landscape } from "./atmosphere.mjs";

process.chdir(fileURLToPath(new URL(
  "../../../src/android/app/src/main/res/drawable-nodpi/", import.meta.url,
)));
const frames = new Map();
function sprite(layer, width, height, x = 0, y = 0) {
  const name = "rush_" + layer;
  writeFileSync(name + ".html",
    `<!doctype html><body style="margin:0;overflow:hidden"><canvas width="${width}" height="${height}"></canvas><script>
    const c = document.querySelector("canvas").getContext("2d");
    c.translate(${x}, ${y});
    (${paint})(c, "rush", "open", ${landscape}, "${layer}");
    window.painted = true</script>`,
    { flag: "wx" },
  );
  frames.set(name, [width, height]);
}
try {
  sprite("backing", 720, 1600);
  sprite("comet", 580, 340, -30, -250);
  sprite("hoop", 248, 248, 124, 124);
  sprite("fighter", 240, 300, 120, 136);
  await capture(frames, { ready: "window.painted", transparent: true });
} finally {
  for (const name of frames.keys()) unlinkSync(name + ".html");
}
