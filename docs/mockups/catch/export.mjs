import { writeFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { capture } from '../capture.mjs'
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
} from '../gallery/art.mjs'
import { cadetDefs } from '../gallery/customize.mjs'
import { tempoDef } from '../gallery/sidekicks.mjs'
import { button, title } from '../gallery/screens.mjs'
import { badge } from '../gallery/players.mjs'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const glass = 'url(#glass)',
  brass = 'url(#brass)',
  aqua = 'url(#aqua)',
  shell = 'url(#shell)',
  steel = '#667aca'
const center = (y, t, z = 18, c = ice) => txt(206, y, t, z, c)
const pair = (f) => [-1, 1].map((k) => '<g transform="scale(' + k + ' 1)">' + f + '</g>').join('')
const panel = (y, h, c = steel) => box(22, y, 368, h, glass, 21, c, 2)
const medal = group(
  76,
  579,
  1,
  pair(path('M0 0L44 -16L35 2L0 10Z', brass, ink, 3)) +
    path('M0 -20L19 -10L15 9L0 21L-15 9L-19 -10Z', ink, gold, 3) +
    txt(0, 6, '★', 18, gold),
)
function hub() {
  return (
    sky(915) +
    line('M8 510V135L130 0M404 510V135L282 0', ink, 18) +
    line('M8 132L126 0M404 132L286 0', mint, 3) +
    center(50, title, 30, gold) +
    panel(76, 90, mint) +
    badge(0, 70, 121, 0.85) +
    txt(118, 116, 'Maya', 25, ice, 'start') +
    txt(118, 142, 'Kindergarten', 16, soft, 'start') +
    txt(365, 129, 'Switch ›', 19, mint, 'end') +
    dot(206, 286, 131, 'url(#glow)') +
    use('helmet', 206, 286, 1.54) +
    use('tempo', 344, 318, 0.91, 9) +
    path('M0 484L86 519H326L412 484V915H0Z', glass, ink, 6) +
    line('M0 493L86 528H326L412 493', steel, 6) +
    line('M128 528H284', mint, 4) +
    box(52, 395, 308, 94, ink, 22, steel, 5) +
    box(59, 402, 294, 80, aqua, 16, ice, 2) +
    group(
      102,
      442,
      0.64,
      path('M-40 34V-13L-19 -34H19L40 -13V34Z', glass, ink, 4) +
        line('M-26 -8H26M-26 4H26M-26 16H26', mint, 5),
    ) +
    txt(156, 432, 'CARGO HATCH', 14, ink, 'start') +
    txt(156, 461, 'Planet Catch ›', 22, ink, 'start') +
    medal +
    txt(138, 574, 'Cadet I', 28, gold, 'start') +
    txt(138, 602, 'Level 1 of 52', 17, soft, 'start') +
    txt(39, 638, '18 / 36 questions', 16, ice, 'start') +
    txt(373, 638, '18 to Cadet II', 16, mint, 'end') +
    repeat(6, (i) =>
      box(39 + 56 * i, 654, 50, 15, i < 3 ? aqua : ink, 5, i < 3 ? mint : steel, 2),
    ) +
    line('M39 693H373', steel, 2) +
    center(726, 'SUM PATROL', 24) +
    center(751, 'Tap the answer on a space rock!', 16, soft) +
    button(768, 'PLAY ▶', 'go', 24, 206) +
    button(768, '', '', 242, 146) +
    txt(315, 793, 'Shop', 18) +
    txt(315, 814, '✦  90 pts', 14, gold) +
    button(841, 'Locker', '', 24, 176) +
    button(841, 'Device bests', '', 212, 176)
  )
}
function terrain(y) {
  return group(
    0,
    y,
    1,
    path('M0 -140L65 -85L150 -110L269 -53L374 -144L412 -125V200H0Z', '#5b46ae') +
      path('M0 -79L80 -95L167 -42L332 -80L412 -121V200H0Z', '#392882') +
      [12, 42, 319, 382, 405]
        .map((x, i) =>
          group(
            x,
            -15,
            [1.2, 0.65, 0.55, 1, 1.55][i],
            path('M-17 0L-23 -63L0 -103L18 -60L15 0Z', 'url(#rock)', ink, 3) +
              path('M0 -103L-6 -56L-23 -63Z', '#ffddfd') +
              path('M-6 -56L18 -60L15 0L-1 0Z', '#452798') +
              line('M-6 -56L-1 0', '#f4a2ff', 2),
            i % 2 ? 15 : -11,
          ),
        )
        .join('') +
      path('M0 -24L75 -32L142 -20L278 -26L412 -17V200H0Z', '#281c68', '#9977f0', 4) +
      repeat(11, (i) => box(i * 43 - 24, 3 + ((i * 17) % 39), 26, 5, '#6756aa', 3)),
  )
}
function ship(solved) {
  return group(
    206,
    164,
    1,
    pair(
      path('M119 23L131 98L157 32Z', '#51ffed42') +
        path('M127 25L136 68L148 25Z', mint) +
        box(114, -4, 44, 44, 'url(#orange)', 12, ink, 4) +
        line('M126 30H146', ice, 5) +
        path('M0 -19L101 -28L151 -62L174 -56L167 -27L195 3L182 21L0 26Z', shell, ink, 5) +
        path('M123 -23L168 -44L154 -21L183 4L127 2Z', '#2579cb') +
        line('M139 12H172', ink, 6) +
        line('M141 12H166', mint, 3),
    ) +
      dot(0, -29, 50, aqua, ink, 5) +
      use('tempo', 0, -49, 0.68) +
      path('M-119 -34H119L136 0L111 47H-111L-136 0Z', brass, ink, 5) +
      box(-108, -27, 216, 64, ink, 16, ice, 2) +
      txt(0, 18, solved ? '1 + 2 = 3' : '1 + 2 = ?', 36, solved ? mint : ice) +
      repeat(3, (i) => box(-62 + 48 * i, 43, 28, 7, mint, 3, ink, 2)),
  )
}
const planetDefs = `<defs>
<clipPath id="globe">${dot(0, 0, 42, ice)}</clipPath>
<radialGradient id="sunlight" cx="30%" cy="22%" r="80%">
  <stop stop-color="#fffce6" stop-opacity=".55"/>
  <stop offset=".39" stop-color="#ffffff" stop-opacity="0"/>
  <stop offset=".67" stop-color="#191360" stop-opacity=".1"/>
  <stop offset=".91" stop-color="#100943" stop-opacity=".68"/>
  <stop offset="1" stop-color="#453899" stop-opacity=".3"/>
</radialGradient></defs>`
const giant = group(
  0,
  0,
  1,
  dot(0, 0, 42, '#ff9842') +
    line('M-42 -34Q0 -15 42 -34M-48 -6Q0 10 48 -6M-42 22Q0 36 42 22', '#ffe8a0', 9) +
    line('M-44 -20Q0 -3 44 -20M-45 8Q0 25 45 8M-36 31Q0 44 36 31', '#e14b31', 6) +
    '<ellipse cx="24" cy="13" rx="11" ry="6" fill="#c43128" stroke="#ffcd75" stroke-width="3"/>',
  14,
)
const violet =
  dot(0, 0, 42, '#ab6aff') +
  line('M-45 -29Q0 -12 45 -29M-45 6Q0 23 45 6', '#e89aff', 9) +
  line('M-46 -19Q0 -3 46 -19M-41 25Q0 38 41 25', '#7736cf', 5)
const ocean =
  dot(0, 0, 42, '#139bff') +
  path(
    'M-40 -23L-16 -43L4 -35L-2 -28L-13 -27L-9 -21L-17 -12L-27 -13L-31 -4L-43 -7Z M44 -26L24 -29L19 -20L26 -15L16 -9L19 3L29 7L28 19L36 25L45 12Z M-40 4L-28 7L-23 15L-10 20L-13 29L-22 32L-23 42L-31 35L-31 20L-41 15Z',
    '#86ed57',
  ) +
  line('M-36 -23Q-30 -20 -21 -21M10 -27Q21 -30 28 -34M-5 31Q5 34 16 30', ice, 4)
function ring(front) {
  const arc = front ? 'M-53 0a53 19 0 0 0 106 0' : 'M-53 0a53 19 0 0 1 106 0'
  return group(0, 0, 1, line(arc, '#ca632c', 11) + line(arc, gold, 8) + line(arc, ice, 2), -32)
}
function planet(x, y, lane, fall = true) {
  const ringed = lane === 1
  return group(
    x,
    y,
    1,
    (fall
      ? repeat(3, (i) => line('M' + (i * 21 - 21) + ' -41v-' + (i === 1 ? 51 : 28), '#63fff699', 4))
      : '') +
      dot(0, 0, 64, 'url(#glow)') +
      (ringed ? ring(false) : '') +
      dot(0, 0, 44, ink) +
      '<g clip-path="url(#globe)">' +
      [giant, violet, ocean][lane] +
      '</g>' +
      dot(0, 0, 42, 'url(#sunlight)', ['#ffe98a', '#f8caff', '#8dffff'][lane], 1.5) +
      (ringed ? ring(true) : '') +
      txt(0, ringed ? 10 : 14, [2, 4, 3][lane], 40, ice, 'middle', `paint-order="stroke" stroke="${ink}" stroke-width="7"`),
  )
}
function basket(x, y) {
  return group(
    x,
    y,
    1,
    '<ellipse cy="127" rx="58" ry="10" fill="#080e32aa"/>' +
      pair(
        box(4, 102, 24, 26, shell, 8, ink, 3) +
          line('M21 80L43 27', ink, 17) +
          line('M21 80L43 27', shell, 10) +
          dot(43, 26, 10, brass, ink, 3),
      ) +
      box(-23, 68, 46, 45, shell, 14, ink, 4) +
      box(-13, 93, 26, 12, aqua, 5, ink, 2) +
      use('helmet', 0, 64, 0.63) +
      path('M-52 0H52L37 29H-37Z', brass, ink, 4) +
      line('M-55 0H55', ink, 16) +
      line('M-55 0H55', mint, 8) +
      line('M-18 16H18', ink, 5),
  )
}
function results() {
  return (
    sky(915) +
    center(60, 'PLANET CATCH', 26, gold) +
    dot(206, 189, 130, 'url(#glow)') +
    use('helmet', 206, 182, 1.6) +
    use('tempo', 310, 225, 0.83, 9) +
    panel(295, 402, mint) +
    center(345, 'Cargo secured!', 30, gold) +
    center(381, 'Maya  ·  Kindergarten', 18, soft) +
    center(447, '50 / 60', 46) +
    center(482, '5 first catches  ·  1 corrected', 17) +
    center(523, 'Planet Catch best   50', 19, mint) +
    line('M54 547H358', steel, 2) +
    center(586, '+50 shop points   ·   140 total', 18, gold) +
    center(629, 'Cadet I   ·   24 / 36 questions', 18) +
    repeat(6, (i) =>
      box(39 + 56 * i, 652, 50, 15, i < 4 ? aqua : ink, 5, i < 4 ? mint : steel, 2),
    ) +
    button(731, 'Play again', 'go') +
    button(805, 'Back to hub')
  )
}
function play(mode, h) {
  const off = mode === 'off',
    win = mode === 'correct',
    back = mode === 'return',
    wrong = mode === 'wrong'
  const rim = h - 260,
    x = win ? 336 : wrong ? 76 : off ? 206 : back ? 141 : 185
  let art =
    planetDefs +
    sky(h) +
    box(0, 0, 412, h, '#070b2999') +
    terrain(h - 133) +
    box(14, 13, 313, 56, glass, 17, steel, 2) +
    txt(67, 49, '3 / 6', 21, mint) +
    txt(168, 48, 'Level 1', 16, soft) +
    txt(275, 49, win ? '30 pts' : '20 pts', 18, gold) +
    box(337, 10, 62, 62, glass, 17, steel, 2) +
    line('M361 30V52M375 30V52', ice, 6) +
    ship(win)
  if (win) {
    art +=
      panel(280, 105, mint) +
      center(326, 'Great catch!', 29, mint) +
      center(363, '+10 points', 22, gold) +
      planet(x, rim - 44, 2, false) +
      repeat(7, (i) => use('star', x - 89 + 26 * i, rim - 116 - 31 * (i % 2), 0.8))
  } else if (back) {
    art +=
      panel(282, 97) +
      center(323, 'Here it comes again!', 23) +
      center(356, 'Same question  ·  No points lost', 16, mint) +
      line('M336 ' + (rim + 37) + 'v-156m-15 15l15 -15 15 15', mint, 5) +
      planet(336, rim - 24, 2, false)
  } else if (off) {
    art +=
      box(124, 269, 164, 42, ink, 17) +
      center(298, 'Motion OFF', 20, mint) +
      repeat(3, (i) =>
        group(
          76 + i * 130,
          rim,
          1,
          box(
            -56,
            324 - rim,
            112,
            rim - 304,
            i === 1 ? '#106578aa' : '#101845bb',
            20,
            i === 1 ? mint : steel,
            3,
          ) + planet(0, 391 - rim, i, false),
        ),
      )
  } else if (wrong) {
    art += planet(x, rim - 44, 0, false)
  } else {
    art += repeat(3, (i) => planet(76 + 130 * i, 315 + (rim - 378) * [0.44, 0, 1][i], i))
  }
  art += basket(x, rim)
  if (off)
    art +=
      button(h - 91, 'Catch 4', 'go') +
      box(90, h - 129, 232, 32, ink, 15) +
      center(h - 107, 'Tap a lane to choose', 16)
  else if (!wrong)
    art +=
      box(16, h - 95, 380, 75, glass, 23, steel, 3) +
      center(h - 63, win ? 'Planet caught!' : back ? 'Get ready' : 'Slide to catch', 19) +
      line('M57 ' + (h - 44) + 'h298', steel, 6) +
      box(x - 30, h - 52, 60, 16, aqua, 8, ice, 2)
  if (wrong)
    art +=
      panel(254, 301, gold) +
      center(300, '2 is 1 too few', 24, gold) +
      center(337, 'Count both groups', 18) +
      dot(134, 381, 15, gold) +
      center(389, '+', 24) +
      dot(260, 381, 15, mint) +
      dot(298, 381, 15, mint) +
      center(447, '1 + 2 = 3', 34) +
      button(473, 'Try again', 'go', 50, 312)
  if (mode === 'pause')
    art +=
      box(0, 0, 412, h, '#050921bc') +
      panel(224, 470, mint) +
      center(281, 'Paused', 32, gold) +
      center(321, 'Planet Catch', 19) +
      button(357, 'Sound   ON', '', 51, 310) +
      button(432, 'Motion   ON', '', 51, 310) +
      button(520, 'Resume', 'go', 51, 310) +
      button(595, 'Back to hub', '', 51, 310)
  return art
}
const phones = {
  hub: 'Cargo hatch',
  play: 'Slide to catch',
  correct: 'Correct catch',
  wrong: 'Wrong catch',
  return: 'Uncaught return',
  off: 'Motion OFF',
  pause: 'Pause',
  results: 'Results',
}
const frames = new Map()
for (const [device, w, h] of [
  ['phone', 412, 915],
  ['board', 1080, 1920],
  ['compact', 360, 800],
]) {
  for (const [mode, label] of Object.entries(phones)) {
    if (device !== 'phone' && mode !== 'play') continue
    const id = device + '-' + mode,
      H = (h * 412) / w
    const art = mode === 'hub' ? hub() : mode === 'results' ? results() : play(mode, H)
    writeFileSync(
      id + '.html',
      `<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Planet Catch · ${label}</title>
<style>body{margin:0;background:#070b29}svg{display:block;margin:auto;width:min(100vw,${(100 * w) / h}vh);height:auto;font:900 16px 'Arial Black',Arial,sans-serif;stroke-linejoin:round;stroke-linecap:round}</style>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 412 ${H}" role="img" aria-label="${label}">${defs}${cadetDefs}${tempoDef}${art}</svg>`,
    )
    frames.set(id, [w, h])
  }
}
writeFileSync(
  'overview.html',
  `<!doctype html><meta charset="utf-8"><title>Planet Catch · Phone review</title>
<style>body{margin:24px;background:#080e28;color:#ffdf54;font:bold 22px Arial}main{display:grid;grid-template-columns:repeat(4,309px);gap:24px}a{text-decoration:none;color:white;font-size:19px}img{display:block;width:309px;border-radius:14px;margin-top:10px}header{margin-bottom:22px}span{color:#52ffeb}</style>
<header>MATH HYPERDRIVE　<span>PLANET CATCH</span>　 /　 S2a</header><main>${Object.entries(phones)
    .map(
      ([id, name], i) =>
        `<a href="phone-${id}.html"><span>0${i + 1}</span>　${name}<img alt="${name}" src="phone-${id}.png"></a>`,
    )
    .join('')}</main>`,
)
frames.set('overview', [1356, 1576])
await capture(frames)
