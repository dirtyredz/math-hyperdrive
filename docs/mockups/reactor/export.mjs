import { writeFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { capture } from "../capture.mjs";
import {
  defs,
  sky,
  box,
  dot,
  line,
  path,
  txt,
  group,
  use,
  repeat,
  ink,
  ice,
  mint,
  gold,
  soft,
} from "../gallery/art.mjs";
import { cadetDefs } from "../gallery/customize.mjs";
import { tempoDef } from "../gallery/sidekicks.mjs";
import { button, title } from "../gallery/screens.mjs";
import { badge } from "../gallery/players.mjs";

process.chdir(fileURLToPath(new URL(".", import.meta.url)));
const glass = "url(#glass)",
  brass = "url(#brass)",
  aqua = "url(#aqua)",
  shell = "url(#shell)",
  steel = "#667aca";
const center = (y, t, z = 18, c = ice) => txt(206, y, t, z, c);
const pair = (f) =>
  [-1, 1]
    .map((k) => '<g transform="scale(' + k + ' 1)">' + f + "</g>")
    .join("");
const panel = (y, h, c = steel) => box(22, y, 368, h, glass, 21, c, 2);
const medal = group(
  76,
  579,
  1,
  pair(path("M0 0L44 -16L35 2L0 10Z", brass, ink, 3)) +
    path("M0 -20L19 -10L15 9L0 21L-15 9L-19 -10Z", ink, gold, 3) +
    txt(0, 6, "★", 18, gold),
);
function hub() {
  return (
    sky(915) +
    line("M8 510V135L130 0M404 510V135L282 0", ink, 18) +
    line("M8 132L126 0M404 132L286 0", mint, 3) +
    center(50, title, 30, gold) +
    panel(76, 90, mint) +
    badge(0, 70, 121, 0.85) +
    txt(118, 116, "Maya", 25, ice, "start") +
    txt(118, 142, "Kindergarten", 16, soft, "start") +
    txt(365, 129, "Switch ›", 19, mint, "end") +
    dot(206, 286, 131, "url(#glow)") +
    use("helmet", 206, 252, 1.05) +
    use("tempo", 330, 272, 0.91, 9) +
    path("M0 484L86 519H326L412 484V915H0Z", glass, ink, 6) +
    line("M0 493L86 528H326L412 493", steel, 6) +
    line("M128 528H284", mint, 4) +
    airlock(19, "CARGO HATCH", "Planet Catch", false) +
    airlock(212, "LUNAR AIRLOCK", "Moon Hop", true) +
    box(19, 445, 374, 75, aqua, 18, ice, 3) +
    group(76, 482, 0.29, core(true)) +
    txt(232, 474, "ENGINE ROOM", 13, ink) +
    txt(232, 501, "Reactor Repair ›", 23, ink) +
    medal +
    txt(138, 574, "Cadet IV", 28, gold, "start") +
    txt(138, 602, "Level 4 of 52", 17, soft, "start") +
    txt(39, 638, "18 / 36 questions", 16, ice, "start") +
    txt(373, 638, "18 to Scout I", 16, mint, "end") +
    repeat(6, (i) =>
      box(
        39 + 56 * i,
        654,
        50,
        15,
        i < 3 ? aqua : ink,
        5,
        i < 3 ? mint : steel,
        2,
      ),
    ) +
    line("M39 693H373", steel, 2) +
    center(726, "SUM PATROL", 24) +
    center(751, "Tap the answer on a space rock!", 16, soft) +
    button(768, "PLAY ▶", "go", 24, 206) +
    button(768, "", "", 242, 146) +
    txt(315, 793, "Shop", 18) +
    txt(315, 814, "✦  90 pts", 14, gold) +
    button(841, "Locker", "", 24, 176) +
    button(841, "Device bests", "", 212, 176)
  );
}
function results() {
  return (
    sky(915) +
    center(60, "REACTOR REPAIR", 26, gold) +
    dot(206, 189, 130, "url(#glow)") +
    use("helmet", 206, 182, 1.6) +
    use("tempo", 310, 225, 0.83, 9) +
    panel(295, 402, mint) +
    center(345, "Reactor online!", 30, gold) +
    center(381, "Maya  ·  Kindergarten", 18, soft) +
    center(447, "50 / 60", 46) +
    center(482, "5 first tries  ·  1 corrected", 17) +
    center(523, "Reactor Repair best   50", 19, mint) +
    line("M54 547H358", steel, 2) +
    center(586, "+50 shop points   ·   140 total", 18, gold) +
    center(629, "Cadet IV   ·   24 / 36 questions", 18) +
    repeat(6, (i) =>
      box(
        39 + 56 * i,
        652,
        50,
        15,
        i < 4 ? aqua : ink,
        5,
        i < 4 ? mint : steel,
        2,
      ),
    ) +
    button(731, "Play again", "go") +
    button(805, "Back to hub")
  );
}

function airlock(x, name, game, lunar) {
  return group(
    x,
    331,
    1,
    box(0, 0, 181, 102, glass, 18, steel, 3) +
      (lunar
        ? dot(90, 25, 19, ice, ink, 3) +
          dot(83, 21, 5, steel) +
          dot(96, 32, 6, steel) +
          dot(99, 16, 3, steel)
        : path("M69 42V19L81 8H99L111 19V42Z", ink, mint, 2) +
          line("M79 20h22M79 28h22M79 36h22", mint, 3)) +
      txt(90, 62, name, 13, soft) +
      txt(90, 87, game + " ›", 19, ice),
  );
}
function core(live) {
  const light = live ? mint : "#62bcff";
  const cap =
    path("M-89 49L-73 36H73L89 49V72L67 88H-67L-89 72Z", shell, ink, 5) +
    box(-96, 50, 192, 23, glass, 9, ink, 4) +
    repeat(11, (i) => box(-85 + i * 16, 56, 10, 10, i % 2 ? steel : light, 2)) +
    box(-63, 80, 126, 16, brass, 6, ink, 4) +
    repeat(7, (i) => line("M" + (i * 16 - 42) + " 83l-7 10", ink, 6));
  return (
    dot(0, 0, 158, "url(#glow)") +
    pair(
      line("M58 -67H96L119 -44V44L96 67H58", ink, 31) +
        line("M58 -67H96L119 -44V44L96 67H58", steel, 21) +
        line("M58 -67H96L119 -44V44L96 67H58", light, 6) +
        repeat(5, (i) => box(102, -39 + i * 17, 34, 11, brass, 4, ink, 3)),
    ) +
    box(-74, -65, 148, 130, "#09255d", 22, light, 5) +
    pair(box(51, -54, 13, 108, aqua, 5) + line("M44 -40V40", soft, 3)) +
    dot(0, 0, 77, "url(#glow)") +
    repeat(3, (i) =>
      group(
        0,
        0,
        1,
        '<ellipse rx="55" ry="14" fill="none" stroke="' +
          light +
          '" stroke-width="2"/>',
        i * 60,
      ),
    ) +
    dot(0, 0, live ? 32 : 22, light, ice, 3) +
    path("M6 -26L-16 3H-3L-8 25L16 -5H4Z", ink) +
    cap +
    group(0, 0, 1, cap, 180)
  );
}
function chamber(y, win) {
  const mid = (y + 76) / 2;
  return group(
    206,
    mid,
    1,
    pair(
      path("M210 -140L144 -88V88L210 140Z", glass, steel, 4) +
        repeat(6, (i) => line("M163 " + (i * 22 - 45) + "l34 -17", ink, 10)) +
        line("M206 1H81M178 1V43L145 76V190", ink, 18) +
        line("M206 1H81M178 1V43L145 76V190", steel, 9) +
        line("M206 1H81M178 1V43L145 76V190", win ? mint : soft, 3),
    ) +
      box(-43, -mid, 86, 2 * mid, glass, 0, steel, 5) +
      pair(line("M22 -180V180", win ? mint : steel, 8)) +
      group(0, 0, Math.min(1.16, (y - 78) / 208), core(win)),
  );
}
function chip(x, y, value, color, placed = false) {
  return group(
    x,
    y,
    1,
    repeat(4, (i) => box(-31 + 18 * i, -37, 8, 74, brass, 2, ink, 2)) +
      box(-47, -33, 94, 66, placed ? color : glass, 11, color, 2) +
      (placed
        ? line("M24 -19l4 4 9 -10", ink, 3)
        : line("M-37 -21H-31M31 21H37", color, 3)) +
      txt(0, 12, value, 34, placed ? ink : color),
  );
}
function circuit(mode) {
  const win = mode === "correct",
    wrong = mode === "wrong",
    reveal = mode === "reveal",
    empty = mode === "empty",
    off = mode === "off",
    high = mode === "high";
  const wire = win || reveal ? mint : steel;
  let art =
    path("M0 22L26 0H386L412 22V630H0Z", "#0a2041", steel, 4) +
    group(
      206,
      0,
      1,
      pair(
        line(
          "M192 120V67L179 54V33L164 18H145V0M194 152V360L183 371V423L157 449H143",
          wire,
          3,
        ) +
          line("M184 247V353L173 364V417L152 438H127", "#38568d", 3) +
          dot(184, 247, 4, ink, steel, 2) +
          dot(127, 438, 5, ink, steel, 3) +
          dot(143, 449, 4, ink, wire, 2),
      ),
    ) +
    line("M12 60V29L32 10H76M400 60V29L380 10H336", wire, 3) +
    center(
      31,
      win
        ? "Circuit closed!   +10"
        : reveal
          ? "Correct circuit"
          : wrong
            ? "You submitted"
            : off
              ? "Motion OFF   ·   Circuit 3 of 6"
              : "Circuit 3 of 6",
      20,
      win ? mint : gold,
    ) +
    repeat(6, (i) =>
      box(
        94 + i * 38,
        46,
        34,
        9,
        i < (win || reveal ? 3 : 2) ? mint : ink,
        4,
        steel,
        1,
      ),
    ) +
    line("M0 120H412M19 120V186H53M393 120V186H359", wire, 5) +
    pairTerminals(wire);
  if (high) {
    art +=
      box(36, 68, 340, 108, ink, 16, mint, 2) +
      center(106, "f(x) = (x − 2)² + 3", 25) +
      txt(156, 151, "f(5) =", 26) +
      box(213, 116, 76, 48, glass, 9, gold, 2) +
      txt(251, 150, "12", 28, gold) +
      center(238, "Find f(5)", 28, mint) +
      center(276, "Tap an answer to fit it", 18) +
      [11, 13, 12]
        .map((n, i) => chip(82 + 124 * i, 359, n, gold, n === 12))
        .join("");
  } else {
    art +=
      box(33, 72, 346, 97, ink, 15, wire, 3) +
      txt(66, 132, "3", 34) +
      txt(260, 132, "=", 34) +
      [132, 210, 322]
        .map((x, i) => {
          const c = [mint, soft, gold][i];
          return (
            box(x - 34, 85, 68, 70, empty ? glass : c, 10, c, 2) +
            txt(
              x,
              132,
              empty ? "?" : ["+", "2", wrong ? "6" : "5"][i],
              34,
              empty ? c : ink,
            )
          );
        })
        .join("");
    if (wrong || reveal || win) {
      art += panel(213, 217, win ? mint : gold);
      if (win)
        art +=
          center(280, "Power restored!", 30, mint) +
          center(331, "3 of 6 circuits online", 22) +
          center(382, "Next up  ·  Circuit 4", 18, soft);
      else
        art +=
          center(
            259,
            reveal ? "You tried 3 + 2 = 7" : "Count both groups",
            22,
            gold,
          ) +
          repeat(3, (i) => dot(82 + 31 * i, 310, 12, mint)) +
          txt(177, 318, "+", 25) +
          repeat(2, (i) => dot(210 + 31 * i, 310, 12, gold)) +
          txt(276, 318, "=", 25) +
          txt(318, 320, "5", 30, mint) +
          center(381, "3 and 2 make 5", 24);
      return (
        art + (win ? "" : button(456, reveal ? "Continue" : "Try again", "go"))
      );
    }
    art +=
      center(
        214,
        empty ? "Tap a piece in each column" : "Tap to swap a piece",
        19,
      ) +
      [
        ["+", "−"],
        ["1", "2"],
        ["6", "5", "7"],
      ]
        .map((values, i) => {
          const x = 82 + 124 * i,
            c = [mint, soft, gold][i];
          return (
            txt(x, 249, ["SIGN", "NUMBER", "ANSWER"][i], 15, c) +
            values
              .map((v, j) =>
                chip(x, 296 + j * 79, v, c, !empty && v === ["+", "2", "5"][i]),
              )
              .join("")
          );
        })
        .join("");
  }
  return art;
}
function pairTerminals(wire) {
  return (
    [30, 382].map((x) => dot(x, 120, 9, ink, wire, 4)).join("") +
    [53, 359].map((x) => dot(x, 186, 5, ink, wire, 3)).join("")
  );
}
function play(mode, h) {
  const win = mode === "correct",
    empty = mode === "empty",
    high = mode === "high";
  const scale = Math.min(1, (h - 340) / 495);
  const y = h - 91 - scale * 495;
  let art =
    box(0, 0, 412, h, ink) +
    chamber(y, win || mode === "reveal") +
    group(
      206,
      y,
      1,
      pair(
        line("M145 0V49L115 79V96H196V400", steel, 5) +
          line("M180 96V358L165 373V441", steel, 3) +
          dot(165, 441, 6, ink, steel, 3),
      ),
    ) +
    box(10, 7, 308, 66, glass, 16, steel, 2) +
    txt(27, 36, "Reactor Repair", 21, mint, "start") +
    txt(27, 60, high ? "Level 44" : "Level 4", 16, soft, "start") +
    txt(298, 36, win ? "30 pts" : "20 pts", 20, gold, "end") +
    txt(298, 60, "Elapsed  0:42", 15, soft, "end") +
    box(329, 7, 70, 66, glass, 17, steel, 2) +
    line("M356 28V52M372 28V52", ice, 6) +
    group(206 * (1 - scale), y, scale, circuit(mode));
  if (!["correct", "wrong", "reveal"].includes(mode))
    art += ["Undo", "Reset", "Submit"]
      .map((name, i) => {
        const x = 18 + 115 * i,
          w = i === 2 ? 146 : 106;
        return (
          box(
            x,
            h - 82,
            w,
            67,
            empty ? ink : i === 2 ? brass : glass,
            15,
            empty ? steel : ice,
            2,
          ) +
          txt(x + w / 2, h - 41, name, 20, empty ? soft : i === 2 ? ink : ice)
        );
      })
      .join("");
  if (mode === "pause")
    art +=
      box(0, 0, 412, h, "#050921bc") +
      panel(224, 470, mint) +
      center(281, "Paused", 32, gold) +
      center(321, "Reactor Repair", 19) +
      button(357, "Sound   ON", "", 51, 310) +
      button(432, "Motion   ON", "", 51, 310) +
      button(520, "Resume", "go", 51, 310) +
      button(595, "Back to hub", "", 51, 310);
  return art;
}
const phones = {
  hub: "Engine room",
  empty: "Open circuit",
  play: "Ready to submit",
  correct: "Circuit closed",
  wrong: "First miss",
  reveal: "Second miss",
  high: "Level 44 · Functions",
  off: "Motion OFF",
  pause: "Pause",
  results: "Results",
};
const frames = new Map();
for (const [device, w, h] of [
  ["phone", 412, 915],
  ["board", 1080, 1920],
  ["compact", 360, 800],
]) {
  for (const [mode, label] of Object.entries(phones)) {
    if (device !== "phone" && mode !== "play") continue;
    const id = device + "-" + mode,
      H = (h * 412) / w;
    const art =
      mode === "hub" ? hub() : mode === "results" ? results() : play(mode, H);
    writeFileSync(
      id + ".html",
      `<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Reactor Repair · ${label}</title>
<style>body{margin:0;background:#070b29}svg{display:block;margin:auto;width:min(100vw,${(100 * w) / h}vh);height:auto;font:900 16px 'Arial Black',Arial,sans-serif;stroke-linejoin:round;stroke-linecap:round}</style>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 412 ${H}" role="img" aria-label="${label}">${defs}${cadetDefs}${tempoDef}${art}</svg>`,
    );
    frames.set(id, [w, h]);
  }
}
writeFileSync(
  "overview.html",
  `<!doctype html><meta charset="utf-8"><title>Reactor Repair · Phone review</title>
<style>body{margin:24px;background:#080e28;color:#ffdf54;font:bold 22px Arial}main{display:grid;grid-template-columns:repeat(5,309px);gap:24px}a{text-decoration:none;color:white;font-size:19px}img{display:block;width:309px;border-radius:14px;margin-top:10px}header{margin-bottom:22px}span{color:#52ffeb}</style>
<header>MATH HYPERDRIVE　<span>REACTOR REPAIR</span>　 /　 S2c</header><main>${Object.entries(
    phones,
  )
    .map(
      ([id, name], i) =>
        `<a href="phone-${id}.html"><span>${String(i + 1).padStart(2, "0")}</span>　${name}<img alt="${name}" src="phone-${id}.png"></a>`,
    )
    .join("")}</main>`,
);
frames.set("overview", [1689, 1576]);
await capture(frames);
