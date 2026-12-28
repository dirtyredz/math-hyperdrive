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
    box(19, 445, 181, 75, glass, 18, steel, 3) +
    txt(109, 474, "ENGINE ROOM", 13, soft) +
    txt(109, 501, "Reactor Repair ›", 18) +
    box(212, 445, 181, 75, brass, 18, ice, 3) +
    txt(302, 474, "HYPERDRIVE", 13, ink) +
    txt(302, 501, "Comet Rush ›", 19, ink) +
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

function comet(x, y, s, tilt = -8) {
  return group(
    x,
    y,
    s,
    dot(0, 0, 87, "url(#glow)") +
      path("M-17 -18Q39 -80 220 -74Q102 -51 14 18Z", "url(#rock)") +
      path("M-10 -18Q52 -61 187 -69Q88 -46 11 18Z", mint) +
      path("M-9 -13Q55 -50 132 -57L8 12Z", ice) +
      line("M29 0Q70 -29 151 -41M-8 -35Q24 -61 64 -67", soft, 3) +
      dot(0, 0, 27, ice, mint, 5) +
      dot(-2, 1, 20, brass) +
      dot(-7, -4, 6, ice) +
      dot(7, 7, 4, "#ff9523"),
    tilt,
  );
}
function tunnel(h) {
  return (
    box(0, 0, 412, h, "url(#sky)") +
    group(
      206,
      294,
      1,
      dot(0, 0, 335, "url(#cloud)") +
        repeat(24, (i) =>
          group(
            0,
            0,
            1,
            line("M0 42V620", "#5161bd", 1) +
              path("M-2 213L0 100L2 213Z", i % 3 ? steel : mint),
            15 * i,
          ),
        ) +
        [40, 62, 95, 147, 225, 340, 490]
          .map(
            (r, i) =>
              dot(0, 0, r, "none", "#667aca88", 2 + i) +
              group(
                0,
                0,
                r / 100,
                pair(
                  line(
                    "M60 -80A100 100 0 0 1 94 -34",
                    i % 2 ? mint : "#c489ff",
                    2,
                  ),
                ),
                i * 43,
              ),
          )
          .join("") +
        dot(0, 0, 78, "url(#glow)"),
    ) +
    repeat(65, (i) =>
      use("star", (i * 113) % 412, (i * i * 73) % h, 0.22 + (i % 5) / 10),
    )
  );
}
function ring(x, y, n, selected) {
  const color = selected ? gold : mint;
  return group(
    x,
    y,
    1,
    dot(0, 3, 53, "none", ink, 17) +
      dot(0, 2, 53, "none", selected ? brass : aqua, 12) +
      dot(0, 0, 48, "none", color, 3) +
      line("M-50 -23A55 55 0 0 1 50 -23", ice, 4) +
      repeat(4, (i) =>
        group(
          0,
          0,
          1,
          box(-8, -60, 16, 13, glass, 4, ink, 2) + line("M-4 -54H4", color, 3),
          45 + i * 90,
        ),
      ) +
      txt(
        0,
        15,
        n,
        44,
        ice,
        "middle",
        'stroke="#080e32" stroke-width="8" paint-order="stroke"',
      ) +
      (selected ? path("M-12 80L0 65L12 80Z", gold, ink, 2) : ""),
  );
}
function ship(x, y) {
  return group(
    x,
    y,
    1,
    pair(
      path("M14 8L21 61L31 8Z", mint) +
        path("M9 -19L59 18V30L12 20Z", "url(#shell)", ink, 3) +
        path("M44 8L59 18V30L44 26Z", "url(#orange)") +
        box(14, -4, 16, 38, aqua, 6, ink, 3) +
        line("M19 30h6", ice, 4),
    ) +
      path(
        "M0 -52Q21 -29 16 26L0 36L-16 26Q-21 -29 0 -52Z",
        "url(#shell)",
        ink,
        3,
      ) +
      path("M0 -26Q12 -14 10 3L0 9L-10 3Q-12 -14 0 -26Z", glass, ink, 2) +
      line("M-5 -6L-2 -15", mint, 3) +
      box(-10, 21, 20, 12, brass, 4, ink, 3),
  );
}
const dots = repeat(4, (i) => dot(149 + 38 * i, 0, 12, gold, ice, 2));
function intro() {
  return (
    tunnel(915) +
    comet(125, 209, 1.35) +
    path(
      "M4 304L206 280L408 304L384 354L408 403L206 380L4 403L28 354Z",
      brass,
      ice,
      3,
    ) +
    center(322, "BONUS FLIGHT", 17, ink) +
    center(363, "COMET RUSH", 34, ink) +
    panel(443, 253, mint) +
    center(489, "Count the dots", 27, gold) +
    group(0, 535, 1, dots) +
    center(591, "Fly through the matching ring.", 21) +
    center(631, "Collect 8 rings to finish.", 18, mint) +
    center(663, "Missed rings come back!", 17, soft) +
    button(736, "Start flight", "go") +
    button(813, "Back to hub")
  );
}
function results() {
  return (
    sky(915) +
    center(60, "COMET RUSH", 27, gold) +
    use("helmet", 206, 197, 1.55) +
    use("tempo", 311, 224, 0.84, 9) +
    panel(317, 375, mint) +
    center(376, "All 8 rings collected!", 27) +
    repeat(8, (i) => txt(69 + 39 * i, 444, "★", 32, gold)) +
    center(514, "+8 stars", 45, gold) +
    center(565, "Maya  ·  24 stars total", 21, mint) +
    line("M51 594H361", steel, 2) +
    center(636, "Stars are for fun!", 20) +
    center(665, "Shop points stay at 90.", 17, soft) +
    button(731, "Play again", "go") +
    button(805, "Back to hub")
  );
}
function play(mode, h) {
  if (mode === "intro") return intro();
  const high = mode === "high",
    off = mode === "off",
    back = mode === "return",
    win = mode === "correct",
    wrong = mode === "wrong";
  const y = (h - 732) * 0.55 + 333,
    nums = high ? [4, 6, 5] : [3, 5, 4],
    lane = win ? 2 : 1;
  let art =
    tunnel(h) +
    comet(120, y - 108, 0.86, h < 800 ? 6 : -8) +
    box(17, 16, 378, 149, glass, 23, steel, 2) +
    txt(38, 50, "Comet Rush", 22, mint, "start") +
    txt(374, 49, high ? "Level 52" : "Level 4", 17, soft, "end") +
    (high
      ? center(100, "Find x in 2ˣ = 32", 28)
      : txt(38, 100, "Count the dots", 19, ice, "start") +
        group(88, 93, 0.82, dots)) +
    repeat(8, (i) =>
      box(
        38 + i * 33,
        128,
        28,
        11,
        i < (win ? 3 : 2) ? mint : ink,
        5,
        steel,
        1,
      ),
    ) +
    txt(374, 141, win ? "3 / 8" : "2 / 8", 18, gold, "end");
  if (back)
    art += group(
      206,
      y - 6,
      0.73,
      line("M-190 71Q-280 -32 -181 -75", gold, 6) +
        path("M-197 -89L-161 -82L-183 -58Z", gold) +
        repeat(3, (i) => ring(132 * (i - 1), 0, nums[i], i === lane)),
    );
  else art += repeat(3, (i) => ring(74 + 132 * i, y, nums[i], i === lane));
  if (win || wrong) {
    art += panel(y + 91, 198, win ? mint : gold);
    if (win)
      art +=
        center(y + 144, "Ring collected!", 30, mint) +
        center(y + 192, "4 dots match 4", 22) +
        center(y + 246, "3 down  ·  5 to go", 20, gold) +
        ship(206, h - 101) +
        repeat(8, (i) => group(338, y, 1, line("M0 -69V-82", gold, 4), i * 45));
    else
      art +=
        center(y + 134, "You flew through 5", 23, gold) +
        group(0, y + 176, 1, dots) +
        repeat(4, (i) => txt(149 + 38 * i, y + 218, i + 1, 18, mint)) +
        center(y + 263, "4 dots need ring 4.", 21) +
        button(h - 91, "Try again", "go");
  } else {
    art +=
      group(74 + 132 * lane, h - 284, h < 800 ? 0.58 : 1, ship(0, 0)) +
      box(15, h - 215, 382, 202, glass, 22, steel, 2) +
      center(
        h - 183,
        back
          ? "Skipped? Here they come again!"
          : off
            ? "Motion OFF  ·  Tap to steer"
            : "Slide or tap to steer",
        18,
        mint,
      ) +
      repeat(
        3,
        (i) =>
          box(
            25 + 124 * i,
            h - 167,
            114,
            68,
            i === lane ? gold : ink,
            16,
            i === lane ? ice : steel,
            2,
          ) + txt(82 + 124 * i, h - 124, nums[i], 28, i === lane ? ink : ice),
      ) +
      button(h - 85, "Fly through " + nums[lane], "go", 25, 280) +
      box(316, h - 85, 70, 60, glass, 14, steel, 2) +
      line("M343 " + (h - 66) + "v22M359 " + (h - 66) + "v22", ice, 6);
  }
  if (mode === "pause")
    art +=
      box(0, 0, 412, h, "#050921cf") +
      panel(258, 458, mint) +
      center(318, "Paused", 32, gold) +
      center(357, "Comet Rush  ·  2 of 8", 20) +
      button(391, "Sound   ON", "", 51, 310) +
      button(466, "Motion   ON", "", 51, 310) +
      button(546, "Resume", "go", 51, 310) +
      button(621, "Back to hub", "", 51, 310);
  return art;
}
const phones = {
  hub: "Hyperdrive",
  intro: "Bonus flight",
  play: "Steering",
  correct: "Collected",
  return: "Skipped · Returning",
  wrong: "Wrong ring",
  off: "Motion OFF",
  high: "Level 52 · Exponents",
  pause: "Pause",
  results: "Saved stars",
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
      `<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Comet Rush · ${label}</title>
<style>body{margin:0;background:#070b29}svg{display:block;margin:auto;width:min(100vw,${(100 * w) / h}vh);height:auto;font:900 16px 'Arial Black',Arial,sans-serif;stroke-linejoin:round;stroke-linecap:round}</style>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 412 ${H}" role="img" aria-label="${label}">${defs}${cadetDefs}${tempoDef}${art}</svg>`,
    );
    frames.set(id, [w, h]);
  }
}
writeFileSync(
  "overview.html",
  `<!doctype html><meta charset="utf-8"><title>Comet Rush · Phone review</title>
<style>body{margin:24px;background:#080e28;color:#ffdf54;font:bold 22px Arial}main{display:grid;grid-template-columns:repeat(5,309px);gap:24px}a{text-decoration:none;color:white;font-size:19px}img{display:block;width:309px;border-radius:14px;margin-top:10px}header{margin-bottom:22px}span{color:#52ffeb}</style>
<header>MATH HYPERDRIVE　<span>COMET RUSH</span>　 /　 S2d</header><main>${Object.entries(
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
