import { box, dot, group, ice, line, path, repeat } from '../../gallery/art.mjs'
import { mirror, paint } from '../panels.mjs'
import {
  base,
  dark,
  display,
  frame,
  housing,
  lift,
  lit,
  word,
} from '../round3/cockpit.mjs'

function counters(g, c, sy) {
  const r = g ? 13 : 26
  const row = (y, label, value, size, color) =>
    `<g transform="translate(375 ${y}) scale(1 ${1 / sy})">` +
    word(0, -9, label, 14, '#c7e3ff') +
    word(0, 19, value, size, color) +
    '</g>'
  return lift(
    box(339, 48, 72, 181, paint('enamel'), r) +
      box(342, 51, 66, 171, paint('body'), r - 2) +
      box(344, 57, 62, 158, paint('edge'), r - 4) +
      box(346, 59, 58, 153, dark, r - 5) +
      row(99, 'SCORE', '1240', 23, g ? c : '#ffdc66') +
      line('M354 135h42', '#a4ddff66', 1.5) +
      row(171, 'LEVEL', '40', 30, ice),
  )
}

function grille(g, c) {
  return lift(
    path('M74 186L106 213H306L338 186V333H74Z', paint('body'), dark, 3) +
      path('M74 186L106 213H306L338 186L312 235H100Z', paint('enamel')) +
      box(87, 242, 238, 62, paint('edge'), g ? 10 : 22) +
      box(90, 245, 232, 56, dark, g ? 8 : 19) +
      mirror(
        repeat(5, (i) =>
          line(
            `M102 ${255 + i * 9}h${57 + i * 3}`,
            g ? '#ab8d87' : '#6785cc',
            4,
          ),
        ),
      ) +
      path('M151 242H261L238 306H174Z', paint('enamel'), dark, 3) +
      path('M163 249H249L231 298H181Z', paint('well')) +
      lit(
        path(
          'M206 255L211 268L226 273L211 278L206 292L201 278L186 273L201 268Z',
          c,
        ),
      ),
  )
}

function raisedCenter(g, c, sy) {
  const r = g ? 19 : 34
  const top = g ? 73 : 59
  const prompt =
    `<g transform="translate(206 ${top + 78}) scale(1 ${1 / sy})">` +
    word(0, -13, 'f(x) = 9x − 9', 36, g ? c : ice) +
    word(0, 40, 'Find f(−9)', 40, g ? ice : c) +
    '</g>'
  return (
    lift(
      group(
        0,
        -87,
        1,
        housing(g, c, r) +
          display(r, c, top, 162) +
          prompt +
          (g
            ? repeat(7, (i) => dot(161 + i * 15, 257, 4, i === 3 ? ice : c))
            : lit(line('M147 247H265', c, 3))),
      ),
    ) +
    grille(g, c) +
    base(c)
  )
}

export function raisedCockpit(h, i) {
  return frame(h, i === 3, raisedCenter, counters)
}
