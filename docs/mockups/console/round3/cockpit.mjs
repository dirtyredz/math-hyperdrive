import {
  box,
  defs,
  dot,
  group,
  ice,
  line,
  path,
  repeat,
  txt,
} from '../../gallery/art.mjs'
import { flightScreen } from '../../gallery/flight/flight.mjs'
import { gradient, mirror, paint, shield } from '../panels.mjs'

const dark = '#081331'
const word = (x, y, t, size, c = ice) =>
  txt(
    x,
    y,
    t,
    size,
    c,
    'middle',
    'font-family="Segoe UI, Arial" font-weight="700"',
  )
const lift = (s) => '<g filter="url(#lift)">' + s + '</g>'
const lit = (s) => '<g opacity=".6" filter="url(#halo)">' + s + '</g>' + s
function finish(g) {
  return (
    '<defs>' +
    gradient(
      'enamel',
      g
        ? 'ffe6c6 b99486 75566a 403651 242039'
        : 'ecfaff 9ebfff 587ad3 364f9d 213265',
    ) +
    gradient(
      'cap',
      g ? 'fff5de efc4a3 b18c84 665269' : 'f1fbff c5e2ff 89acf6 476abf',
    ) +
    gradient(
      'body',
      g ? '817182 484459 2f3149 1a1c31' : '879fec 4d69c0 344b97 18285a',
    ) +
    gradient('well', g ? '071428 163548 0a2034' : '060d32 182965 0c1741') +
    gradient('edge', '040c22 243152 95aecb') +
    gradient('cell', 'e3ffff 57ffea 14cde7 0a8fce') +
    `<filter id="lift" x="-60%" y="-50%" width="220%" height="210%"><feDropShadow dx="0" dy="6" stdDeviation="5" flood-color="#000923" flood-opacity=".75"/></filter>
<filter id="halo" x="-90%" y="-90%" width="280%" height="280%"><feGaussianBlur stdDeviation="3"/></filter></defs>`
  )
}

function view(h, g) {
  const src = flightScreen(h, 'flight-long')
  const top = src.indexOf('<rect x="78" y="16"')
  const start = src.indexOf('<g data-flight="incoming"')
  const end = src.indexOf(`<g transform="translate(0 ${h - 246})`)
  if (top < 0 || start < top || end < start)
    throw Error('Check flight screen layers')
  return (
    defs +
    src.slice(0, top) +
    (g ? box(0, 0, 412, h, '#100f3073') : '') +
    group(0, -7, 1, '<g font-weight="900">' + src.slice(start, end) + '</g>')
  )
}

function canopy(y, c) {
  const rail = `M-6 ${y + 20}V-10H206V25H113Q47 25 24 93Q13 125 13 170V${y - 173}Q13 ${y - 107} 85 ${y + 53}H-6Z`
  return (
    mirror(
      path(rail, paint('body'), dark, 6) +
        line(
          `M102 20Q10 31 9 159V${y - 173}Q9 ${y - 103} 73 ${y + 44}`,
          paint('cap'),
          4,
        ) +
        line('M9 93Q25 32 76 20', c, 3) +
        path(
          `M0 ${y - 132}Q9 ${y - 83} 83 ${y + 38}L45 ${y + 91}L0 ${y - 1}Z`,
          paint('enamel'),
          dark,
          3,
        ) +
        line(`M1 ${y - 96}L55 ${y + 19}`, dark, 10) +
        lit(line(`M6 ${y - 85}L39 ${y - 15}`, c, 3)),
    ) +
    lift(
      box(93, -26, 226, 85, paint('enamel'), 29) +
        box(99, -17, 214, 69, dark, 24) +
        box(104, -13, 204, 61, paint('well'), 20, '#8ec6ff66') +
        word(153, 33, '5 / 6', 21) +
        line('M200 12V38', '#8badda77', 1.6) +
        word(252, 33, '21.1 s', 21, c),
    ) +
    box(352, 7, 46, 46, paint('enamel'), 15, dark, 2) +
    box(356, 10, 38, 37, dark, 12) +
    line('M370 21v15M380 21v15', ice, 5)
  )
}

function shoulder(g) {
  return g
    ? path(
        'M8 63L34 18Q40 9 56 10H69Q79 10 87 23L111 65V219L48 230Z',
        paint('body'),
        dark,
        2,
      ) +
        path('M9 60L34 18Q40 9 56 10H69L78 53Z', paint('cap')) +
        repeat(4, (i) =>
          line('M' + (37 - i * 4) + ' ' + (19 + i * 7) + 'h31', '#473746', 4),
        )
    : path(
        'M13 64Q14 47 33 28Q47 11 65 23L98 60L89 200L56 230Q13 224 12 206Z',
        paint('body'),
        dark,
        2,
      ) + path('M15 57L38 29Q49 16 65 26L87 54L76 86Z', paint('cap'))
}

function tower(g) {
  const r = g ? 13 : 26
  return lift(
    shoulder(g) +
      box(9, 48, 66, 181, paint('enamel'), r) +
      box(12, 51, 60, 171, paint('body'), r - 2) +
      box(17, 57, 50, 158, paint('edge'), r - 4) +
      box(19, 59, 46, 153, dark, r - 5) +
      group(
        42,
        85,
        1.25,
        path(shield, paint('cell'), ice, 1.5) +
          path('M0 -8V8Q7 3 7 -1V-6Z', '#126ba377'),
      ) +
      repeat(3, (i) =>
        group(
          42,
          121 + i * 32,
          1,
          box(-17, -14, 34, 28, '#050c23', 8, '#526597', 1) +
            (i
              ? lit(box(-14, -11, 28, 22, paint('cell'), 6)) +
                line('M-9 -7H9', '#ffffffaa', 2)
              : box(-14, -11, 28, 22, '#273554', 6)),
        ),
      ),
  )
}

function wings(g, c, singleShield) {
  const left = g
    ? '<g transform="translate(-4 0) scale(.88 1)">' + tower(g) + '</g>'
    : tower(g)
  return (
    mirror(
      path('M-4 43L112 97L111 365H-4Z', paint('body'), dark, 4) +
        path('M-6 170L118 231L94 360H-6Z', paint('enamel'), dark, 3) +
        path('M-5 191L106 239L84 360H-5Z', paint('body')) +
        '<g transform="matrix(1 .34 -.08 1 39 270)">' +
        dot(0, 0, 34, paint('edge')) +
        dot(0, 0, 31, dark) +
        dot(0, 0, 26, paint('well'), c, 1) +
        repeat(12, (i) =>
          group(0, 0, 1, line('M0 -21v3', '#d0edff', 1.5), i * 30),
        ) +
        line('M-18 0H-7L0 6L7 0H18', c, 2) +
        dot(0, -4, 3, ice) +
        '</g>' +
        repeat(3, (i) => line(`M0 ${312 + 11 * i}l72 23`, dark, 6)),
    ) +
    (singleShield
      ? left +
        '<g transform="translate(412 0) scale(-1 1)">' +
        shoulder(g) +
        '</g>'
      : mirror(left))
  )
}

function display(r, c, y, h) {
  return (
    box(83, y, 246, h, paint('edge'), r) +
    box(87, y + 4, 238, h - 9, paint('well'), r - 4, c, 1.3) +
    path(
      `M100 ${y + 32}Q100 ${y + 11} 123 ${y + 11}H294Q310 ${y + 11} 312 ${y + 23}Z`,
      '#ffffff0d',
    )
  )
}

function housing(g, c, r) {
  return (
    (g
      ? path(
          'M57 232L67 80L117 16Q122 9 137 9H275Q290 9 295 16L345 80L355 232L309 338H103Z',
          paint('body'),
          dark,
          3,
        ) +
        path(
          'M73 80L117 16Q122 9 137 9H275Q290 9 295 16L339 80Z',
          paint('enamel'),
        ) +
        path('M102 64L132 16H280L310 64Z', dark) +
        repeat(6, (i) =>
          line(
            'M' + (138 - i * 4) + ' ' + (22 + i * 7) + 'h' + (136 + i * 8),
            '#62586a',
            3,
          ),
        ) +
        mirror(line('M119 27L99 54', c, 3))
      : path(
          'M74 81L101 31Q107 18 132 18H280Q305 18 311 31L338 81V332H74Z',
          paint('cap'),
          dark,
          2,
        ) +
        path('M99 53L117 28H295L313 53Z', dark) +
        lit(line('M146 35H266', c, 4))) +
    box(73, g ? 59 : 44, 266, g ? 270 : 285, paint('enamel'), r + 8) +
    box(76, g ? 65 : 50, 260, g ? 257 : 272, paint('body'), r + 6)
  )
}

function base(c) {
  return lift(
    path(
      'M58 360L80 321Q85 310 107 310H305Q327 310 332 321L354 360Z',
      paint('enamel'),
    ) +
      mirror(
        repeat(3, (i) => line(`M${98 - i * 5} ${322 + i * 10}h69`, dark, 5)),
      ) +
      path('M164 311H248L235 355H177Z', paint('body')) +
      lit(path('M206 318L225 340L206 332L187 340Z', c)),
  )
}

function center(g, c, sy) {
  const r = g ? 19 : 34
  const read = (y, t) =>
    `<g transform="translate(206 ${y}) scale(1 ${1 / sy})">${t}</g>`
  const prompt = read(
    g ? 205 : 118,
    word(0, -8, 'f(x) = 9x − 9', 32, g ? c : ice) +
      word(0, 31, 'Find f(−9)', 31, g ? ice : c),
  )
  const stats = read(
    g ? 114 : 246,
    line('M0 -29V29', '#a4ddff66', 1.5) +
      word(-55, -12, 'SCORE', 15, '#c7e3ff') +
      word(55, -12, 'LEVEL', 15, '#c7e3ff') +
      word(-55, 26, '040', 36, g ? ice : '#ffdc66') +
      word(55, 26, '40', 36),
  )
  return (
    lift(
      housing(g, c, r) +
        (g
          ? display(r, c, 73, 199) +
            line('M105 157H307', '#8dd8e46b', 1.5) +
            repeat(7, (i) => dot(161 + i * 15, 290, 4, i === 3 ? ice : c))
          : display(r, c, 59, 119) + display(r, c, 190, 111)) +
        prompt +
        stats,
    ) + base(c)
  )
}
export function cockpit(h, i) {
  return frame(h, i === 2, center)
}

export function frame(h, g, drawCenter, rightTower) {
  const c = g ? '#ffcd89' : '#62ffec'
  const y = h * 0.6,
    sy = (h - y) / 350
  return (
    view(h, g) +
    finish(g) +
    '<g stroke-linecap="round" stroke-linejoin="round">' +
    canopy(y, c) +
    `<g transform="translate(0 ${y}) scale(1 ${sy})">` +
    path('M0 64L104 31H308L412 64V350H0Z', dark) +
    wings(g, c, !!rightTower) +
    drawCenter(g, c, sy) +
    (rightTower ? rightTower(g, c, sy) : '') +
    '</g></g>'
  )
}

export { base, dark, display, housing, lift, lit, word }
