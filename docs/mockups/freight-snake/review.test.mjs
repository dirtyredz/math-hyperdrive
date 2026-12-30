import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'

const read = name => readFileSync(new URL('../exports/freight-snake/' + name, import.meta.url))

test('Freight Snake shows the complete run without scripts', () => {
  const page = read('index.html').toString()
  assert.doesNotMatch(page, /<(script|button|canvas)\b/i)
  const images = Array.from(page.matchAll(/<img\b[^>]*src="\.\/([^"]+)"/g), match => match[1])
  assert.deepEqual(images, [
    'preview.webp', 'phone-open.png', 'phone-draw.png', 'phone-long.png',
    'phone-dock.png', 'phone-tip.png', 'phone-back.png', 'phone-teach.png',
    'phone-ready.png', 'phone-win.png', 'board-long.png', 'board-tip.png',
  ])
  for (const name of images) assert.ok(read(name).length, name)
})

test('Freight Snake preview has multiple frames and loops indefinitely', t => {
  const webp = read('preview.webp')
  assert.equal(webp.toString('ascii', 8, 12), 'WEBP')
  let loops, frames = 0
  for (let offset = 12; offset < webp.length;) {
    const chunk = webp.toString('ascii', offset, offset + 4)
    const size = webp.readUInt32LE(offset + 4)
    if (chunk === 'ANIM') loops = webp.readUInt16LE(offset + 12)
    if (chunk === 'ANMF') frames++
    offset += 8 + size + (size % 2)
  }
  t.diagnostic(`${frames} animation frames`)
  assert.equal(loops, 0)
  assert.ok(frames > 1)
})
