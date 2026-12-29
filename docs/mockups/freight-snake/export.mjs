import { readFileSync, writeFileSync, unlinkSync } from "node:fs";
import { capture } from "../capture.mjs";

process.chdir(import.meta.dirname);
const page = readFileSync("index.html", "utf8");
const frames = new Map();
try {
  for (const id of ["open","draw","long","dock","tip","back","teach","ready","win","board-long","board-tip"]) {
    const board = id.startsWith("board-");
    const name = board ? id : "phone-" + id;
    writeFileSync(name+".html",page.replace("<body>",'<body data-frame="'+name+'">'),{flag:"wx"});
    frames.set(name, board ? [1080,1920] : [720,1600]);
  }
  await capture(frames,{ready:"window.painted",
    async checkPlayback({navigate,evaluate}){
      await navigate("index.html");
      const result=await evaluate(`(async()=>{
        const wait=ms=>new Promise(r=>setTimeout(r,ms))
        for(let i=0;i<100&&!window.painted;i++)await wait(30)
        const play=document.querySelector("#play")
        const snapshot=()=>document.querySelector("#preview").toDataURL()
        const initial=snapshot()
        play.click()
        await wait(1200)
        play.click()
        const paused=snapshot()
        await wait(200)
        if (initial===paused||paused!==snapshot()||play.textContent!=="Resume preview") return "pause failed"
        play.click()
        for(let i=0;i<180&&play.textContent==="Pause preview";i++)await wait(100)
        return play.textContent
      })()`,{awaitPromise:true})
      if(result!=="Replay preview")throw Error(result)
    }
  });
} finally {
  for (const name of frames.keys()) unlinkSync(name+".html");
}
