import { box, dot, group, line, path, repeat, txt } from '../gallery/art.mjs'
import { flightScreen } from '../gallery/flight/flight.mjs'

const paint = (id) => 'url(#' + id + ')'
const mirror = (s) =>
  s + '<g transform="translate(412 0) scale(-1 1)">' + s + '</g>'
const label = (x, y, t, z = 11, c = '#d4dfe3', spacing = 1.3) =>
  txt(x, y, t, z, c, 'middle', `font-weight="700" letter-spacing="${spacing}"`)
const gradient = (id, list, radial = false) => {
  const tag = radial ? 'radialGradient' : 'linearGradient'
  return (
    `<${tag} id="${id}" ${radial ? '' : 'x2="0" y2="1"'}>` +
    list
      .split(' ')
      .map(
        (stop, i, a) =>
          `<stop offset="${i / (a.length - 1)}" stop-color="#${stop}"/>`,
      )
      .join('') +
    `</${tag}>`
  )
}
const defs =
  '<defs>' +
  gradient('sky', '03060d 101c32 132c40 050913') +
  gradient('haze', '79c4f795 4178be45 19387700', true) +
  gradient('world', '020915 08192c 0c263e 153f58 286487 75bfdb c5faff', true) +
  gradient('rim', 'e1f5ff 728496 252c34 090e15 3a4852 83939b') +
  gradient('dark', '445564 19242c 10171e 06090b') +
  gradient('lip', '9eafbb 424f59 192128 050709 010304') +
  gradient('steel', '667480 38434d 29323a 14191f') +
  gradient('bronze', '998d7a 655f55 49443d 27231f') +
  gradient('ochre', 'dfab60 a06028 794216 422416') +
  gradient('screen', '03080a 10252a 091518') +
  gradient('glass', '1d3b4d 0a2031 05121c 081e2a') +
  gradient('light', 'd1faff b0e9ff66 68caff00', true) +
  `<filter id="dust"><feTurbulence baseFrequency=".55" numOctaves="3" seed="23" stitchTiles="stitch"/></filter>
<pattern id="grain" width="100" height="100" patternUnits="userSpaceOnUse"><rect width="100" height="100" filter="url(#dust)" opacity=".24"/></pattern>
<pattern id="scan" width="4" height="3" patternUnits="userSpaceOnUse"><path d="M0 0H4" stroke="#9effbc" opacity=".1"/></pattern>
<filter id="bloom" x="-60%" y="-60%" width="220%" height="220%"><feGaussianBlur stdDeviation="3"/></filter></defs>`
const glow = (s) => '<g opacity=".48" filter="url(#bloom)">' + s + '</g>' + s
const metal = (d, id) => path(d, paint(id)) + path(d, paint('grain'))
const screw = (x, y, r = 4) =>
  group(
    x,
    y,
    r / 4,
    dot(0, 1, 4.6, '#ffffff38') +
      dot(0, 0, 4.6, '#05070b') +
      dot(0, 0, 3.6, paint('rim')) +
      line('M-2.6 0H2.6', '#060b11', 1.4),
    (x * y) % 150,
  )
const shade = (x, y, w, h, c) =>
  box(x - 2, y - 2, w + 4, h + 5, '#000', 3, '#ffffff42', 1) +
  box(x, y, w, h, c, 2) +
  path(`M${x} ${y}h${w * 0.53}l${-h * 0.66} ${h}H${x}Z`, '#c5ebff0b')
const shield = 'M0 -11L10 -8V0Q9 7 0 12Q-9 7 -10 0V-8Z'
const glyph = (x, y, s, c, on) =>
  group(
    x,
    y,
    s,
    on
      ? glow(path(shield, c) + path('M0 -8V8Q7 3 7 -1V-6Z', '#0004'))
      : line(shield, '#a09688', 1.5) + line('M-9 10L9 -10', '#eb8663', 2),
  )
const prompt = (x, y, size, c) =>
  glow(
    label(x, y, 'f(x) = 9x − 9', size, c, 0) +
      label(x, y + size * 1.22, 'Find f(−9)', size, '#f1fff7', 0),
  )

function field(h) {
  const f = h - 246
  const original = flightScreen(h, 'flight-long')
  const wave = original.slice(
    original.indexOf('<g data-flight="incoming"'),
    original.indexOf(`<g transform="translate(0 ${f})`),
  )
  if (!wave.endsWith('</g>') || !wave.includes('−99'))
    throw Error('Check flight layer markup')
  return (
    defs +
    original.match(/<linearGradient id="ore".*?<\/linearGradient>/)[0] +
    box(0, 0, 412, h, paint('sky')) +
    dot(360, 140, 280, paint('haze')) +
    dot(-20, f * 0.85, 230, paint('haze')) +
    repeat(235, (i) =>
      dot(
        (i * 137.63) % 412,
        (i * i * 37.23) % f,
        0.25 + (i % 8) * 0.095,
        i % 4 ? '#d4eeffb0' : '#ffe5cc',
      ),
    ) +
    repeat(12, (i) =>
      group(
        (i * 83) % 410,
        75 + ((i * 171.6) % (f - 100)),
        0.5 + (i % 3) * 0.24,
        dot(0, 0, 6, paint('light')) + line('M-5 0H5M0 -7V7', '#defaff', 0.6),
      ),
    ) +
    group(
      432,
      34,
      1,
      dot(0, 0, 154, paint('haze')) +
        dot(0, 0, 124, paint('world')) +
        dot(8, -7, 127, '#020712b5') +
        line('M-124 0A124 124 0 0 0 0 124', '#e9fcff', 1),
      -6,
    ) +
    group(0, -7, 1, '<g font-weight="900">' + wave + '</g>')
  )
}

function canopy(h, k) {
  const y = h - 246
  const c = ['#ffce8a', '#a1efff', '#ffbd69'][k]
  const arch = [
    'M-5 135L27 63L93 20H206',
    'M-5 202Q9 25 143 12H206',
    'M-5 174L52 23H206',
  ][k]
  const post = `M-5 ${y - 168}L14 ${y - 86}L85 ${y + 25}`
  const rib = (d) =>
    line(d, '#00050b', 31) +
    line(d, paint(k === 2 ? 'bronze' : 'rim'), 26) +
    line(d, '#090e12', 18) +
    line(d, '#27323a', 11) +
    line(d, '#090d11', 6)
  return (
    mirror(
      rib(post) +
        rib(arch) +
        rib(`M-5 ${[135, 202, 174][k] - 3}V${y - 167}`) +
        screw(10, y - 82) +
        group(
          0,
          [135, 202, 174][k],
          1,
          metal('M0 -24H15L11 16H0Z', 'dark') + screw(6, -6, 3),
        ) +
        group(
          0,
          y - 168,
          1,
          metal('M0 -14H11L15 19H0Z', 'steel') + screw(6, 4, 3),
        ) +
        (k === 2 ? line('M3 151L41 51', '#bf7a34', 7) : '') +
        path(`M0 210V${y - 35}L20 ${y - 66}Z`, '#9bd8ff12'),
    ) +
    metal(
      'M0 0H412V53L351 47L327 32H310L294 51H118L102 32H0Z',
      k === 2 ? 'bronze' : 'dark',
    ) +
    line('M104 32L118 51H294L310 32', '#9eafba', 1) +
    shade(120, 6, 172, 36, '#02080c') +
    label(155, 30, '5 / 6', 16, '#ecf4f7') +
    line('M190 12V36', '#516471', 1) +
    glow(label(240, 30, '21.1 s', 17, c)) +
    screw(110, 18) +
    screw(302, 18) +
    box(351, 4, 46, 46, '#040608', 5, '#81909a', 1) +
    box(354, 7, 40, 39, paint('dark'), 3) +
    glow(line('M369 18V35M379 18V35', c, 5))
  )
}

function digits(x, y, value, c) {
  const segments = [
    'M2 1H14',
    'M15 3V14',
    'M15 18V29',
    'M2 31H14',
    'M1 18V29',
    'M1 3V14',
    'M2 16H14',
  ]
  return group(
    x,
    y,
    1,
    repeat(value.length, (i) =>
      group(
        i * 22,
        0,
        1,
        segments
          .map((d, j) =>
            line(
              d,
              { 0: '012345', 4: '1256' }[value[i]].includes(j) ? c : '#302720',
              2.7,
            ),
          )
          .join(''),
      ),
    ),
  )
}

function gauge() {
  const amber = '#ffc073'
  return group(
    206,
    176,
    1,
    dot(0, 2, 62, '#050607') +
      dot(0, 0, 60, paint('rim')) +
      dot(0, 0, 56, paint('dark')) +
      dot(0, 0, 50, '#081013', '#030507', 3) +
      repeat(31, (i) =>
        group(
          0,
          0,
          1,
          line(
            'M0 -47v' + (i % 10 ? 4 : 9),
            i < 4 ? '#f37653' : '#e4e5d8',
            i % 10 ? 1 : 2.5,
          ),
          i * 7 - 105,
        ),
      ) +
      repeat(4, (i) =>
        label(
          Math.sin(((i * 70 - 105) * Math.PI) / 180) * 31,
          4 - Math.cos(((i * 70 - 105) * Math.PI) / 180) * 31,
          i,
          11,
          '#fff',
        ),
      ) +
      group(0, 0, 1, path('M-3 8L0 -23L3 8Z', amber), 35) +
      dot(0, 0, 6, paint('rim')) +
      dot(0, 0, 4, '#101213') +
      label(0, 20, 'SHIELDS', 9) +
      repeat(3, (i) => glyph(-17 + 17 * i, 32, 0.55, amber, i < 2)) +
      path('M-48 0A48 48 0 0 1 34 -34L-45 17Z', '#e0f8ff12'),
  )
}
function avionics() {
  return (
    metal('M0 -60L83 -17H329L412 -60V248H0Z', 'lip') +
    mirror(
      line('M0 -56L82 -14H206', '#bdcfdb', 1) +
        line('M0 -41L80 0', '#030507', 8),
    ) +
    metal('M0 -16L38 0H374L412 -16V246H0Z', 'steel') +
    mirror(
      screw(10, 10) +
        screw(10, 104) +
        screw(10, 232) +
        repeat(7, (i) => line(`M${32 + i * 14} 220l-6 13`, '#07090c', 6)),
    ) +
    box(20, 2, 372, 111, '#06090c', 8) +
    box(22, 3, 368, 107, paint('rim'), 7) +
    box(24, 5, 364, 103, paint('dark'), 6) +
    shade(40, 15, 332, 82, paint('screen')) +
    mirror(screw(31, 15, 3) + screw(31, 95, 3)) +
    prompt(206, 48, 30, '#ffce88') +
    line('M0 118H412', '#0a0c0e', 3) +
    line('M0 120H412', '#8e999f', 1) +
    label(75, 145, 'SCORE', 12) +
    label(337, 145, 'LEVEL', 12) +
    mirror(shade(23, 155, 104, 47, '#100e0d')) +
    glow(
      digits(45, 162, '040', '#ffb65d') + digits(318, 162, '40', '#ffb65d'),
    ) +
    gauge()
  )
}

function panoramic() {
  const cyan = '#8befef'
  return (
    mirror(
      metal('M0 -90L88 15H206V246H0Z', 'dark') +
        line('M0 -89L89 16', '#99adbc', 2) +
        line('M0 -65L65 13', '#050709', 7),
    ) +
    metal('M0 246V195L19 6Q20 -5 34 -6H378Q392 -5 393 6L412 195V246Z', 'rim') +
    path(
      'M1 246V198L21 7Q22 -3 34 -3H378Q390 -3 391 7L411 198V246Z',
      '#04090f',
    ) +
    path('M9 214L30 8H382L403 214Z', paint('glass'), '#324a5a', 1) +
    mirror(
      line('M40 24H120M40 24L38 44', '#72c8d9', 1) +
        repeat(12, (i) =>
          line(
            `M${41 - i * 0.62} ${50 + i * 6}h${i % 5 ? 3 : 7}`,
            '#74bbcf',
            0.8,
          ),
        ),
    ) +
    label(206, 28, 'STAR MARSHAL IV', 11, cyan, 2.8) +
    prompt(206, 70, 33, cyan) +
    line('M30 130H382M133 143V196M279 143V196', '#436073', 1) +
    label(80, 155, 'SCORE') +
    label(206, 155, 'SHIELDS') +
    label(332, 155, 'LEVEL') +
    label(80, 192, '40', 32, '#f3ffff', 0) +
    label(332, 192, '40', 32, '#f3ffff', 0) +
    repeat(3, (i) => glyph(168 + i * 38, 181, 1.18, cyan, i < 2)) +
    path('M30 8H246L104 214H9ZM260 8H282L140 214H118Z', '#b7eaff09') +
    line('M38 9H374', '#c0f2ff96', 1) +
    metal('M0 226H412V246H0Z', 'dark') +
    mirror(
      line('M0 229H130L146 239H206', '#05080b', 4) +
        line('M0 230H130', '#92b0bc', 1),
    )
  )
}

function salvage() {
  const green = '#baffc8'
  const face = 'M0 0H412V246H0Z'
  return (
    metal('M0 -34L126 -14H286L412 -34V246H0Z', 'bronze') +
    mirror(
      line('M0 -31L126 -11H206', '#171311', 7) +
        line('M0 -27L126 -7H206', '#cbad81', 1) +
        repeat(6, (i) => line(`M${i * 20} ${-18 + i * 3}l9 7`, '#161719', 6)),
    ) +
    metal(face, 'bronze') +
    metal('M0 0H292V246H0Z', 'steel') +
    box(8, 8, 276, 148, '#07090a', 8) +
    box(10, 9, 272, 143, paint('lip'), 6) +
    box(17, 16, 258, 128, '#0c100e', 12) +
    box(23, 20, 246, 116, '#132f24', 17) +
    box(23, 20, 246, 116, paint('scan'), 17) +
    '<g font-family="Consolas,monospace">' +
    prompt(146, 69, 28, green) +
    '</g>' +
    path('M25 71V38Q25 22 42 22H248L219 30Q80 27 25 71Z', '#c4ebd51c') +
    mirror(screw(6, 5, 3)) +
    metal('M0 164H289V246H0Z', 'bronze') +
    line('M0 162H290M292 0V246', '#070805', 4) +
    screw(11, 176) +
    screw(277, 176) +
    screw(11, 233) +
    screw(277, 233) +
    label(79, 184, 'SCORE', 12, '#fff1d1') +
    label(213, 184, 'LEVEL', 12, '#fff1d1') +
    shade(28, 191, 102, 44, '#130f09') +
    shade(162, 191, 102, 44, '#130f09') +
    digits(49, 197, '040', '#ffd78d') +
    digits(194, 197, '40', '#ffd78d') +
    metal('M298 5H406V240H298Z', 'ochre') +
    box(306, 16, 92, 27, '#211c17') +
    label(352, 34, 'SHIELDS', 12, '#ffe9c9') +
    repeat(3, (i) =>
      group(
        352,
        74 + i * 52,
        1,
        box(-42, -23, 84, 46, '#ffdd9c71', 3) +
          box(-42, -25, 84, 46, '#191512', 3) +
          box(
            -38,
            -21,
            76,
            38,
            i < 2 ? '#6c4723' : '#302c27',
            2,
            '#050505',
            2,
          ) +
          (i < 2
            ? glow(box(-36, -19, 72, 34, '#ffc066', 2)) +
              path('M-35 -18H35V-10H-35Z', '#fff4c096') +
              path(shield, '#382514')
            : glyph(0, -2, 1, '', false)) +
          repeat(17, (j) => line(`M${-32 + 4 * j} -18v32`, '#130c071f', 0.7)),
      ),
    ) +
    screw(310, 227) +
    screw(394, 227) +
    repeat(6, (i) => line(`M${326 + i * 10} 221l-6 11`, '#211a13', 5)) +
    repeat(70, (i) =>
      line(
        `M${[298, 405, 291, 14, 278][i % 5]} ${(i * 59.6) % 244}l${(i % 7) - 3} ${i % 11}`,
        i % 3 ? '#ffe7c66e' : '#0c0b09aa',
        0.4 + (i % 3) * 0.55,
      ),
    )
  )
}
export function panel(h, k) {
  return (
    field(h) +
    canopy(h, k) +
    group(0, h - 246, 1, [avionics, panoramic, salvage][k]())
  )
}
export {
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
}
