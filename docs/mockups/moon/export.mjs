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
    use("helmet", 206, 286, 1.54) +
    use("tempo", 344, 318, 0.91, 9) +
    path("M0 484L86 519H326L412 484V915H0Z", glass, ink, 6) +
    line("M0 493L86 528H326L412 493", steel, 6) +
    line("M128 528H284", mint, 4) +
    airlock(19, "CARGO HATCH", "Planet Catch", false) +
    airlock(212, "LUNAR AIRLOCK", "Moon Hop", true) +
    medal +
    txt(138, 574, "Cadet I", 28, gold, "start") +
    txt(138, 602, "Level 1 of 52", 17, soft, "start") +
    txt(39, 638, "18 / 36 questions", 16, ice, "start") +
    txt(373, 638, "18 to Cadet II", 16, mint, "end") +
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
    center(60, "MOON HOP", 26, gold) +
    dot(206, 189, 130, "url(#glow)") +
    use("helmet", 206, 182, 1.6) +
    use("tempo", 310, 225, 0.83, 9) +
    panel(295, 402, mint) +
    center(345, "6 cells collected!", 30, gold) +
    center(381, "Maya  ·  Kindergarten", 18, soft) +
    center(447, "50 / 60", 46) +
    center(482, "5 first tries  ·  1 corrected", 17) +
    center(523, "Moon Hop best   50", 19, mint) +
    line("M54 547H358", steel, 2) +
    center(586, "+50 shop points   ·   140 total", 18, gold) +
    center(629, "Cadet I   ·   24 / 36 questions", 18) +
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
    390,
    1,
    box(0, 0, 181, 102, lunar ? aqua : glass, 18, lunar ? ice : steel, 3) +
      (lunar
        ? dot(90, 25, 19, ice, ink, 3) +
          dot(83, 21, 5, steel) +
          dot(96, 32, 6, steel) +
          dot(99, 16, 3, steel)
        : path("M69 42V19L81 8H99L111 19V42Z", ink, mint, 2) +
          line("M79 20h22M79 28h22M79 36h22", mint, 3)) +
      txt(90, 62, name, 13, lunar ? ink : soft) +
      txt(90, 87, game + " ›", 19, lunar ? ink : ice),
  );
}
function crater(x, y, r) {
  return group(
    x,
    y,
    r / 40,
    '<ellipse rx="40" ry="11" fill="#dce3f5"/><ellipse cy="-3" rx="38" ry="10" fill="#606888"/><ellipse cy="1" rx="29" ry="6" fill="#939db7"/>' +
      line("M-41 3q8 10 37 11", ice, 2),
  );
}
function moon(h) {
  return (
    box(0, 0, 412, h, ink) +
    repeat(97, (i) =>
      dot(
        (i * 173) % 412,
        (i * i * 37) % 683,
        i % 5 ? 1 : 2,
        i % 3 ? soft : ice,
      ),
    ) +
    group(
      69,
      252,
      0.87,
      dot(0, 0, 81, "url(#glow)") +
        dot(0, 0, 49, "#2286ea", mint, 2) +
        path(
          "M-46 -14L-34 -33L-15 -45L-8 -34L8 -32L-1 -20L-17 -18L-22 -6L-12 5L-27 2Z M-10 4L3 5L17 16L4 26L-4 42L-9 24L-15 17Z M28 -37L42 -16L26 -10L20 4L13 -13Z",
          "#85d985",
        ) +
        line("M-41 -19Q-22 -27 4 -23M-26 9Q0 -3 36 4M16 30L28 26", ice, 4) +
        path("M-31 36Q32 49 28 -39A48 48 0 0 1 -31 36", "#10175199"),
    ) +
    group(
      0,
      h - 182,
      1,
      path("M-10 12Q200 -150 422 -5V198H-10Z", "#bac5de", ice, 4) +
        path(
          "M0 -12L45 -56L72 -42L118 -77L187 -49L266 -65L343 -105L377 -78L412 -89V64H0Z",
          "#737e9c",
        ) +
        path(
          "M0 -12L45 -56L27 -18L118 -77L90 -27L194 -45L266 -65L343 -105L295 -41L377 -78L412 -89V12H0Z",
          "#d5dded",
        ) +
        path("M0 -4Q131 -45 412 -26V190H0Z", "#a2acc7", ice, 3) +
        crater(353, 12, 48) +
        crater(75, -6, 24) +
        crater(33, 61, 70) +
        crater(280, 69, 33) +
        repeat(35, (i) =>
          dot(
            (i * 71) % 412,
            (i * i * 13) % 105,
            1 + (i % 3),
            i % 3 ? "#697594" : ice,
          ),
        ) +
        path(
          "M8 35L18 12L40 6L60 31L31 39Z M344 70L354 45L382 38L411 65L385 76Z",
          "#555f81",
          ink,
          2,
        ) +
        path(
          "M8 35L18 12L40 6L30 23Z M344 70L354 45L382 38L365 59Z",
          "#e7efff",
        ),
    )
  );
}
function rock(x, y, n, highlight, i) {
  const outline = [
    "M-54 18L-43 1L22 -3L49 4L57 32L35 62L8 82L-31 68L-56 43Z",
    "M-57 29L-44 4L-14 -2L41 1L57 23L46 61L18 72L-23 78L-51 53Z",
    "M-59 24L-40 0L28 -2L52 8L56 43L21 79L-13 73L-46 53Z",
  ][i];
  return group(
    x,
    y,
    1,
    path(outline, "#535979", highlight || ink, 5) +
      path("M-53 20L-40 1L25 -2L49 6L28 20L-15 25Z", "#e5ecff") +
      path(
        "M-53 20L-15 25L-24 49L-43 52Z M28 20L49 6L34 42L13 57Z",
        "#949eb9",
      ) +
      path(
        "M-24 49L-9 64L24 54L9 73L-19 68Z M33 43L53 26L47 48L26 62Z",
        "#333753",
      ) +
      crater(-19, 10, 13) +
      dot(-38, 34, 5, "#667292") +
      txt(
        0,
        56,
        n,
        41,
        highlight || ice,
        "middle",
        'paint-order="stroke" stroke="#080e32" stroke-width="7"',
      ),
  );
}
function jumper(x, y, air) {
  return group(
    x,
    y,
    0.88,
    pair(
      box(3, -25, 25, 25, shell, 7, ink, 4) +
        line(air ? "M18 -39L43 -67" : "M18 -39L36 -27", ink, 18) +
        line(air ? "M18 -39L43 -67" : "M18 -39L36 -27", shell, 11),
    ) +
      box(-22, -60, 44, 43, shell, 13, ink, 4) +
      box(-13, -39, 26, 13, brass, 4, ink, 2) +
      use("helmet", 0, -69, 0.68),
    air ? 15 : 0,
  );
}
function cell(x, y, on) {
  return group(
    x,
    y,
    1,
    box(-5, -14, 10, 5, ice, 1) +
      box(-10, -11, 20, 24, on ? brass : ink, 4, on ? gold : soft, 2) +
      (on ? path("M2 -8L-6 2H0L-2 10L6 -2H1Z", ink) : ""),
  );
}
function play(mode, h) {
  const off = mode === "off",
    win = mode === "correct",
    wrong = mode === "wrong",
    air = mode === "jump";
  const ground = h - 182,
    shelf = Math.min(h * 0.55, ground - 175);
  let art =
    moon(h) +
    box(14, 13, 313, 56, glass, 17, steel, 2) +
    txt(74, 48, "Moon Hop", 18, mint) +
    txt(177, 48, "Level 1", 16, soft) +
    txt(275, 49, win ? "30 pts" : "20 pts", 18, gold) +
    box(337, 10, 62, 62, glass, 17, steel, 2) +
    line("M361 30V52M375 30V52", ice, 6) +
    panel(87, 113, mint) +
    center(139, win || wrong ? "1 + 2 = 3" : "1 + 2 = ?", 39) +
    repeat(6, (i) => cell(65 + i * 29, 171, i < (win ? 3 : 2))) +
    txt(298, 178, win ? "3 cells left" : "4 cells left", 17, gold) +
    use("tempo", 355, 251, 0.77, 8) +
    '<ellipse cx="206" cy="' +
    ground +
    '" rx="51" ry="10" fill="#303557"/>' +
    rock(68, shelf, 2, wrong ? "#ff9874" : null, 0) +
    rock(206, shelf - 71, 4, null, 1) +
    rock(344, shelf, 3, win || off || air ? mint : null, 2);
  if (air || wrong)
    art +=
      '<path d="M206 ' +
      ground +
      " Q" +
      (wrong ? 40 : 275) +
      " " +
      (shelf - 244) +
      " " +
      (wrong ? 68 : 344) +
      " " +
      shelf +
      '" fill="none" stroke="' +
      (wrong ? gold : mint) +
      '" stroke-width="5" stroke-dasharray="3 13"/>';
  art += air
    ? jumper(301, shelf - 82, true)
    : win
      ? jumper(344, shelf, false)
      : wrong
        ? jumper(89, shelf - 19, true)
        : jumper(206, ground, false);
  if (win)
    art +=
      panel(232, 108, mint) +
      center(275, "Cell collected!", 26, mint) +
      center(314, "+10 points", 23, gold) +
      repeat(5, (i) =>
        use("star", 283 + i * 28, shelf - 111 - (i % 2) * 23, 0.8),
      );
  if (wrong)
    art +=
      panel(221, 157, gold) +
      center(258, "You landed on 2", 22, gold) +
      dot(125, 299, 12, mint) +
      txt(157, 306, "+", 23) +
      dot(187, 299, 12, gold) +
      dot(216, 299, 12, gold) +
      txt(249, 306, "=", 23) +
      txt(283, 307, "3", 26, mint) +
      center(351, "1 and 2 make 3", 22);
  art += box(0, h - 101, 412, 101, glass, 0, steel, 3);
  if (wrong) art += button(h - 80, "Try again", "go");
  else if (off)
    art +=
      txt(102, h - 55, "Motion OFF", 19, mint) +
      txt(102, h - 29, "Tap a rock", 16) +
      button(h - 80, "Hop to 3", "go", 196, 193);
  else
    art +=
      center(
        h - 56,
        air
          ? "Low-gravity hop"
          : win
            ? "3 cells to go!"
            : "Drag from your boots",
        23,
        mint,
      ) +
      center(
        h - 26,
        air
          ? "Landing on 3"
          : win
            ? "Next stop • Question 4"
            : "Aim at a rock and let go",
        17,
      );
  if (mode === "pause")
    art +=
      box(0, 0, 412, h, "#050921bc") +
      panel(224, 470, mint) +
      center(281, "Paused", 32, gold) +
      center(321, "Moon Hop", 19) +
      button(357, "Sound   ON", "", 51, 310) +
      button(432, "Motion   ON", "", 51, 310) +
      button(520, "Resume", "go", 51, 310) +
      button(595, "Back to hub", "", 51, 310);
  return art;
}
const phones = {
  hub: "Lunar airlock",
  play: "Aim a hop",
  jump: "Low-gravity jump",
  correct: "Cell collected",
  wrong: "Bounce and learn",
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
      `<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Moon Hop · ${label}</title>
<style>body{margin:0;background:#070b29}svg{display:block;margin:auto;width:min(100vw,${(100 * w) / h}vh);height:auto;font:900 16px 'Arial Black',Arial,sans-serif;stroke-linejoin:round;stroke-linecap:round}</style>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 412 ${H}" role="img" aria-label="${label}">${defs}${cadetDefs}${tempoDef}${art}</svg>`,
    );
    frames.set(id, [w, h]);
  }
}
writeFileSync(
  "overview.html",
  `<!doctype html><meta charset="utf-8"><title>Moon Hop · Phone review</title>
<style>body{margin:24px;background:#080e28;color:#ffdf54;font:bold 22px Arial}main{display:grid;grid-template-columns:repeat(4,309px);gap:24px}a{text-decoration:none;color:white;font-size:19px}img{display:block;width:309px;border-radius:14px;margin-top:10px}header{margin-bottom:22px}span{color:#52ffeb}</style>
<header>MATH HYPERDRIVE　<span>MOON HOP</span>　 /　 S2b</header><main>${Object.entries(
    phones,
  )
    .map(
      ([id, name], i) =>
        `<a href="phone-${id}.html"><span>0${i + 1}</span>　${name}<img alt="${name}" src="phone-${id}.png"></a>`,
    )
    .join("")}</main>`,
);
frames.set("overview", [1356, 1576]);
await capture(frames);
