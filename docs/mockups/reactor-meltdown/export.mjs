import { writeFileSync, unlinkSync } from "node:fs";
import { capture } from "../capture.mjs";
import {
  defs,
  box,
  dot,
  group,
  line,
  path,
  repeat,
  txt,
  use,
  ink,
  ice,
  mint,
  hot,
  soft,
  gold,
} from "../gallery/art.mjs";

process.chdir(import.meta.dirname);
const glass = "url(#glass)",
  shell = "url(#shell)",
  brass = "url(#brass)",
  aqua = "url(#aqua)",
  steel = "#667aca";
const glow = "url(#glow)",
  heat = "url(#heat)",
  orange = "#ff8742";
const center = (y, t, size, c = ice) => txt(206, y, t, size, c);
const pair = (f) =>
  [-1, 1]
    .map((k) => '<g transform="scale(' + k + ' 1)">' + f(k) + "</g>")
    .join("");
const fracture = "M-5 -18L4 -7L-3 0L6 6L-2 19M-3 0L-15 3L-20 10";
function crack(x, y, s = 1, r = 0) {
  return group(x, y, s, line(fracture, ink, 7) + line(fracture, hot, 2), r);
}
function rail(fixed) {
  const half =
    path(
      "M-110 -77L-80 -100H-12L-2 -86L-16 -73L-5 -60L-15 -44H-85L-110 -59Z",
      steel,
      ink,
      5,
    ) +
    box(-104, -82, 79, 23, 7, ink) +
    repeat(4, (i) => box(-96 + i * 17, -76, 11, 11, i === 2 ? steel : hot, 2)) +
    line("M-12 -97L-3 -86L-17 -73L-6 -60L-15 -46", orange, 3);
  if (!fixed)
    return (
      group(-2, 3, 1, half, -4) +
      '<g transform="scale(-1 1)">' +
      group(-3, 0, 1, half, 6) +
      "</g>" +
      crack(0, -71, 0.65)
    );
  return (
    path(
      "M-110 -77L-80 -100H80L110 -77V-59L85 -40H-85L-110 -59Z",
      shell,
      ink,
      5,
    ) +
    box(-110, -82, 220, 24, glass, 10, ink, 5) +
    repeat(11, (i) => box(-99 + i * 18.6, -76, 12, 12, mint, 3)) +
    box(-73, -110, 146, 19, brass, 8, ink, 5) +
    repeat(7, (i) => group(-60 + i * 19, -101, 1, line("M0 7L10 -7", ink, 7)))
  );
}
function coil(fixed) {
  const pipe = fixed
    ? "M88 -82H110L138 -54V54L110 82H88"
    : "M88 -82H110L138 -54V-28M138 30V54L110 82H88";
  return (
    line(pipe, ink, 32) +
    line(pipe, fixed ? shell : steel, 21) +
    line(pipe, fixed ? mint : hot, 7) +
    repeat(5, (i) =>
      !fixed && i === 2
        ? ""
        : group(
            138,
            (i - 2) * 20,
            1,
            box(-21, -7, 42, 14, fixed ? brass : "#a34a60", 5, ink, 4),
            fixed ? 0 : (i - 2) * 11,
          ),
    ) +
    (fixed
      ? dot(138, 0, 41, glow) + dot(138, 0, 6, ice)
      : group(138, 0, 1, line("M0 -12L-6 -1H5L-1 12", gold, 3)))
  );
}
function core(n) {
  const live = n === 6,
    sealed = n >= 5,
    power = live ? mint : sealed ? gold : hot;
  return (
    box(-89, -65, 178, 130, 13, glass, ink, 6) +
    pair(() => box(68, -49, 14, 98, sealed ? aqua : "#a34a60", 5, ink, 3)) +
    dot(0, 0, 92, sealed ? glow : heat) +
    repeat(3, (i) =>
      group(
        0,
        0,
        1,
        '<ellipse rx="64" ry="19" fill="none" stroke="' +
          power +
          '" stroke-width="2.5"/>',
        i * 60,
      ),
    ) +
    dot(
      0,
      0,
      live ? 39 : 33,
      live ? aqua : sealed ? brass : "url(#orange)",
      ice,
      3,
    ) +
    (live
      ? path("M8 -32L-19 4H-3L-10 30L19 -6H3Z", ink)
      : sealed
        ? line("M0 -19V-2M-10 -12A16 16 0 1 0 10 -12", ink, 6)
        : line("M0 -15V4", ink, 8) + dot(0, 16, 4, ink)) +
    (sealed ? "" : crack(-47, -13, 1.7, -24) + crack(51, 17, 1.45, 140))
  );
}
function blast() {
  return (
    repeat(22, (i) =>
      group(
        0,
        0,
        1,
        path(
          "M-8 25L0 " + (78 + ((i * 41) % 98)) + "L8 25Z",
          i % 2 ? orange : gold,
        ),
        i * 16.36,
      ),
    ) +
    repeat(12, (i) =>
      group(
        0,
        0,
        1,
        dot(
          0,
          64 + ((i * 23) % 35),
          24 + ((i * 13) % 22),
          "url(#orange)",
          ink,
          3,
        ),
        30 * i,
      ),
    ) +
    dot(0, 0, 103, heat) +
    repeat(11, (i) =>
      group(
        0,
        0,
        1,
        path("M-24 20L0 " + (68 + ((i * 29) % 50)) + "L24 20Z", gold),
        i * 32.73,
      ),
    ) +
    dot(0, 0, 60, gold) +
    dot(0, 0, 45, ice) +
    repeat(10, (i) =>
      group(
        0,
        0,
        1,
        group(
          0,
          125 + ((i * 13) % 31),
          1,
          box(-13, -7, 26, 14, i % 2 ? shell : brass, 3, ink, 3),
          i * 43,
        ),
        i * 36 + 13,
      ),
    )
  );
}
function chamber(n, t) {
  const danger = t <= 5,
    warm = t <= 12,
    live = n === 6;
  return (
    pair(
      (k) =>
        line("M24 -160V160M145 155V75L181 39V0H220", steel, 9) +
        line("M24 -160V160M145 155V75L181 39V0H220", live ? mint : soft, 3) +
        repeat(6, (i) =>
          group(0, i * 21, 1, line("M169 -51L208 -70", "#304578", 10)),
        ) +
        (warm
          ? dot(175, -78, 64, heat) +
            dot(175, -78, 12, hot, ink, 4) +
            dot(172, -81, 5, ice) +
            line("M150 -98l-6 -7M175 -104v-10M199 -98l5 -7", gold, 4)
          : "") +
        (danger ? group(184, k * 22, 1, crack(0, 0, 1.7, 13)) : ""),
    ) +
    dot(0, 0, 194, warm ? heat : glow) +
    pair((k) => coil(n >= (k === -1 ? 1 : 2))) +
    core(n) +
    rail(n >= 4) +
    group(0, 0, 1, rail(n >= 3), 180) +
    (t === 0
      ? '<g transform="scale(1.28 .64)">' + blast() + "</g>"
      : warm
        ? pair((k) =>
            group(
              0,
              k * 6,
              1,
              (danger
                ? line(
                    "M76 -26L98 -6L89 10L110 32L123 19L147 39L158 28L186 54",
                    gold,
                    5,
                  ) +
                  line(
                    "M76 -26L98 -6L89 10L110 32L123 19L147 39L158 28L186 54",
                    ice,
                    2,
                  ) +
                  group(
                    103,
                    72,
                    1.4,
                    path(
                      "M-12 15Q-26 1 -9 -21L-6 -6Q5 -15 0 -39Q30 -9 13 14Z",
                      "url(#orange)",
                      ink,
                      2,
                    ) + path("M-6 14L2 -8L8 14Z", gold),
                  )
                : "") +
                repeat(danger ? 14 : 5, (i) =>
                  group(
                    80 + ((i * 31) % 110),
                    ((i * 47) % 185) - 93,
                    1,
                    line("M0 0l6 -5", i % 2 ? gold : ice, 3),
                    i * 23,
                  ),
                ),
            ),
          )
        : live
          ? pair(
              () =>
                use("star", 110, -42, 1.4) +
                use("star", 165, 62, 1) +
                use("star", 74, 30, 0.8),
            )
          : "")
  );
}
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
    '<defs><radialGradient id="heat"><stop stop-color="#ff4737"/><stop offset="1" stop-color="#ff5064" stop-opacity="0"/></radialGradient></defs>' +
    box(0, 0, 412, 916, ink) +
    art +
    "</svg>";
  writeFileSync(id + ".html", html, { flag: "wx" });
  frames.set(id, [720, 1600]);
}
try {
  [3, 11, 17, 22, 25, 28, 36].forEach((t, n) =>
    add(n === 5 ? "countdown" : "stage-" + Math.min(n + 1, 6), phone(n, t)),
  );
  add("meltdown", strip());
  await capture(frames);
} finally {
  for (const id of frames.keys()) unlinkSync(id + ".html");
}
