import {
  box,
  dot,
  path,
  line,
  group,
  repeat,
  ink,
  ice,
  mint,
  hot,
} from "../gallery/art.mjs";

function finish(id, colors, radial = false) {
  const type = radial ? "radialGradient" : "linearGradient";
  return (
    `<${type} id="${id}" ${radial ? "" : 'x2="0" y2="1"'}>` +
    colors
      .map(
        (c, i) =>
          `<stop offset="${i / (colors.length - 1)}" stop-color="${c}"/>`,
      )
      .join("") +
    `</${type}>`
  );
}
export const materials =
  "<defs>" +
  finish("alloy", [
    "#ecfaff",
    "#829de0",
    "#465799",
    "#263c78",
    "#617fc0",
    "#243569",
    "#131938",
  ]) +
  finish("silver", ["#fff", "#a7d8ff", "#4474c1", "#203b77", "#a4d3ff"]) +
  finish("copper", ["#ffeed2", "#d57a5a", "#793348", "#351f36", "#ef7954"]) +
  finish("gilt", ["#fffcc6", "#ffdf72", "#dd7821", "#833524", "#ffbe39"]) +
  finish("heat", ["#ffb743", "#ff5226ad", "#ff293000"], true) +
  finish("char", ["#070919", "#171328ee", "#371d30ab", "#31172400"], true) +
  finish("lens", ["#ffd173", "#ff7929", "#e52938"], true) +
  "</defs>";

export function crack(x, y, s = 1, r = 0) {
  const split =
    "M-5 -25L1 -15L0 -11L4 -8L-2 0L-1 3L6 6L4 10L6 12L-3 24L3 12L2 9L3 7L-4 2L-5 -1L1 -8L-2 -11L-1 -15Z";
  const branches =
    "M-3 0L-10 1L-13 5L-19 6L-26 15M-13 5L-16 3L-22 3M3 -8L8 -9L12 -14L19 -15M5 8L10 9L15 15";
  return group(
    x,
    y,
    s,
    group(1, 1, 1, path(split, "#ffb674") + line(branches, "#ff9a62", 0.8)) +
      path(split, "#100d21") +
      line(branches, ink, 1.6) +
      line("M-1 -14L2 -8L-4 0L-10 1M-2 2L4 7L3 10", hot, 0.9) +
      dot(-3, 0, 6, "url(#heat)"),
    r,
  );
}
function lamps(count, x, ok) {
  return repeat(count, (i) => {
    const p = x + i * 18.6,
      c = ok ? mint : i === 2 ? "#48537c" : hot;
    return (
      box(p, -76, 12, 12, c, 2, ink, 1) +
      box(p + 1, -75, 10, 3, "#ffffff77", 1) +
      dot(p + 6, -70, 13, ok ? "#41fff51c" : "#ff523d1f")
    );
  });
}
function torn(side) {
  const edge =
    side === 1
      ? "L-16 -95L-6 -86L-13 -84L-9 -80L-18 -74L-11 -69L-12 -64L-3 -57L-10 -56L-15 -44"
      : "L-8 -96L-13 -90L-4 -88L-10 -80L-6 -78L-15 -68L-9 -65L-12 -59L-5 -49L-17 -44";
  return group(
    -2,
    side * 2,
    1,
    path(
      "M-110 -77L-80 -100H-12" + edge + "H-85L-110 -59Z",
      "url(#alloy)",
      ink,
      3,
    ) +
      line("M-106 -77L-79 -98H-22", "#cbeaff", 1.7) +
      box(-103, -81, 78, 22, ink, 5, "#7794cb", 1) +
      lamps(4, -96, false) +
      dot(-11, -73, 44, "url(#char)") +
      path(
        "M-12 -100" + edge + "L-19 -53L-16 -65L-22 -72L-17 -85Z",
        "url(#copper)",
      ) +
      line("M-12 -100" + edge, "#ffab50", 1.6) +
      path("M-27 -91L-16 -84L-3 -92L-14 -89Z", "url(#silver)") +
      path("M-25 -54L-11 -66L-6 -63L-18 -61Z", "url(#copper)") +
      crack(-23, -71, 0.54, side * 34) +
      dot(-9, -74, 20, "url(#heat)"),
    side === 1 ? -4 : 6,
  );
}
export function rail(fixed) {
  if (!fixed)
    return (
      dot(0, -70, 38, "url(#char)") +
      line("M-25 -70Q-4 -88 4 -68T25 -73", "#d14c21", 3) +
      line("M-19 -67Q-3 -60 1 -54T18 -72", "#f99941", 1.3) +
      torn(1) +
      '<g transform="scale(-1 1)">' +
      torn(-1) +
      "</g>"
    );
  return (
    path(
      "M-110 -77L-80 -100H80L110 -77V-59L85 -40H-85L-110 -59Z",
      "url(#alloy)",
      ink,
      4,
    ) +
    box(-110, -82, 220, 24, ink, 10, "#8597de", 2) +
    lamps(11, -99, true) +
    box(-73, -110, 146, 19, "url(#gilt)", 8, ink, 3) +
    repeat(7, (i) => group(-60 + i * 19, -101, 1, line("M0 7L10 -7", ink, 6)))
  );
}
export function coil(fixed) {
  const pipe = fixed
    ? "M88 -82H110L138 -54V54L110 82H88"
    : "M88 -82H110L138 -54L135 -28M143 30L138 54L110 82H88";
  const c = fixed ? mint : hot;
  return (
    line(pipe, ink, 32) +
    line(pipe, "url(#silver)", 24) +
    line(pipe, "#23305d", 12) +
    line(pipe, c, 7) +
    line(pipe, ice, 2) +
    (fixed
      ? ""
      : dot(138, 0, 54, "url(#char)") +
        repeat(2, (i) =>
          group(
            138,
            0,
            1,
            path(
              "M-13 -31L-10 -9L-6 -16L-2 -6L2 -18L12 -12L11 -32Z",
              "url(#copper)",
              ink,
              2,
            ) +
              line("M-10 -9L-6 -16L-2 -6L2 -18L12 -12", "#ffc365", 1.6) +
              line("M4 -24Q-1 -8 9 -5L6 1", hot, 2) +
              dot(1, -11, 20, "url(#heat)"),
            i * 189,
          ),
        )) +
    repeat(5, (i) =>
      !fixed && i === 2
        ? ""
        : group(
            138,
            (i - 2) * 20,
            1,
            box(
              -21,
              -7,
              42,
              14,
              fixed ? "url(#gilt)" : "url(#copper)",
              4,
              ink,
              3,
            ) + line("M-16 -4H13", "#fff3c688", 1.4),
            fixed ? 0 : (i - 2) * 11,
          ),
    ) +
    (fixed ? dot(138, 0, 39, "url(#glow)") + dot(138, 0, 6, ice) : "")
  );
}
