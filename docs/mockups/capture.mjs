import { spawn } from 'node:child_process'
import { once } from 'node:events'
import { existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { resolve } from 'node:path'
import { pathToFileURL } from 'node:url'
import { setTimeout as sleep } from 'node:timers/promises'

export function enterExports(study = '') {
  const folder = resolve(import.meta.dirname, 'exports', study)
  mkdirSync(folder, { recursive: true })
  process.chdir(folder)
}

export async function capture(frames, { ready = 'true', checkFrame, checkPlayback, transparent = false } = {}) {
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
    const tabs = await (await fetch('http://127.0.0.1:' + port + '/json/list')).json()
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
    async function navigate(file) {
      const url = pathToFileURL(resolve(file)).href
      await send('Page.navigate', { url })
      return url
    }
    async function evaluate(expression, { awaitPromise = false } = {}) {
      const { result, exceptionDetails } = await send('Runtime.evaluate', {
        expression,
        awaitPromise,
        returnByValue: true,
      })
      return awaitPromise ? (exceptionDetails?.exception?.description ?? result.value) : result.value
    }
    if (transparent) await send('Emulation.setDefaultBackgroundColorOverride', {
      color: { r: 0, g: 0, b: 0, a: 0 },
    })
    const session = { navigate, evaluate }
    for (const [id, [width, height]] of frames) {
      await send('Emulation.setDeviceMetricsOverride', {
        width,
        height,
        deviceScaleFactor: 1,
        mobile: false,
      })
      await navigate(id + '.html')
      const expression = `document.URL.endsWith('/${id}.html') && document.readyState==='complete' && ${ready} && Array.from(document.querySelectorAll('text')).filter(t=>{const b=t.getBoundingClientRect();return b.left<0||b.right>innerWidth||b.bottom>innerHeight||b.top<0}).map(t=>t.textContent)`
      let check
      for (let i = 0; i < 100 && !check; i++) {
        await sleep(15)
        check = await evaluate(expression)
      }
      if (!check || check.length) throw Error(id + ' bounds ' + JSON.stringify(check))
      await checkFrame?.(id, session)
      const png = Buffer.from(
        (await send('Page.captureScreenshot', { format: 'png' })).data,
        'base64',
      )
      if (png.readUInt32BE(16) !== width || png.readUInt32BE(20) !== height)
        throw Error(id + ' dimensions')
      writeFileSync(id + '.png', png)
    }
    await checkPlayback?.(session)
    await send('Page.navigate', { url: 'about:blank' })
    console.log(frames.size + ' frames exported')
  } finally {
    if (ws?.readyState === 1) ws.send(JSON.stringify({ id: 0, method: 'Browser.close' }))
    const timer = setTimeout(() => child.kill(), 15000)
    await stopped
    clearTimeout(timer)
    rmSync(profile, { recursive: true, maxRetries: 8, retryDelay: 250 })
  }
}
