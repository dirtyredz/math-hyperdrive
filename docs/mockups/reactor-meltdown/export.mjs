import { execFileSync } from "node:child_process";
import { combustion } from "./combustion.mjs";
import { materials } from "./metal.mjs";
import { writeFileSync, unlinkSync } from "node:fs";
import { capture, enterExports } from "../capture.mjs";
import {
  defs,
  box,
  dot,
  group,
  line,
  path,
  repeat,
  txt,
  ink,
  ice,
  mint,
  hot,
  soft,
  gold,
} from "../gallery/art.mjs";

import { chamber, pair } from "./chamber.mjs";
enterExports("reactor-meltdown");
const glass = "url(#glass)",
  steel = "#667aca";
const center = (y, t, size, c = ice) => txt(206, y, t, size, c);
function clock(n, t, bonus = false) {
  const safe = n === 6,
    c = safe ? mint : t <= 5 ? hot : t <= 12 ? gold : mint;
  return (
    box(12, 0, 388, 53, ink, 15, c, 2) +
    txt(
      29,
      25,
      safe ? "REACTOR" : t ? "MELTDOWN" : "EXPLOSION",
      16,
      safe ? mint : ice,
      "start",
    ) +
    repeat(15, (i) =>
      box(29 + i * 12, 34, 9, 8, safe || i * 2 < t ? c : "#354779", 2),
    ) +
    (bonus
      ? box(217, 10, 69, 33, mint, 10) + txt(251, 33, "+8 s", 20, ink)
      : "") +
    txt(
      382,
      38,
      safe ? "SAFE" : "0:" + String(t).padStart(2, "0"),
      safe ? 29 : 34,
      c,
      "end",
    )
  );
}
const parts = [
  "All systems failing",
  "Left coil fixed",
  "Right coil fixed",
  "Lower rail fixed",
  "Upper rail fixed",
  "Core sealed",
  "Reactor online!",
];
const colors = [mint, soft, gold];
function deck(n) {
  const win = n >= 5,
    edge = win ? mint : steel;
  const a = [8, 9, 5, 7, 6, 4, 9][n],
    b = [4, 6, 8, 5, 3, 7, 8][n];
  const values = [
    ["−", "+", "×"],
    [b, b + 2, b - 1],
    [a + b - 2, a + b + 4, a + b],
  ];
  return (
    path("M0 22L26 0H386L412 22V600H0Z", "#0b2142", edge, 3) +
    group(
      206,
      0,
      1,
      pair(
        () =>
          line(
            "M192 120V67L179 54V33L164 18H145V0M194 152V360L183 371V423L157 449H143",
            edge,
            3,
          ) + dot(143, 449, 5, ink, edge, 3),
      ),
    ) +
    center(31, parts[n], 21, n ? mint : gold) +
    repeat(6, (i) =>
      box(94 + i * 38, 45, 34, 9, i < n ? mint : ink, 5, steel, 1),
    ) +
    box(33, 70, 346, 98, ink, 16, edge, 2) +
    txt(65, 131, a, 35) +
    txt(261, 131, "=", 34) +
    repeat(3, (i) => {
      const x = [97, 175, 287][i],
        filled = win || i !== 2;
      return (
        box(x, 83, 70, 72, filled ? colors[i] : glass, 11, colors[i], 2) +
        txt(
          x + 35,
          131,
          filled ? ["+", b, a + b][i] : "?",
          34,
          filled ? ink : gold,
        )
      );
    }) +
    (win
      ? box(22, 207, 368, 238, glass, 20, mint, 2) +
        center(258, "Circuit closed!  +10", 24, gold) +
        center(317, n + " of 6 circuits online", 21) +
        center(
          384,
          n === 6 ? "Power restored!" : "Next up · Ignition",
          26,
          mint,
        )
      : center(207, "Circuit " + (n + 1) + " of 6  ·  Fit the answer", 18) +
        repeat(3, (i) => {
          const x = 82 + i * 124,
            c = colors[i];
          return (
            txt(x, 245, ["SIGN", "NUMBER", "ANSWER"][i], 15, c) +
            repeat(3, (j) => {
              const selected = i === 0 ? j === 1 : i === 1 && j === 0;
              return group(
                x,
                295 + j * 79,
                1,
                repeat(4, (k) => box(-30 + k * 18, -37, 7, 74, gold, 2)) +
                  box(-47, -34, 94, 68, selected ? c : glass, 12, c, 2) +
                  txt(0, 12, values[i][j], 34, selected ? ink : c) +
                  (selected
                    ? line("M24 -21l5 5l8 -9", ink, 3)
                    : line("M-37 -23h7M30 23h7", c, 3)),
              );
            })
          );
        }) +
        repeat(3, (i) => {
          const x = 18 + i * 115,
            w = i === 2 ? 146 : 106;
          return (
            box(
              x,
              504,
              w,
              68,
              i === 2 ? ink : glass,
              16,
              i === 2 ? steel : ice,
              2,
            ) +
            txt(
              x + w / 2,
              545,
              ["Undo", "Reset", "Submit"][i],
              20,
              i === 2 ? soft : ice,
            )
          );
        }))
  );
}
function phone(n, t) {
  return (
    box(10, 7, 308, 66, glass, 16, steel, 2) +
    txt(27, 36, "Reactor Repair", 21, mint, "start") +
    txt(27, 60, "Level 4", 16, soft, "start") +
    txt(298, 36, n * 10 + " pts", 20, gold, "end") +
    txt(298, 60, n + " of 6 online", 15, soft, "end") +
    box(329, 7, 70, 66, glass, 17, steel, 2) +
    line("M356 28V52M372 28V52", ice, 6) +
    group(206, 234, 0.81, chamber(n, t)) +
    group(0, 81, 1, clock(n, t, n === 5)) +
    group(0, 329, 1, deck(n))
  );
}
function strip() {
  return [24, 10, 3, 0]
    .map((t, i) =>
      group(
        0,
        i * 229,
        1,
        group(206, 142, 0.71, chamber(2, t)) +
          group(0, 5, 1, clock(2, t)) +
          box(0, 226, 412, 3, steel),
      ),
    )
    .join("");
}
const frames = new Map();
function add(id, art) {
  const html =
    '<!doctype html><meta charset="utf-8"><style>body{margin:0}svg{display:block;font:900 16px "Arial Black",Arial,sans-serif;stroke-linejoin:round;stroke-linecap:round}</style>' +
    '<svg width="720" height="1600" viewBox="0 0 412 ' +
    (412 * 1600) / 720 +
    '">' +
    defs +
    materials +
    box(0, 0, 412, 916, ink) +
    art +
    `</svg><script>document.querySelectorAll("canvas").forEach(${combustion})</script>`;
  writeFileSync(id + ".html", html, { flag: "wx" });
  frames.set(id, [720, 1600]);
}
try {
  [3, 11, 17, 22, 25, 28, 36].forEach((t, n) =>
    add(n === 5 ? "countdown" : "stage-" + Math.min(n + 1, 6), phone(n, t)),
  );
  add("meltdown", strip());

  const comparison = ["stage-1", "meltdown"]
    .map((id, i) => {
      const old = execFileSync("git", [
        "show",
        "5a004dd:docs/mockups/reactor-meltdown/" + id + ".png",
      ]).toString("base64");
      return ["data:image/png;base64," + old, id + ".png"]
        .map(
          (src) =>
            '<div><img src="' +
            src +
            '" style="margin-top:-' +
            (i ? 1305 : 237) +
            'px"></div>',
        )
        .join("");
    })
    .join("");
  writeFileSync(
    "before-after.html",
    "<!doctype html><style>body{margin:0;background:#080e32;color:#52ffeb;font:bold 28px Arial;text-align:center;display:grid;grid-template-columns:720px 720px;column-gap:4px;row-gap:14px}div{height:333px;overflow:hidden;background:#080e32}div:nth-last-child(-n+2){height:290px}b{padding:16px}</style><b>BEFORE</b><b>AFTER</b>" +
      comparison,
    { flag: "wx" },
  );
  frames.set("before-after", [1444, 732]);
  await capture(frames);
} finally {
  for (const id of frames.keys()) unlinkSync(id + ".html");
}
