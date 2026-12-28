// Bake once per setting. The moving targets and impact sprites sit above this layer.
export function landscape(c, theme, random, noiseOnly = false) {
  const grid = Float32Array.from({ length: 65536 }, random);
  const at = (x, y) => grid[(x & 255) + 256 * (y & 255)];
  function noise(x, y) {
    const i = Math.floor(x),
      j = Math.floor(y);
    let a = x - i,
      b = y - j;
    a *= a * (3 - 2 * a);
    b *= b * (3 - 2 * b);
    return (
      (1 - b) * ((1 - a) * at(i, j) + a * at(i + 1, j)) +
      b * ((1 - a) * at(i, j + 1) + a * at(i + 1, j + 1))
    );
  }
  function cloud(x, y) {
    let v = 0;
    for (let f = 0.54; f > 0.006; f *= 0.52) {
      v += f * (noise(x, y) - 0.5);
      [x, y] = [1.72 * x - y, x + 1.72 * y];
    }
    return v;
  }
  if (noiseOnly) return cloud;
  const rush = theme === "rush",
    ice = theme === "rescue",
    ore = theme === "ore";
  const sky = {
    cell: [38, 206, 245],
    rescue: [182, 198, 255],
    ore: [255, 128, 54],
    rush: [102, 110, 255],
  }[theme];
  const sun = ore ? 193 : 525;
  const frame = c.createImageData(720, 1600);
  const ridges = Array.from({ length: 4 }, (_, k) =>
    Float32Array.from(
      { length: 720 },
      (_, x) =>
        1045 +
        k * 80 -
        Math.abs(x - 340) * (0.45 - 0.07 * k) +
        cloud(x / 160, k * 13 + 42) * (ice ? 515 : 330),
    ),
  );
  for (let y = 0; y < 1600; y++) {
    for (let x = 0; x < 720; x++) {
      const dx = x - sun;
      const h = 1000 + dx * dx * 0.00026;
      const warp = cloud(x / 267, y / 203);
      const mist = cloud(x / 122 + warp * 2, y / 71 + warp * 3);
      let light,
        base,
        heat = 0;
      if (rush) {
        const r = Math.hypot(x - 360, y - 630);
        const band = Math.abs(y - 850 + x * 0.7 + warp * 540);
        light =
          0.04 +
          0.8 * Math.exp(-r / 188) +
          Math.max(0, mist + 0.24) * Math.exp(-band / 130);
        base = 4 + light * 14;
      } else {
        const d = Math.abs(y - h);
        const band = Math.abs(y - 965 + x * 0.42 + warp * 355);
        light =
          0.026 +
          (0.85 + mist) * Math.exp(-d / 132) +
          Math.max(0, mist + 0.2) * 0.65 * Math.exp(-band / 115);
        base = 5 + light * 18;
        heat = 240 * Math.exp(-Math.abs(dx) / 135 - d / 55);
        for (let k = 0; k < 4; k++) {
          const ridge = ridges[k][x];
          if (y < ridge) continue;
          const rock = cloud((x + y * 0.46) / 38, y / 86) + mist * 0.72;
          const slope = Math.max(0, rock + 0.08) * Math.exp((ridge - y) / 97);
          light =
            (0.24 + 0.12 * mist) * Math.exp(-k) + slope * (ice ? 0.64 : 0.37);
          base = 6 + Math.max(0, rock + 0.25) * 9 + (ice ? 97 : 22) * slope;
          heat *= 0.31;
        }
      }
      const i = (x + y * 720) * 4;
      frame.data[i] = base + light * sky[0] + heat;
      frame.data[i + 1] = base + 4 + light * sky[1] + heat * 0.83;
      frame.data[i + 2] = base + 12 + light * sky[2] + heat * 0.57;
      frame.data[i + 3] = 255;
    }
  }
  c.putImageData(frame, 0, 0);
  return cloud;
}
