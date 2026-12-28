import { rail, coil, crack } from "./metal.mjs";
import {
  box,
  dot,
  group,
  line,
  path,
  repeat,
  use,
  ink,
  ice,
  mint,
  hot,
  soft,
  gold,
} from "../gallery/art.mjs";
const glass = "url(#glass)",
  brass = "url(#brass)",
  aqua = "url(#aqua)",
  steel = "#667aca";
const glow = "url(#glow)",
  heat = "url(#heat)";
export const pair = (f) =>
  [-1, 1]
    .map((k) => '<g transform="scale(' + k + ' 1)">' + f(k) + "</g>")
    .join("");
function core(n) {
  const live = n === 6,
    sealed = n >= 5,
    power = live ? mint : sealed ? gold : hot;
  return (
    box(-89, -65, 178, 130, 13, glass, "url(#silver)", 6) +
    path("M-84 -44H76L-25 41H-84Z", "#c0eaff16") +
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
      live ? aqua : sealed ? brass : "url(#lens)",
      ice,
      3,
    ) +
    (live
      ? path("M8 -32L-19 4H-3L-10 30L19 -6H3Z", ink)
      : sealed
        ? line("M0 -19V-2M-10 -12A16 16 0 1 0 10 -12", ink, 6)
        : line("M0 -15V4", ink, 8) + dot(0, 16, 4, ink)) +
    (sealed ? "" : crack(-47, -13, 1.25, -24) + crack(51, 17, 1.19, 140))
  );
}
function plume(blast) {
  return (
    '<foreignObject x="-220" y="-120" width="440" height="240"><canvas xmlns="http://www.w3.org/1999/xhtml" width="880" height="480" style="width:440px;height:240px" data-mode="' +
    (blast ? "blast" : "fire") +
    '"></canvas></foreignObject>'
  );
}
export function backing(n, t) {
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
    ) + dot(0, 0, 194, warm ? heat : glow)
  );
}
export function machinery(n) {
  return (
    pair((k) => coil(n >= (k === -1 ? 1 : 2))) +
    core(n) +
    rail(n >= 4) +
    group(0, 0, 1, rail(n >= 3), 180) +
    (n === 6
      ? pair(
          () =>
            use("star", 110, -42, 1.4) +
            use("star", 165, 62, 1) +
            use("star", 74, 30, 0.8),
        )
      : "")
  );
}
export function effect(t) {
  return t <= 5
    ? plume(t === 0)
    : t <= 12
      ? pair((k) =>
          repeat(18, (i) =>
            group(
              80 + ((i * 31) % 110),
              ((i * 47 + k * 11) % 185) - 93,
              1,
              dot(0, 0, 5, heat) + line("M0 0l2 -4", i % 2 ? gold : ice, 1),
              i * 23,
            ),
          ),
        )
      : "";
}
export function chamber(n, t) {
  return backing(n, t) + machinery(n) + effect(t);
}
