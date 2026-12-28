import { setTimeout as sleep } from 'node:timers/promises'

// Loads a preview and reruns its assertions until they return a verdict.
async function check({ navigate, evaluate }, file, assertions, label) {
  const url = await navigate(file)
  const expression = `document.URL === ${JSON.stringify(url)} && document.readyState === 'complete' && (async () => {${assertions}})()`
  let result
  for (let i = 0; i < 100 && !result; i++) {
    await sleep(15)
    result = await evaluate(expression, { awaitPromise: true })
  }
  if (result !== 'ok') throw Error(label + ' ' + result)
}

export async function checkFlightPlayback(session) {
  const assertions = `
    const time = document.getElementById('time')
    const motion = document.getElementById('motion')
    const visible = name => +document.querySelector('[data-flight="'+name+'"]').getAttribute('opacity')>0
    const seek = ms => { time.value=ms; time.dispatchEvent(new Event('input')) }
    if(motion.textContent==='Motion OFF')motion.click()
    const start=time.value
    await new Promise(resolve=>requestAnimationFrame(()=>requestAnimationFrame(resolve)))
    if(start===time.value)return 'clock'
    seek(850)
    if(!visible('incoming')||!visible('trails')||visible('ready'))return 'arrival'
    seek(1099)
    if(visible('ready'))return 'early timer'
    seek(1100)
    if(!visible('ready')||visible('trails')||visible('locked'))return 'settle'
    motion.click()
    seek(359)
    if(visible('ready')||visible('rush')||visible('incoming')||!visible('reward'))return 'hold'
    seek(360)
    return visible('incoming')&&visible('ready')&&!visible('trails')?'ok':'cut'
  `
  await check(session, 'flight.html', assertions, 'flight playback')
}

export async function checkMotionPlayback(session, id) {
  const assertions = `
    const get = id => document.getElementById(id)
    const layer = id => document.querySelector('[data-layer="'+id+'"]')
    const visible = id => Number(layer(id).getAttribute('opacity')) > 0
    const home = '${id}' === 'idle'
    if (get('motion').textContent === 'Motion OFF') get('motion').click()
    const first = get('time').value
    await new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(resolve)))
    if (first === get('time').value) return 'clock'
    const seek = ms => {
      get('time').value = ms
      get('time').dispatchEvent(new Event('input'))
    }
    seek(home ? 2000 : 480)
    if (!visible(home ? 'blink' : 'warp')) return 'scrub'
    if (home) {
      get('tap').click()
      await new Promise(resolve => setTimeout(resolve, 100))
      if (!visible('hearts') || !visible('sparks') || visible('blink')) return 'reaction'
    } else {
      seek(800)
      if (!visible('prompt') || visible('wave')) return 'prompt'
      seek(1100)
      if (!visible('ready') || !visible('wave') || !visible('fourth')) return 'arrival'
    }
    get('motion').click()
    if (home) {
      const before = layer('buddy').getAttribute('transform')
      layer('buddy').dispatchEvent(new MouseEvent('click'))
      if (!visible('hearts') || visible('sparks') || before !== layer('buddy').getAttribute('transform')) return 'tap'
    } else {
      seek(0)
      if (visible('blast') || !visible('reward')) return 'off reward'
      seek(480)
      if (visible('warp') || !visible('wave') || !visible('fourth')) return 'off wave'
    }
    return 'ok'
  `
  await check(session, 'motion-' + id + '.html', assertions, id + ' playback')
}
