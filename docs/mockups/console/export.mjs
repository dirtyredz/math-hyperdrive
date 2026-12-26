import { deck } from './deck.mjs'
import { panel } from './panels.mjs'
import { cockpit } from './round3/cockpit.mjs'
import { raisedCockpit } from './round4/cockpit.mjs'
import { spawn } from 'node:child_process'
import { once } from 'node:events'
import {
  existsSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs'
import { resolve } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'
import { setTimeout as sleep } from 'node:timers/promises'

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

const browser = [
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
].find(existsSync)
if (!browser) throw Error('Install path for Chrome or Edge required')
const profile = mkdtempSync(resolve('.capture-'))
const child = spawn(
  browser,
  [
    '--headless',
    '--disable-crashpad-for-testing',
    '--disable-background-networking',
    '--disable-component-update',
    '--disable-features=OptimizationHints,OptimizationGuideModelDownloading,OptimizationTargetPrediction',
    '--disable-sync',
    '--no-first-run',
    '--no-default-browser-check',
    '--disable-gpu',
    '--remote-debugging-port=0',
    '--user-data-dir=' + profile,
    'about:blank',
  ],
  { windowsHide: true, stdio: 'ignore' },
)
const stopped = once(child, 'exit')
let ws
try {
  const portFile = resolve(profile, 'DevToolsActivePort')
  for (let i = 0; i < 200 && !existsSync(portFile); i++) await sleep(50)
  const port = readFileSync(portFile, 'utf8').split('\n')[0]
  const tabs = await (
    await fetch('http://127.0.0.1:' + port + '/json/list')
  ).json()
  ws = new WebSocket(tabs.find((t) => t.type === 'page').webSocketDebuggerUrl)
  await once(ws, 'open')
  let seq = 0
  async function send(method, params = {}) {
    const id = ++seq
    ws.send(JSON.stringify({ id, method, params }))
    for (;;) {
      const [event] = await once(ws, 'message')
      const data = JSON.parse(event.data)
      if (data.id !== id) continue
      if (data.error) throw Error(data.error.message)
      return data.result
    }
  }
  for (const [id, [width, height]] of frames) {
    await send('Emulation.setDeviceMetricsOverride', {
      width,
      height,
      deviceScaleFactor: 1,
      mobile: false,
    })
    await send('Page.navigate', {
      url: pathToFileURL(resolve(id + '.html')).href,
    })
    const expression = `document.URL.endsWith('/${id}.html') && document.readyState==='complete' && Array.from(document.images).every(img=>img.naturalWidth===img.width) && Array.from(document.querySelectorAll('text')).filter(t=>{const b=t.getBoundingClientRect();return b.left<0||b.right>innerWidth||b.bottom>innerHeight||b.top<0}).map(t=>t.textContent)`
    let check
    for (let i = 0; i < 100 && !check; i++) {
      await sleep(15)
      check = (
        await send('Runtime.evaluate', { expression, returnByValue: true })
      ).result.value
    }
    if (!check || check.length)
      throw Error(id + ' bounds ' + JSON.stringify(check))
    const png = Buffer.from(
      (await send('Page.captureScreenshot', { format: 'png' })).data,
      'base64',
    )
    if (png.readUInt32BE(16) !== width || png.readUInt32BE(20) !== height)
      throw Error(id + ' dimensions')
    writeFileSync(id + '.png', png)
  }
  await send('Page.navigate', { url: 'about:blank' })
  console.log(frames.size + ' frames exported')
} finally {
  if (ws?.readyState === 1)
    ws.send(JSON.stringify({ id: 0, method: 'Browser.close' }))
  const timer = setTimeout(() => child.kill(), 15000)
  await stopped
  clearTimeout(timer)
  rmSync(profile, { recursive: true, maxRetries: 8, retryDelay: 250 })
  if (reviewRound) for (const id of frames.keys()) rmSync(id + '.html')
}
