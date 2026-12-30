import { writeFileSync, unlinkSync } from "node:fs";
import { capture, enterExports } from "../capture.mjs";
import { paint } from "./scene.mjs";
import { landscape } from "./atmosphere.mjs";

enterExports("catch-restyle");
const frames = new Map();
try {
  for (const theme of ["cell", "ore", "rescue", "rush"]) {
    const states =
      theme === "rush" ? ["open", "miss"] : ["open", "catch", "miss"];
    for (const state of states) {
      if (process.argv.includes("--catch-only") && state !== "catch") continue;
      const name = theme + "-" + state;
      writeFileSync(
        name + ".html",
        `<!doctype html><body style="margin:0;overflow:hidden"><canvas width="720" height="1600"></canvas><script>
      const landscape = ${landscape}
      ;(${paint})(document.querySelector('canvas').getContext('2d'), '${theme}', '${state}', landscape)
      window.painted=true</script>`,
      );
      frames.set(name, [720, 1600]);
    }
  }
  await capture(frames, { ready: "window.painted" });
} finally {
  for (const name of frames.keys()) unlinkSync(name + ".html");
}
