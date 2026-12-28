// Match the rescue layers in catch-restyle/sprites.mjs and CargoArt's 412-unit field.
export function makeScene(paint, landscape) {
  function layer(name, w, h, x, y) {
    const canvas = document.createElement("canvas");
    canvas.width = w;
    canvas.height = h;
    const c = canvas.getContext("2d");
    c.translate(x, y);
    paint(c, "rescue", "open", landscape, name);
    return canvas;
  }
  const deck = layer("backing", 720, 1600, 0, 0);
  const housing = layer("housing", 720, 184, 0, -177);
  const pod = layer("pod", 276, 300, 138, 150);
  const net = layer("net", 304, 204, 152, 24);
  const burst = layer("burst", 436, 400, 218, 264);
  const ice = "#f6ffff", amber = "#ff8555", gold = "#ffdf54", ink = "#080e32";
  const clamp = t => Math.max(0, Math.min(1, t));
  const scale = 55 / 96, height = 1600 * 412 / 720;

  return function draw(canvas, time) {
    const c = canvas.getContext("2d");
    c.setTransform(canvas.width / 412, 0, 0, canvas.height / height, 0, 0);
    function box(x, y, w, h, r, top, bottom = top, edge, line = 2) {
      const g = c.createLinearGradient(x, y, x, y + h);
      g.addColorStop(0, top);
      g.addColorStop(1, bottom);
      c.beginPath();
      c.roundRect(x, y, w, h, r);
      c.fillStyle = g;
      c.fill();
      if (edge) {
        c.lineWidth = line;
        c.strokeStyle = edge;
        c.stroke();
      }
    }
    function label(text, x, y, size, color = ice) {
      c.textAlign = "center";
      c.textBaseline = "middle";
      c.font = "900 " + size + "px Arial, sans-serif";
      c.fillStyle = color;
      c.fillText(text, x, y + size * 0.045);
    }
    function panel(x, y, w, h) {
      box(x+1,y+1,w-2,h-2,10,"#b5cbd7","#465768","#030912");
      box(x+3,y+3,w-6,h-6,8,"#263b50","#060e1a","#030912",1.5);
      box(x+12,y+4,w-24,1,0.5,"#bbdeff91");
    }
    const card = time >= 1200;
    const rim = card ? 678 : height - 260;
    const track = rim + 131 * scale;
    c.drawImage(deck,0,0,720,1233,0,0,412,track);
    c.drawImage(deck,0,1233,720,367,0,track,412,height-track);
    c.drawImage(housing,0,154-92*412/720,412,184*412/720);
    panel(14,13,313,56);
    label("1 / 6",67,41,21,amber);
    label("Level 1",168,41,16);
    label("0 pts",275,41,18,gold);
    panel(337,10,62,62);
    for (const x of [358,372]) box(x,30,6,22,1,ice);
    label("3 + 4 = ?",206,151,41);

    if (card) {
      box(29,214,354,268,24,"#253475",ink,gold,3);
      label("8 is 1 too many",206,248,23,gold);
      for (let i=0;i<7;i++) box(206+(i-3)*39-13.32,325.68,26.64,26.64,14,i<3?gold:"#52ffeb");
      label("Join 3 and 4",206,415,18,"#b9ceff");
      label("3 + 4 = 7",206,450,29);
      box(46,520,320,58,18,"#fff99d","#ff961a",ice,3);
      label("Continue",206,548,23,ink);
    } else {
      const y = height - 95;
      panel(16,y,380,75);
      label(time<0?"Slide to catch":time<180?"Pod landed":"Wrong pod!",206,y+22,20,time<0?ice:amber);
      box(57,y+48,298,9,4,"#030912","#030912","#718997");
      box(176,y+41,60,22,5,ice,"#354455","#030912");
      box(183.5,y+49,45,6,2,"#030912");
      box(185.5,y+50.5,41,3,1,amber);
    }

    function cargo(x, y, value, edge) {
      c.drawImage(pod,x-138,y-150);
      if (edge) {
        c.beginPath();
        c.roundRect(x-51,y-41,102,86,26);
        c.lineWidth = 6;
        c.strokeStyle = edge;
        c.stroke();
      }
      label(value,x,y-2,77);
    }
    c.save();
    c.translate(206,rim);
    c.scale(scale,scale);
    const mark = time >= 180 && time < 680;
    if (time < 0) {
      for (const [i,n] of [6,8,7].entries())
        cargo((i-1)*134/scale,-61+time*0.09,n);
    } else if (card) {
      cargo(134/scale,-36,7,"#74ffc0");
      cargo(0,-23,8);
    } else if (time < 680) {
      const t = clamp(time/180);
      const y = -23 - 38*(1-t)**2 + 6*Math.sin(Math.PI*t);
      cargo(0,y,8,mark?"#ff5264":null);
      if (mark) {
        c.save();
        c.translate(0,-218);
        const pop = 1 + 0.13*Math.sin(Math.PI*clamp((time-180)/140));
        c.scale(pop,pop);
        box(-44,-44,88,88,44,"#ff5866","#c21843",ice,5);
        c.lineCap = "round";
        c.lineWidth = 12;
        c.beginPath();
        c.moveTo(-17,-17); c.lineTo(17,17);
        c.moveTo(-17,17); c.lineTo(17,-17);
        c.stroke();
        c.restore();
      }
    } else {
      const t = clamp((time-680)/520);
      c.save();
      c.globalAlpha = 1-clamp((t-0.28)/0.65);
      const size = 0.48 + t*0.65;
      c.drawImage(burst,-218*size,-264*size-15,436*size,400*size);
      c.restore();
      // Separate the actual shell along a jagged seam and let both halves fall.
      for (const side of [-1,1]) {
        c.save();
        c.globalAlpha = 1-clamp((t-0.45)/0.45);
        c.translate(side*185*t,-23-390*t+570*t*t);
        c.rotate(side*t*1.65);
        c.beginPath();
        c.moveTo(0,-150);
        for (const [x,y] of [[-11,-75],[12,-48],[-9,-14],[8,6],[-12,28],[4,61],[0,90],[side*130,90],[side*130,-150]]) c.lineTo(x,y);
        c.clip();
        c.drawImage(pod,-138,-150);
        c.restore();
      }
    }
    c.drawImage(net,-152,-24);
    c.restore();
  };
}
