import { execFileSync } from 'node:child_process'
import { readFileSync, writeFileSync, unlinkSync } from 'node:fs'
import { capture, enterExports } from '../capture.mjs'

enterExports('freight-snake')
const page = readFileSync('index.html', 'utf8')
const frames = new Map()

async function exportPreview({ evaluate }) {
  const fps = 20
  const samples = []
  for (let i = 0; i < 15 * fps; i++) {
    const png = await evaluate(`previewFrame(${i / fps})`)
    samples.push(Buffer.from(png, 'base64'))
  }
  execFileSync('ffmpeg', [
    '-loglevel', 'error', '-y', '-framerate', String(fps), '-f', 'image2pipe', '-i', 'pipe:0',
    '-vf', 'scale=504:1120', '-c:v', 'libwebp_anim', '-quality', '85', '-loop', '0', 'preview.webp',
  ], { input: Buffer.concat(samples), windowsHide: true })
}

try {
  for (const [, name] of page.matchAll(/<img src="\.\/((?:phone|board)-[a-z]+)\.png"/g)) {
    const html = `<!doctype html><meta charset="utf-8"><body style="margin:0" data-frame="${name}">
      <canvas style="display:block"></canvas><script src="../../freight-snake/scene.js"></script>`
    writeFileSync(name + '.html', html, { flag: 'wx' })
    frames.set(name, name.startsWith('board-') ? [1080, 1920] : [720, 1600])
  }
  await capture(frames, { ready: 'window.painted', checkPlayback: exportPreview })
} finally {
  for (const name of frames.keys()) unlinkSync(name + '.html')
}
