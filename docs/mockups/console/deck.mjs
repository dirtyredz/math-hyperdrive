import { box, dot, group, line, path, repeat } from '../gallery/art.mjs'
import {
  canopy,
  field,
  glow,
  gradient,
  label,
  metal,
  mirror,
  paint,
  prompt,
  screw,
  shield,
} from './panels.mjs'

const materials = (deep) =>
  '<defs>' +
  gradient(
    'alloy',
    deep
      ? '94c2e4 395577 182840 0b1524 030710'
      : 'f4f5ed a6afbb 798493 485364 242a34',
  ) +
  gradient('edge', 'faffff afbfd2 526176 1e2531 0a101b 000205 253341') +
  gradient(
    'face',
    deep ? '284360 0c1728 050911 142942' : '94a3b6 536072 313946 141b24',
  ) +
  gradient(
    'tube',
    deep ? '000612 071d36 0c3450 061427' : '040b0e 0d2428 092226 041115',
  ) +
  gradient('lens', deep ? 'e8ffff 5dfbff 098db9' : 'fffaca ffb552 c55313') +
  gradient('reflection', 'c5ecff29 9bcaff03 92ceff10') +
  '<filter id="cast" x="-50%" y="-50%" width="200%" height="200%"><feDropShadow dx="0" dy="7" stdDeviation="5" flood-color="#000" flood-opacity=".94"/></filter></defs>'
const cast = (s) => '<g filter="url(#cast)">' + s + '</g>'
function lamps(x, y, n, step) {
  return group(
    x,
    y,
    1,
    box(-6, -6, n * step - step + 12, 13, '#030608', 3, '#ffffff40') +
      repeat(n, (i) =>
        group(
          step * i,
          0,
          1,
          dot(0, 0, 4, paint('rim')) +
            dot(0, 0, 3.5, '#06080a') +
            (i % 4 === 2
              ? dot(0, 0, 2.7, '#482d24')
              : glow(dot(0, 0, 2.7, i % 5 === 1 ? '#a3fff1' : paint('lens')))),
        ),
      ),
  )
}
function scanner(right, c) {
  const scope = right
    ? path('M-29 0A29 29 0 0 1 29 0Z', '#71cdff38') +
      line('M-33 0H33M-17 -5H-5L0 0L5 -5H17', c, 1.8) +
      repeat(7, (i) =>
        line(`M-${i % 2 ? 10 : 5} ${(i - 3) * 6}h${i % 2 ? 20 : 10}`, c, 1),
      )
    : repeat(3, (i) => dot(0, 0, 10 + i * 9, 'none', c + '80')) +
      line('M0 -29V29M-29 0H29', c + '99', 0.8) +
      path('M0 0L-5 -28A28 28 0 0 1 24 -14Z', c + '55') +
      glow(
        line('M0 0L24 -14', c, 1.4) +
          dot(14, -12, 2, c) +
          dot(-8, -5, 1.7, c) +
          dot(-16, 13, 2, c),
      )
  return (
    box(-45, -45, 90, 90, paint('edge'), 10, '#03060a', 3) +
    box(-40, -40, 80, 80, paint('tube'), 7, '#03080e', 4) +
    dot(0, 0, 33, '#08384566', c + '80') +
    repeat(36, (i) => group(0, 0, 1, line('M0 -33v3', c, 1), i * 10)) +
    group(0, 0, 1, scope, right ? -14 : 0) +
    box(-38, -38, 76, 76, paint('scan'), 6) +
    path('M-37 -34H36L-36 -4Z', paint('reflection'))
  )
}

function wings(deep, c) {
  const wall = deep
    ? 'M0 10L97 86L135 242L97 350H0Z'
    : 'M0 54L96 88L137 220L112 350H0Z'
  return (
    mirror(
      metal(wall, 'alloy') +
        path(
          deep ? 'M0 29L86 95L92 192L0 138Z' : 'M0 69L87 101V188L0 165Z',
          paint('dark'),
        ) +
        group(
          12,
          deep ? 63 : 96,
          1,
          repeat(6, (i) =>
            group(
              0,
              i * 11,
              1,
              line('M-8 0L26 12', '#8599ae', 6) +
                line('M-8 -2L26 10', '#030712', 6),
            ),
          ),
        ) +
        metal(
          deep
            ? 'M0 130L112 199L123 222L0 168Z'
            : 'M0 154L109 187L130 202L0 176Z',
          'edge',
        ) +
        path('M0 166L123 208L104 350H0Z', paint('face')) +
        line('M0 173L116 211M0 309L104 338', '#070d15', 4) +
        line('M0 176L116 214M0 312L104 341', '#a1b8cb', 1) +
        group(13, deep ? 30 : 69, 1, lamps(0, 0, 3, 10), deep ? 38 : 20) +
        group(10, 287, 1, lamps(0, 0, 6, 12), 17) +
        repeat(9, (i) =>
          line(`M${i * 11} ${322 + i * 3}l-11 33`, '#040812', 5),
        ),
    ) +
    [false, true]
      .map(
        (right) =>
          `<g transform="matrix(.78 ${right ? -0.24 : 0.24} ${right ? 0.055 : -0.055} .84 ${right ? 370 : 42} 240)">${cast(scanner(right, c))}</g>`,
      )
      .join('')
  )
}

function towers(deep, c) {
  const head = deep ? 0 : 16
  const tower =
    metal('M0 15L15 0H49L63 19V153L48 177H0Z', 'alloy') +
    path('M48 1L63 19V152L48 177Z', paint('dark')) +
    path('M0 15L15 0H49L41 15Z', paint('edge')) +
    metal('M0 15H42L48 177H-6Z', 'face') +
    line('M-6 177L0 15H42L48 177', '#cbd9ef', 1.2) +
    box(4, 22, 34, 145, paint('rim'), 6) +
    box(6, 24, 30, 141, '#03070b', 5) +
    group(
      21,
      40,
      0.86,
      path(shield, c) + path('M0 -8V8Q7 3 7 -1V-6Z', '#0007'),
    ) +
    repeat(3, (i) =>
      group(
        11,
        58 + i * 35,
        1,
        box(0, 0, 20, 31, i ? '#124c50' : '#222936', 2) +
          repeat(5, (j) =>
            i
              ? glow(box(2, 2 + j * 5.7, 16, 4.2, paint('lens'), 1))
              : box(2, 2 + j * 5.7, 16, 4.2, '#3b4452', 1),
          ),
      ),
    ) +
    screw(21, 9, 3)
  return mirror(group(deep ? 42 : 49, head, 1, cast(tower)))
}

function counters(c) {
  return (
    line('M0 -22V22', c + '55', 1) +
    [-1, 1]
      .map((side) =>
        group(
          47 * side,
          0,
          1,
          label(0, -9, side < 0 ? 'SCORE' : 'LEVEL', 11, c) +
            label(0, 19, side < 0 ? '040' : '40', 26, '#f6ffff', 2),
        ),
      )
      .join('')
  )
}
function center(deep, c, scale) {
  const upright = (y, s) =>
    `<g transform="translate(0 ${y}) scale(1 ${1 / scale}) translate(0 -${y})">${s}</g>`
  const inset = deep ? 63 : 39
  const height = deep ? 183 : 138
  const surround =
    metal(`M107 ${inset}H305L341 350H71Z`, 'alloy') +
    mirror(
      path(`M107 ${inset}L107 ${inset + 15}L91 350H71Z`, paint('edge')) +
        line('M109 188L94 350', '#080e19', 3),
    ) +
    group(
      0,
      inset,
      1,
      box(94, 0, 224, height, paint('edge'), 15, '#00050d', 3) +
        box(99, 7, 214, height - 12, paint('face'), 12, '#92a1b7') +
        box(103, 14, 206, height - 24, '#01060a', 10, '#697986') +
        box(107, 19, 198, height - 34, paint('tube'), 7) +
        box(107, 19, 198, height - 34, paint('scan'), 7) +
        path('M108 25Q109 19 115 19H295L108 85Z', paint('reflection')) +
        (deep
          ? group(206, 52, 1, counters(c)) + line('M118 83H294', c + '66', 1)
          : '') +
        upright(deep ? 124 : 70, prompt(206, deep ? 117 : 63, 27, c)) +
        mirror(line(`M115 39V28H126M115 ${height - 36}v11h11`, c, 1.6)),
    ) +
    (deep
      ? ''
      : group(
          206,
          251,
          1,
          box(-102, -36, 204, 74, paint('edge'), 9) +
            box(-98, -32, 196, 65, '#040912', 6) +
            box(-94, -29, 188, 59, paint('tube'), 5) +
            counters(c),
        )) +
    group(206, deep ? 270 : 195, 1, lamps(-84, 0, 15, 12)) +
    group(
      206,
      deep ? 305 : 314,
      1,
      metal('M-103 -15H103L125 40V70H-125V40Z', 'face') +
        line('M-125 40L-103 -15H103L125 40', '#bfccda', 1.5) +
        repeat(5, (i) =>
          line(`M-${87 + i * 4} ${i * 11}h${174 + i * 8}`, '#030914', 7),
        ) +
        metal('M-50 -14H50L32 55H-32Z', 'edge') +
        glow(path('M0 -4L21 21L0 11L-21 21Z', c)) +
        screw(-94, -6, 3) +
        screw(94, -6, 3),
    )
  return cast(surround)
}
export function deck(h, deep) {
  const c = deep ? '#72f6ff' : '#ffcb80'
  const y = h * 0.6
  return (
    field(h) +
    materials(deep) +
    canopy(y + 278, deep ? 1 : 0) +
    mirror(
      group(
        0,
        y,
        1,
        metal('M0 -133L19 -74L81 38L63 74L0 -29Z', 'alloy') +
          path('M0 -111L12 -70L66 34L52 36L0 -43Z', '#090f18') +
          glow(line('M6 -75L42 1', c, 2)) +
          screw(10, -40),
      ),
    ) +
    `<g transform="translate(0 ${y}) scale(1 ${(h - y) / 350})">` +
    path('M0 99L91 27H321L412 99V350H0Z', '#070d14') +
    metal('M75 50L116 17H296L337 50L360 350H52Z', 'face') +
    (deep
      ? metal('M107 63L133 17H279L305 63Z', 'edge') +
        path('M116 60L138 22H274L296 60Z', '#020913') +
        mirror(
          path('M116 60L138 22H151L140 60Z', paint('face')) +
            glow(line('M128 54L142 26', c, 1.5)),
        ) +
        repeat(6, (i) =>
          line(
            `M${153 - i * 1.8} ${25 + i * 6}h${106 + i * 3.6}`,
            '#2e425a',
            2,
          ),
        )
      : metal('M96 38L121 17H291L316 38Z', 'edge') +
        mirror(
          repeat(6, (i) => line(`M${126 + i * 9} 21l-6 10`, '#101923', 5)),
        ) +
        screw(206, 26)) +
    wings(deep, c) +
    towers(deep, c) +
    center(deep, c, (h - y) / 350) +
    '</g>'
  )
}
