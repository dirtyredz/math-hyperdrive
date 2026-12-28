// Runs inside the capture page. All distances are in chamber coordinates.
export function combustion(canvas) {
  let seed = 712;
  const random = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  const lattice = Float32Array.from({ length: 65536 }, random);
  const sample = (x, y) => lattice[(x & 255) + 256 * (y & 255)];
  const mix = (a, b, t) => a + (b - a) * t;
  const smooth = (t) => t * t * (3 - 2 * t);
  function noise(x, y) {
    const i = Math.floor(x),
      j = Math.floor(y),
      u = smooth(x - i);
    return mix(
      mix(sample(i, j), sample(i + 1, j), u),
      mix(sample(i, j + 1), sample(i + 1, j + 1), u),
      smooth(y - j),
    );
  }
  function turbulence(x, y) {
    let v = 0;
    for (let i = 0, a = 0.54; i < 5; i++, a *= 0.5) {
      v += a * (noise(x, y) - 0.5);
      [x, y] = [1.8 * x - y, x + 1.8 * y];
    }
    return v;
  }
  const blast = canvas.dataset.mode === "blast";
  const ctx = canvas.getContext("2d");
  const pixels = ctx.createImageData(canvas.width, canvas.height);
  const ramp = [
    [32, 37, 63, 0],
    [91, 91, 119, 140],
    [37, 30, 47, 215],
    [105, 41, 40, 212],
    [225, 54, 15, 214],
    [255, 104, 15, 242],
    [255, 183, 43, 251],
    [255, 237, 131, 255],
    [255, 255, 239, 255],
  ];
  function paint(index, value, opacity) {
    const t = Math.max(0, Math.min(7.999, value)),
      i = Math.floor(t);
    for (let k = 0; k < 4; k++)
      pixels.data[index + k] =
        mix(ramp[i][k], ramp[i + 1][k], t - i) * (k === 3 ? opacity : 1);
  }
  // Warp the sampling field twice so curls persist at several scales.
  for (let j = 0; j < canvas.height; j++)
    for (let i = 0; i < canvas.width; i++) {
      const x = i / 2 - 220,
        y = j / 2 - 120,
        index = 4 * (i + j * canvas.width);
      if (blast) {
        const u = x / 35,
          v = y / 28;
        const warp = turbulence(u, v);
        const clouds = turbulence(u + warp * 2, v + 2 * turbulence(v, u + 7));
        const radius = Math.hypot(x / 150, y / 91);
        const angle = Math.atan2(y * 1.5, x);
        const lobes = noise(Math.cos(angle) * 4, Math.sin(angle) * 4) - 0.5;
        const density = 1 - radius + 0.22 * lobes + clouds * 0.78;
        paint(
          index,
          1.95 + 7.9 * density + 2.6 * warp,
          Math.min(1, (1.19 - radius) * 6),
        );
      } else {
        const side = Math.sign(x),
          rise = 84 - y;
        if (rise < -10 || Math.abs(x) < 42) continue;
        const u = (Math.abs(x) - 104) / 16,
          v = rise / 33 + side * 21;
        const curl = turbulence(u * 0.69, v * 0.9);
        const drift = rise * 0.12 + curl * (27 + rise * 0.46);
        const detail = turbulence(u + curl * 2, v);
        const dx = Math.abs(x) - 104 - drift;
        const smoke =
          2.3 - rise / 86 - Math.abs(dx) / (14 + rise * 0.14) + detail * 3;
        const flame =
          8.9 -
          rise / (side < 0 ? 16 : 13) -
          Math.abs(dx + detail * 22) / 4.6 +
          detail * 8.5 +
          curl * 3;
        const tongue =
          6.4 -
          rise / 14 -
          Math.abs(dx + side * 16 - 9 * curl) / 3.5 +
          5 * detail;
        const base = (rise + 9) / 1.8 - Math.abs(dx) / 6 + detail * 5;
        paint(
          index,
          Math.min(base, Math.max(smoke, flame, tongue)),
          Math.min(1, (190 - rise) / 42),
        );
      }
    }
  ctx.putImageData(pixels, 0, 0);
  ctx.scale(2, 2);
  ctx.translate(220, 120);
  ctx.globalCompositeOperation = "lighter";
  function bloom(x, y, w, h, color) {
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(w, h);
    const light = ctx.createRadialGradient(0, 0, 0, 0, 0, 1);
    light.addColorStop(0, color);
    light.addColorStop(1, "#ff390000");
    ctx.fillStyle = light;
    ctx.fillRect(-1, -1, 2, 2);
    ctx.restore();
  }
  if (blast) {
    bloom(0, 0, 184, 94, "#ffb43e9a");
    bloom(0, 0, 218, 7, "#fff8cce0");
  } else
    for (const side of [-1, 1]) {
      bloom(side * 105, 61, 69, 73, "#ff5600b0");
      bloom(side * 105, 79, 44, 6, "#ffae4ec0");
    }
  for (let i = 0; i < (blast ? 330 : 135); i++) {
    const a = random() * Math.PI * 2,
      r = 55 + random() * 150;
    const dx = blast ? Math.cos(a) : (random() - 0.44) * 0.94,
      dy = blast ? Math.sin(a) * 0.57 : -1;
    const height = random() * 143;
    const x = blast
      ? r * dx
      : Math.sign(Math.cos(a)) * (105 + height * dx + random() * 36 - 15);
    const y = blast ? r * dy : 80 - height;
    const size = 0.28 + random() ** 3 * 1.35;
    ctx.save();
    ctx.translate(x, y);
    ctx.rotate(Math.atan2(dy, dx));
    if (i % 9 === 0 && blast) {
      ctx.globalCompositeOperation = "source-over";
      ctx.rotate(a * 7);
      ctx.scale(size + 1, size + 1);
      ctx.fillStyle = "#191831";
      ctx.strokeStyle = "#ff9b48";
      ctx.lineWidth = 0.5;
      ctx.beginPath();
      ctx.moveTo(-4, 0);
      ctx.lineTo(1, -1.8);
      ctx.lineTo(3, 0.6);
      ctx.lineTo(0, 1);
      ctx.fill();
      ctx.stroke();
    } else {
      const len = size * (1 + random() ** 4 * (blast ? 32 : 8));
      bloom(0, 0, len * 1.7 + 2, size * 4, "#ff5400aa");
      ctx.fillStyle = i % 3 ? "#ff9a37" : "#fffcca";
      ctx.beginPath();
      ctx.ellipse(0, 0, len, size * 0.52, 0, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }
}
