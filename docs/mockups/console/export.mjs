import { deck } from './deck.mjs'
import { panel } from './panels.mjs'
import { cockpit } from './round3/cockpit.mjs'
import { raisedCockpit } from './round4/cockpit.mjs'
import { capture } from '../capture.mjs'
import { readFileSync, rmSync, writeFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const round4 = process.argv.includes('--round4')
const round3 = !round4 && process.argv.includes('--round3')
const reviewRound = round4 || round3
const redo = !reviewRound && process.argv.includes('--redo')
if (reviewRound) process.chdir(round4 ? 'round4' : 'round3')
const frames = new Map()
function page(id, width, height, body) {
  frames.set(id, [width, height])
  writeFileSync(
    id + '.html',
    `<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Math Hyperdrive · ${id}</title>
<style>body{margin:0;background:#10161d;color:#e6eff6;font-family:Arial,sans-serif}svg{display:block;width:min(100vw,${(100 * width) / height}vh);height:auto;margin:auto}main{display:flex;gap:24px;padding:24px}header{height:52px;font:bold 22px Arial;letter-spacing:2px}img{display:block}</style>${body}</html>`,
  )
}
for (const [device, w, h] of [
  ['phone', 412, 915],
  ['board', 1080, 1920],
]) {
  const names = round4
    ? ['Current / v0.1.7', 'Round 3 / F', 'F / Aurora', 'G / Solstice']
    : round3
      ? ['Current / v0.1.7', 'F / Aurora', 'G / Solstice', 'E / Eclipse']
      : redo
        ? ['D / Titanium', 'E / Eclipse']
        : ['A / Avionics', 'B / Panoramic', 'C / Salvage']
  const columns = names.map((name, i) => {
    const id = device + '-' + name[0].toLowerCase()
    const src =
      reviewRound && i === 0
        ? '../../' + device + '-flight-ready.png'
        : round4 && i === 1
          ? '../round3/' + device + '-f.png'
          : round3 && i === 3
            ? '../' + id + '.png'
            : id + '.png'
    const draw = round4 ? raisedCockpit : round3 ? cockpit : redo ? deck : panel
    if (!src.startsWith('../'))
      page(
        id,
        w,
        h,
        `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 412 ${(412 * h) / w}" role="img" aria-label="${name}">${draw((412 * h) / w, i)}</svg>`,
      )
    const style = reviewRound
      ? ` style="font-size:${Math.min(42, w / 19)}px"`
      : ''
    return `<section><header${style}>${name.toUpperCase()}</header><img width="${w}" height="${h}" src="${src}" alt="${name}"></section>`
  })
  page(
    device + (redo ? '-redo' : '-comparison'),
    names.length * (w + 24) + 24,
    h + 100,
    '<main>' + columns.join('') + '</main>',
  )
}

if (redo || reviewRound) {
  const file = reviewRound ? 'index.html' : 'redo.html'
  const review = readFileSync(file, 'utf8')
  const images = Array.from(
    review.matchAll(/<img\s+src="([^"]+)"/g),
    (m) => m[1],
  )
  const expected = Array.from(frames.keys(), (id) => id + '.png')
  if (
    /<script/i.test(review) ||
    images[0] !== (reviewRound ? 'phone-comparison.png' : 'phone-redo.png') ||
    images[1] !== (reviewRound ? 'board-comparison.png' : 'board-redo.png') ||
    images.length !== expected.length ||
    expected.some((id) => !images.includes(id))
  )
    throw Error('Check ' + file + ' image list')
}

try {
  await capture(frames, {
    ready: 'Array.from(document.images).every(img=>img.naturalWidth===img.width)',
  })
} finally {
  if (reviewRound) for (const id of frames.keys()) rmSync(id + '.html')
}
