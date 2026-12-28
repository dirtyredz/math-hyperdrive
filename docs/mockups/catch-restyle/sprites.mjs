import { writeFileSync, unlinkSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { capture } from "../capture.mjs";
import { paint } from "./scene.mjs";
import { landscape } from "./atmosphere.mjs";

process.chdir(fileURLToPath(new URL(
  "../../../src/android/app/src/main/res/drawable-nodpi/", import.meta.url,
)));
const frames = new Map();
function sprite(station, layer, width, height, x = 0, y = 0) {
  const name = station + "_" + layer;
  const theme = station === "catch" ? "rescue" : "rush";
  writeFileSync(name + ".html",
    `<!doctype html><body style="margin:0;overflow:hidden"><canvas width="${width}" height="${height}"></canvas><script>
    const c = document.querySelector("canvas").getContext("2d");
    c.translate(${x}, ${y});
    (${paint})(c, "${theme}", "open", ${landscape}, "${layer}");
    window.painted = true</script>`,
    { flag: "wx" },
  );
  frames.set(name, [width, height]);
}
try {
  sprite("catch", "backing", 720, 1600);
  sprite("catch", "pod", 276, 300, 138, 150);
  sprite("catch", "net", 304, 204, 152, 24);
  sprite("catch", "burst", 436, 400, 218, 264);
  sprite("catch", "housing", 720, 184, 0, -177);
  sprite("rush", "backing", 720, 1600);
  sprite("rush", "comet", 580, 340, -30, -250);
  sprite("rush", "hoop", 248, 248, 124, 124);
  sprite("rush", "fighter", 240, 300, 120, 136);
  await capture(frames, { ready: "window.painted", transparent: true });
} finally {
  for (const name of frames.keys()) unlinkSync(name + ".html");
}
