const route=[[2,6],[2,5],[1,5],[0,5],[0,4],[0,3],[1,3],[2,3],[2,2],[3,2],[3,1],[2,1],[2,0]]
const direct=route.slice(0,9).concat(route.slice(-2))
const freight=[[1,5,10],[2,2,3],[3,1,2],[4,5,5],[4,3,5],[0,1,8],[4,0,7]]
function draw(canvas,state,board=false,step,fall,retry=false){
 const h=board?1280:1600, scale=board?1.5:1
 canvas.width=720*scale
 canvas.height=h*scale
 const c=canvas.getContext("2d")
 c.scale(scale,scale)
 const ink="#07111f", ice="#eaf7ff", mint="#58ffec", gold="#ffb349", red="#ff7654", pale="#abc6df"
 const steel=["#d8e8f6","#69849e","#334960","#182534"], panel=["#293c53","#101e30","#091322"]
 function grad(x,y,w,d,colors){
   if(typeof colors==="string")return colors
   const g=c.createLinearGradient(x,y,x+w,y+d)
   colors.forEach((k,i)=>g.addColorStop(i/(colors.length-1),k))
   return g
 }
 function box(x,y,w,d,r,color,border,width=2){
   c.beginPath();c.roundRect(x,y,w,d,r)
   c.fillStyle=grad(x,y,0,d,color);c.fill()
   if(border){c.lineWidth=width;c.strokeStyle=border;c.stroke()}
 }
 function path(points,color,width){
   c.beginPath()
   points.forEach(([x,y],i)=>i?c.lineTo(x,y):c.moveTo(x,y))
   if(width){c.strokeStyle=color;c.lineWidth=width;c.stroke()}
   else{c.closePath();c.fillStyle=color;c.fill()}
 }
 function label(t,x,y,size,color=ice,weight=800){
   c.font=weight+" "+size+"px 'Segoe UI', sans-serif"
   c.textAlign="center";c.textBaseline="middle";c.fillStyle=color;c.fillText(t,x,y-2)
 }
 function lamp(x,y,w,d,color,blur=16){
   c.shadowColor=color;c.shadowBlur=blur*scale
   box(x,y,w,d,3,color);c.shadowBlur=0
 }
 function local(x,y,fn,angle=0,s=1){
   c.save();c.translate(x,y);c.rotate(angle);c.scale(s,s);fn();c.restore()
 }
 function stripes(x,y,n){
   for(let i=0;i<n;i++,x+=20)path([[x,y+12],[x+7,y],[x+17,y],[x+10,y+12]],gold)
 }
 const late=state==="long",win=state==="win", short=win||state==="ready"
 const wrong=["dock","tip","back","teach"].includes(state)
 const track=late?[[2,6],[1,6],[1,5],[2,5],[2,4],[1,4],[1,3],[2,3],[2,2]]:short||retry?direct:route
 const pos=step??({open:0,draw:5.65,long:7,back:10,teach:10}[state]??track.length-1)
 const picked=freight.filter(([x,y])=>track.slice(0,Math.floor(pos)+1).some(([a,b])=>a===x&&b===y))
 const load=wrong?15:picked.reduce((v,f)=>v+f[2],0)
 const pitch=board?103:126,top=board?283:405,foot=board?1030:1308
 const point=([x,y])=>[360+(x-2)*pitch,top+y*pitch]
 function at(t){
   const i=Math.floor(t),a=point(track[i]),b=point(track[i+1]||track[i])
   return a.map((v,k)=>v+(b[k]-v)*(t-i))
 }
 box(0,0,720,h,0,["#030918","#193457","#090f1c"])
 for(let i=1;i<330;i++)box((i*113.7)%720,Math.abs(Math.sin(i*61))*top, i%3+1,2,1,"#d9f3ff85")
 const bar=board?8:32
 box(22,bar,566,90,14,panel,"#526980")
 label("FREIGHT SNAKE",177,bar+36,32,mint)
 for(let i=0;i<6;i++)box(47+i*45,bar+65,38,7,3,i<(late?5:win?1:0)?mint:"#415973")
 label(late?"6 / 6":"1 / 6",382,bar+45,30)
 label((late?50:win&&!retry?10:0)+" pts",509,bar+45,32,gold)
 box(604,bar,94,90,14,panel,"#526980")
 for(const x of [635,657])box(x,bar+27,10,36,3,ice)
 const eq=board?155:211
 box(-5,eq-27,730,54,0,steel)
 box(30,eq- (board?47:67),660,board?94:134,16,panel,"#6d87a2")
 label(state==="teach"||win?"6 + 7 = 13":"6 + 7 = ?",213,eq,60)
 box(386,eq-32,2,64,0,"#475975")
 label("LOAD",453,eq,23,pale)
 label(load,585,eq,67,wrong?red:mint)
 const end=top+6*pitch
 box(9,top-68,702,end-top+136,17,steel,ink,5)
 box(20,top-59,680,end-top+118,11,"#060e18")
 for(const x of [24,681]){
   for(let i=0;i<7;i++){
     const y=top+i*pitch
     box(x,y-42,15,84,4,steel)
     lamp(x+4,y-25,7,50,i%3?"#6884a4":gold)
   }
 }
 for(let row=0;row<7;row++)for(let col=0;col<5;col++){
   const [x,y]=point([col,row]),r=pitch/2
   box(x-r+1,y-r+1,pitch-2,pitch-2,6,["#24394d","#132331"],"#3b5166",1)
   for(const dx of [-1,1])for(const dy of [-1,1])box(x+dx*(r-10)-2,y+dy*(r-10)-2,4,4,2,"#60758a")
   path([[x-8,y],[x+8,y]],"#527089",3);path([[x,y-8],[x,y+8]],"#527089",3)
 }
 function shelf(){
   box(-57,-48,114,112,9,"#050b13")
   box(-56,-57,112,108,6,steel,ink,3)
   box(-50,-50,100,92,4,"#101b29")
   for(let j=0;j<3;j++){
     const y=-45+j*29
     for(let i=0;i<3;i++){
       const x=-45+i*31
       box(x,y,27,24,2,["#718395","#263445","#172433"])
       box(x+5,y+6,17,5,1,"#132331")
     }
     box(-51,y+22,102,5,1,steel)
   }
   stripes(-48,39,5)
 }
 const s=pitch/126
 for(const p of [[1,1],[1,2],[3,3],late?[0,4]:[1,4],[3,4],[0,6],[4,6]])local(...point(p),shelf,0,s)
 function crate(v,hot=false){
   const color=hot?red:gold
   box(-50,-40,100,99,10,"#020810bb")
   box(-49,-49,98,99,9,hot?["#ffceb1",red,"#8f2216"]:["#fff2b0",gold,"#a14b0d"],ink,4)
   box(-39,-38,78,76,7,["#352817","#110f11"],color)
   label(v,0,0,53,"#fff9dd",900)
   for(const a of [-1,1])for(const b of [-1,1])box(a*31-7,b*43-4,14,9,2,steel)
 }
 for(const f of freight)if(!picked.includes(f))local(...point(f),()=>crate(f[2]),0,s)

 const signal=wrong?red:mint
 local(360,top,()=>{
   box(-102,-63,204,118,9,steel,ink,4)
   box(-92,-54,184,113,6,"#04111b")
   stripes(-87,-50,9)
   for(const x of [-86,76])lamp(x,-28,10,80,signal)
   if(pos<track.length-1.5){
     label("DOCK",0,-8,34,signal)
     path([[-20,34],[0,20],[20,34]],signal,6)
   }
 },0,s)
 c.lineJoin="round";c.lineCap="round"
 const trace=track.slice(0,Math.ceil(pos)).map(point).concat([at(pos)])
 function rail(line){
   for(const [color,w] of [[ink,35],["#20868f",26],["#083846",19],[mint,7]])path(line,color,w)
 }
 rail(trace)
 const target=Math.min(track.length-1,Math.ceil(pos+.45))
 const driving=state==="draw"||late||state==="open"
 if(driving){
   c.setLineDash([8,14])
   path([at(pos),at(target)],mint,7);c.setLineDash([])
 }
 function car(){
   box(-45,-52,90,110,12,"#020910")
   box(-42,-50,84,100,9,steel)
   box(-37,-45,74,90,7,"#0c202b")
   box(-32,-36,64,72,5,["#6be5df","#16707b","#0c4356"])
   for(let j=-23;j<=23;j+=11)box(-25,j,50,7,1,["#8bdddb","#155365"])
   for(const x of [-44,36])lamp(x,-32,8,64,mint,8)
 }
 function engine(){
   box(-51,-36,102,102,13,"#02060c")
   for(const x of [-55,39]){
     box(x,-34,16,83,5,steel,ink,3)
     lamp(x+3,-23,10,53,mint)
   }
   path([[-46,51],[-46,-27],[-28,-56],[28,-56],[46,-27],[46,51]],grad(-46,0,92,0,["#597080",ice,"#97abba","#f8ffff","#51637b"]))
   box(-36,-35,72,45,12,["#25758a","#04111d","#102839"],ink,4)
   lamp(-26,-29,52,6,mint)
   box(-32,17,64,28,4,panel)
   for(let y=21;y<43;y+=7)box(-25,y,50,3,1,"#688099")
   for(const x of [-28,12])lamp(x,-50,16,9,"#ffffc8",24)
   lamp(-33,49,66,6,gold)
 }
 function vehicle(t,body){
   const [x,y]=at(t),[a,b]=at(Math.max(0,t-.1))
   local(x,y,body,t?Math.atan2(x-a,b-y):0,s)
 }
 if(late||win)for(let i=late?5:1;i>0;i--)vehicle(pos-i,car)
 vehicle(pos,engine)
 if(driving){
   const [x,y]=at(target)
   if(state==="open"||late)path([[x-20,y+57],[x,y+43],[x+20,y+57]],mint,8)
   else{
     c.beginPath();c.arc(x,y,39*s,0,2*Math.PI)
     c.fillStyle="#c6ffff42";c.fill();c.strokeStyle=ice;c.lineWidth=4;c.stroke()
   }
 }
 const msg={open:"Drag the engine to collect crates",draw:"Load "+load+"   •   Keep drawing",long:"5 cars   •   Mind your tail",ready:"10 + 3 = 13",submit:"10 + 3 + 2 = 15",win:retry?"Delivered!":"Delivered!   +10 pts",dock:"10 + 3 + 2 = 15",tip:"Try again",back:"Backing out",teach:""}[state]
 label(msg,360,foot-35,board?29:33,signal)
 const compact=board?94:136
 box(25,foot+6,402,compact,18,panel,"#62829e")
 for(const [x,y,a] of [[80,0,-1],[370,0,1],[225,-compact*.24,0],[225,compact*.24,2]]){
   local(x,foot+6+compact/2+y,()=>path([[-15,7],[0,-6],[15,7]],ice,7),a*Math.PI/2)
 }
 label("SWIPE",225,foot+6+compact/2,18,pale)
 const ready=state==="ready"||state==="submit"
 box(448,foot+6,247,compact,18,ready?mint:panel,ready?ice:"#496477")
 label(win?"+1 car":wrong?"Checking":"Deliver",571,foot+6+compact/2,34,ready?ink:win?mint:pale)
 if(board){
   box(0,1150,720,130,0,ink)
   box(35,1166,650,96,48,mint)
   label("Back to Family HQ",360,1214,32,ink)
 }else{
   label(state==="open"?"Swipe below the map to steer":win?"New car attached":wrong?"Dock scan":"Trace back to undo a pickup",360,1512,28,pale)
   stripes(289,1557,7)
 }
 if(state==="back"){
   for(const dy of [72,98])path([[338,top+dy],[360,top+dy+16],[382,top+dy]],red,8)
 }
 if(["dock","tip","win"].includes(state)){
   const y=top+pitch*2.1
   box(21,y,678,404,22,steel,ink,6)
   box(33,y+12,654,380,16,panel,signal,3)
   const tip=state==="tip"
   label(win?"LOAD LOCKED":tip?"TOO MUCH":"15 ON BOARD",360,y+68,48,signal)
   if(win){
     for(let i=0;i<13;i++){
       const x=65+i*45
       box(x,y+123,39,63,5,["#bafff6","#2cb7b8","#125465"],ink)
       box(x+6,y+131,27,13,2,"#165c69")
     }
     label("13 spaces filled",360,y+224,31)
   }
   const belt=y+(win?344:220)
   box(66,belt,474,28,6,steel)
   for(let x=76;x<530;x+=26)box(x,belt+4,18,19,8,panel)
   const f=tip?fall??.78:0
   for(const [x,n,spin] of [[156,10,-1.3],[284,3,1],[439,2,1.7]]){
     if(win&&n===2)continue
     local(x+180*f,belt-46-90*f+355*f*f,()=>crate(n,tip),f*spin,.9)
   }
   if(win)label("✓",449,y+295,72,mint)
 }
 if(state==="teach"){
   box(0,0,720,h,0,"#010810c9")
   box(35,352,650,850,24,panel,"#8bb0cb",4)
   label("YOUR LOAD   10 + 3 + 2 = 15",360,427,32,red)
   label("Make a ten",360,525,61)
   label("Split 7 into 4 and 3.",360,604,36,pale)
   for(let i=0;i<13;i++)box(86+(i%10)*56,667+Math.floor(i/10)*62,45,45,22,i<6?mint:gold)
   label("6 + 4 = 10",360,839,46)
   label("10 + 3 = 13",360,914,46)
   label("6 + 7 = 13",360,996,58,mint)
   box(90,1070,540,100,17,mint)
   label("Try again",360,1120,40,ink)
 }
}

window.previewFrame = function(t){
 const preview=document.createElement("canvas")
 if(t<.7)draw(preview,"open")
 else if(t<4.7)draw(preview,"draw",false,(t-.7)*3)
 else if(t<5.5)draw(preview,"submit")
 else if(t<6.4)draw(preview,"dock")
 else if(t<7.4)draw(preview,"tip",false,12,t-6.4)
 else if(t<8.6)draw(preview,"back",false,12-Math.min(2,(t-7.4)*2.5))
 else if(t<12.6)draw(preview,"draw",false,(t-8.6)*2.5,0,true)
 else if(t<13.6)draw(preview,"ready")
 else draw(preview,"win",false,10,0,true)
 return preview.toDataURL().split(",")[1]
}

const [device,state]=document.body.dataset.frame.split("-")
draw(document.querySelector("canvas"),state,device==="board")
window.painted=true
