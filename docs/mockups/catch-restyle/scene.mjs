export function paint(c, theme, state, landscape, layer) {
  const miss = state === "miss";
  const caught = state === "catch";
  const green = "#74ffc0";
  let seed = theme === "ore" ? 184 : theme === "rescue" ? 98 : 4394;
  const rand = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  const rush = theme === "rush",
    ore = theme === "ore",
    rescue = theme === "rescue";
  const cyan = ore ? "#ffba59" : rescue ? "#ff8555" : "#68f6ff",
    white = "#f6fcff",
    dark = "#030912";
  const steel = [
    "#273545",
    "#b5cbd7",
    "#526878",
    "#192433",
    "#465768",
    "#0a1323",
  ];
  const chrome = [
    "#253447",
    "#a2bcc8",
    "#fffcf2",
    "#718997",
    "#354455",
    "#141e30",
    "#5f7687",
    "#101723",
  ];
  const glass = ["#263b50", "#101e30", "#081220", "#060e1a"];
  const pi = Math.PI;
  function grad(x, y, w, h, colors) {
    const g = c.createLinearGradient(x, y, x + w, y + h);
    colors.forEach((s, i) => g.addColorStop(i / (colors.length - 1), s));
    return g;
  }
  function shape(p, f, s, w = 1) {
    if (f) {
      c.fillStyle = f;
      c.fill(p);
    }
    if (s) {
      c.strokeStyle = s;
      c.lineWidth = w;
      c.stroke(p);
    }
  }
  const path = (d, ...a) => shape(new Path2D(d), ...a);
  function box(x, y, w, h, f, r = 0, s, l) {
    const p = new Path2D();
    p.roundRect(x, y, w, h, r);
    shape(p, Array.isArray(f) ? grad(x, y, 0, h, f) : f, s, l);
  }
  function oval(x, y, a, b, ...args) {
    const p = new Path2D();
    p.ellipse(x, y, a, b, 0, 0, pi * 2);
    shape(p, ...args);
  }
  function group(x, y, fn, s = 1, r = 0) {
    c.save();
    c.translate(x, y);
    c.rotate(r);
    c.scale(s, s);
    fn();
    c.restore();
  }
  function mirror(fn) {
    c.save();
    fn();
    c.scale(-1, 1);
    fn();
    c.restore();
  }
  function glow(x, y, w, h, color, alpha = 1) {
    c.save();
    c.globalCompositeOperation = "lighter";
    c.globalAlpha = alpha;
    c.translate(x, y);
    c.scale(w, h);
    const g = c.createRadialGradient(0, 0, 0, 0, 0, 1);
    g.addColorStop(0, color);
    g.addColorStop(0.28, color + "66");
    g.addColorStop(1, color + "00");
    box(-1, -1, 2, 2, g);
    c.restore();
  }
  function label(x, y, t, size, color = white, bold = 700) {
    c.save();
    c.textAlign = "center";
    c.textBaseline = "middle";
    c.font = bold + " " + size + 'px "Segoe UI",sans-serif';
    c.shadowColor = "#000";
    c.shadowBlur = 6;
    c.shadowOffsetY = 2;
    c.fillStyle = color;
    c.fillText(t, x, y);
    c.restore();
  }
  function lamp(x, y, w = 10, color = cyan) {
    box(x - 3, y - 3, w + 6, 11, dark, 3);
    box(x, y, w, 5, color, 2);
    glow(x + w / 2, y + 2, w * 1.7, 21, color, 0.62);
  }
  function panel(x, y, w, h) {
    box(x - 3, y - 3, w + 6, h + 8, steel, 16, dark, 3);
    box(x, y, w, h, glass, 13, "#030818", 2);
    box(x + 16, y + 1, w - 32, 1, "#bbdeff91");
  }
  function pause(x, y) {
    panel(x - 48, y - 48, 96, 96);
    for (const k of [-1, 1]) box(x + k * 11 - 5, y - 19, 10, 38, white, 2);
  }
  const object = layer && layer !== "backing";
  const cloud = landscape(c, theme, rand, object);
  if (!object)
  for (let i = 0; i < 1370; i++) {
    const x = 720 * rand(),
      y = (rush ? 1480 : 900) * rand(),
      s = rand() ** 6;
    box(x, y, s * 2 + 0.7, s * 2 + 0.7, "#dfedff87");
    if (s > 0.92) glow(x, y, 9, 9, "#91d4ff", 0.44);
  }
  function deck() {
    for (const k of [1, -1])
      group(k === 1 ? 0 : 720, 0, () => {
        c.scale(k, 1);
        for (let j = 0; j < 32; j++) {
          const x = rand() * 300,
            h = rand() * 145 * (1 - x / 330);
          box(x, 1130 - h, 17, h + 80, "#09121c");
          box(x, 1120 - h, 2, 18, "#09121c");
          if (j % 4 === 0) lamp(x, 1136 - h, 3, "#ff602b");
        }
        if (!rescue) {
          path(
            "M0 1160V504L29 561V813L85 1033V1160Z",
            grad(0, 0, 84, 0, steel),
          );
          for (let i = 0; i < 17; i++) {
            box(0, 580 + i * 30, 26, 21, glass);
            if (i % 4 === 0) lamp(9, 589 + i * 30, 8);
          }
        }
      });
    box(0, 1135, 720, 465, ["#384859", "#111d2b", "#040a16", "#09111e"]);
    for (let i = -12; i <= 12; i++) {
      path(
        "M" + (360 + i * 43) + " 1135 l" + i * 117 + " 380",
        null,
        "#050912",
        3,
      );
    }
    for (let i = 0; i < 15; i++) {
      let y = 1135 + 2 * i * i;
      box(0, y, 720, 2, "#000712");
      box(0, y + 2, 720, 1, "#607384");
    }
    for (let i = 0; i < 80; i++)
      box(
        rand() * 720,
        1140 + rand() * 231,
        rand() * 80,
        rand() * 3,
        "#b5d9ff17",
      );
    box(0, 1220, 720, 27, steel);
    box(0, 1228, 720, 10, dark);
    for (let i = 0; i < 18; i++) box(i * 42, 1231, 26, 3, "#9cb9c5");
  }
  function dock() {
    oval(0, 143, 139, 18, "#00081baa");
    glow(0, 132, 151, 47, cyan, 0.42);
    if (ore) {
      mirror(() => {
        for (const x of [32, 83]) {
          oval(x, 119, 30, 30, dark, "#485463", 4);
          oval(x, 119, 19, 19, grad(x, 99, 0, 40, chrome));
          oval(x, 119, 9, 9, dark);
        }
        path("M0 111H113L96 76H0Z", grad(0, 75, 0, 38, steel), dark, 3);
        path(
          "M6 79L64 56L103 -19L114 -12L91 59L48 87Z",
          grad(0, -12, 0, 99, ["#ffe5ac", "#da7220", "#5b2c18"]),
          dark,
          4,
        );
      });
      path("M-99 -9H99L61 70H-61Z", grad(0, -9, 0, 80, steel), dark, 4);
      for (let i = -4; i <= 4; i++)
        path("M" + i * 20 + " 0 l" + -i * 7 + " 56", null, dark, 6);
      box(-75, 45, 150, 23, ["#ffe2a1", "#ef9228", "#91431c"]);
      for (let i = -3; i < 4; i++)
        path("M" + i * 20 + " 45l-12 23h10l12 -23Z", dark);
    } else if (rescue) {
      mirror(() => {
        path(
          "M0 87L62 71L101 33L120 49L95 110L48 136H0Z",
          grad(0, 44, 0, 96, chrome),
          dark,
          3,
        );
        path("M0 97L85 81L71 104L0 121Z", "#963c20");
        box(61, 97, 53, 28, steel, 7);
        lamp(70, 108, 33, "#83eaff");
        path(
          "M49 88L94 -18L106 -14L72 92Z",
          grad(57, 0, 30, 12, chrome),
          dark,
          2,
        );
      });
      path("M-96 -5Q0 146 96 -5Q0 181 -96 -5", "#ff7644", "#ffc488", 2);
      for (let i = -4; i <= 4; i++)
        path("M" + i * 20 + " 4L0 80", null, "#cde1ff94", 2);
    } else {
      box(-66, 40, 132, 100, grad(-65, 0, 130, 0, chrome), 13, dark, 3);
      for (let i = 0; i < 6; i++) box(-58, 62 + i * 11, 116, 6, dark);
      mirror(() => {
        box(63, 26, 36, 104, grad(64, 0, 34, 0, steel), 5, dark, 3);
        box(79, -26, 27, 82, chrome, 4, dark, 3);
        lamp(85, -16, 15);
      });
      oval(0, 18, 103, 42, grad(0, -20, 0, 82, steel), dark, 4);
      oval(0, 0, 99, 31, dark, "#b5d6e9", 4);
      oval(0, 0, 84, 23, "#0c3445", cyan, 4);
      glow(0, 0, 134, 82, cyan, 0.65);
      for (let i = -2; i <= 2; i++) glow(i * 26, -29, 15, 98, cyan, 0.45);
    }
    mirror(() => lamp(81, -5, 17));
    lamp(-28, 91, 56);
  }

  function rock() {
    const p = new Path2D();
    for (let i = 0; i < 47; i++) {
      const t = (i * 2 * pi) / 47,
        r = 74 + rand() * 17 + Math.sin(t * 4) * 6;
      p.lineTo(Math.cos(t) * r, Math.sin(t) * r);
    }
    p.closePath();
    c.save();
    c.clip(p);
    const m = c.getTransform();
    const x = Math.round(m.e),
      y = Math.round(m.f);
    const buffer = c.createImageData(200, 200);
    function height(u, v) {
      return 43 * cloud(u / 30, v / 30) - 0.005 * (u * u + v * v);
    }
    for (let j = -100; j < 100; j++)
      for (let i = -100; i < 100; i++) {
        const a = i + x,
          b = j + y,
          h = height(i, j);
        const l = Math.max(0, height(i - 1, j - 1) - h + 1.4) * 28;
        const seam = Math.max(0, 1 - Math.abs(cloud(a / 39, b / 36)) * 20) ** 3;
        const fire = seam + Math.max(0, (Math.hypot(i, j) - 62) / 23) ** 2;
        const n = ((j + 100) * 200 + i + 100) * 4;
        buffer.data.set(
          [
            Math.min(255, 37 + l + fire * 350),
            Math.min(255, 23 + l * 0.82 + fire * 116),
            Math.min(255, 19 + l * 0.71 + fire * 21),
            255,
          ],
          n,
        );
      }
    const tex = document.createElement("canvas");
    tex.width = tex.height = 200;
    tex.getContext("2d").putImageData(buffer, 0, 0);
    c.drawImage(tex, -100, -100);
    c.restore();
    shape(p, null, "#ffc36c", 2);
    oval(0, 0, 51, 51, "#120c0ae8", "#e69445", 2);
  }
  function target(n) {
    glow(0, 0, 137, 149, cyan, 0.35);
    if (ore) {
      for (let i = 0; i < 135; i++) {
        const h = rand() ** 2;
        const x = (rand() - 0.5) * (154 - 90 * h),
          y = -37 - h * 134;
        glow(x, y, rand() * 20, rand() * 45, "#ff540c", 0.58);
        box(x, y, 1, rand() * 10, "#ffce77");
      }
      rock();
    } else if (rescue) {
      for (const i of [-3, -2, -1, 1, 2, 3])
        path("M" + i * 32 + " -82L" + i * 13 + " -38", null, "#cadaeb", 1.7);
      for (let i = -3; i <= 2; i++) {
        const x = i * 32;
        path(
          "M" +
            x +
            " -82 Q" +
            x * 0.71 +
            " -143 0 -141 Q" +
            (x + 32) * 0.71 +
            " -143 " +
            (x + 32) +
            " -82 q-16 -10 -32 0",
          grad(
            x,
            -100,
            30,
            0,
            i % 2
              ? ["#813920", "#ff8951", "#ed461c"]
              : ["#738498", "#fffefa", "#b5c3d3"],
          ),
        );
      }
      path(
        "M-77 38L-54 -35L-32 -52H32L54 -35L77 38L61 61H-61Z",
        grad(-76, 0, 152, 0, chrome),
        dark,
        3,
      );
      mirror(() => {
        box(56, 4, 9, 17, steel, 2);
        box(54, 6, 13, 4, dark);
      });
      box(-70, 39, 140, 18, ["#ffc58b", "#da4817", "#802d1e"], 6);
      box(-51, -41, 102, 86, glass, 26, "#bfc9d0", 3);
      mirror(() => lamp(56, 23, 9, "#ffe3a0"));
    } else {
      for (const x of [-50, 50]) glow(x, -67, 21, 95, cyan, 0.45);
      box(-68, -82, 136, 164, grad(-68, 0, 136, 0, chrome), 18, dark, 3);
      for (const x of [-66, 48]) {
        box(
          x,
          -63,
          18,
          126,
          grad(x, 0, 18, 0, ["#077288", "#deffff", "#23eaff", "#044658"]),
          6,
        );
        glow(x + 10, 0, 34, 112, cyan, 0.6);
      }
      box(-48, -56, 96, 112, glass, 9, "#7198a4", 2);
      for (const y of [-83, 60]) {
        box(-73, y, 146, 23, grad(-73, 0, 146, 0, chrome), 6, dark, 2);
        for (let i = -7; i <= 7; i++) box(i * 9, y + 4, 4, 14, "#0b16249c");
        lamp(-20, y + 9, 40);
      }
    }
    if (!layer) label(0, -3, n, 77);
  }
  function crash() {
    const plasma = ore ? "#ff5009" : rescue ? "#ff7041" : "#19dfff";
    const fire = c.createImageData(220, 200);
    for (let j = 0; j < 200; j++)
      for (let i = 0; i < 220; i++) {
        const x = i - 110,
          y = 184 - j;
        const t = cloud((x + c.getTransform().e) / 52, y / 54);
        const heat = Math.max(0, 1 - Math.hypot(x / 86, y / 130) + t * 1.6);
        const k = (j * 220 + i) * 4;
        fire.data[k] = heat * (ore || rescue ? 480 : 220);
        fire.data[k + 1] = heat * (ore || rescue ? 206 : 367);
        fire.data[k + 2] = heat * (ore || rescue ? 52 : 480);
        fire.data[k + 3] =
          255 *
          Math.min(1, heat * 2) *
          Math.min(1, i / 18, (220 - i) / 18, j / 18, (200 - j) / 16);
      }
    const flames = document.createElement("canvas");
    flames.width = 220;
    flames.height = 200;
    flames.getContext("2d").putImageData(fire, 0, 0);
    c.drawImage(flames, -110, -184);
    for (let i = 0; i < 210; i++) {
      const x = (rand() - 0.5) * 180,
        y = -(rand() ** 2) * 170;
      const t = cloud(x / 37, y / 31) + 0.47 + y / 330;
      if (t > 0) glow(x, y, 8 + rand() * 30, rand() * 46, plasma, t * 0.46);
    }
    for (let i = 0; i < 116; i++) {
      const t = rand() * pi,
        r = 45 + rand() ** 2 * 178;
      const x = Math.cos(t) * r * 0.7,
        y = -Math.sin(t) * r;
      group(
        x,
        y,
        () => {
          if (i % 4 === 0)
            path(
              ore
                ? "M-10 -3L1 -12L12 -5L6 8L-4 5Z"
                : rescue
                  ? "M-12 -5Q3 -11 16 1L4 8Z"
                  : "M-5 -12L5 -10V9H-6Z",
              grad(
                0,
                -7,
                0,
                14,
                ore ? ["#c55414", dark] : i % 8 ? steel : [cyan, dark],
              ),
              "#ffae65",
              1,
            );
          else box(0, 0, rand() * 32, rand() * 2 + 0.6, "#ffcf74");
        },
        1,
        -t,
      );
    }
    glow(0, 0, 153, 93, plasma);
    glow(0, -22, 81, 87, "#ffdb86");
    glow(0, 2, 216, 9, "#ffbf68");
    glow(0, 25, 71, 107, plasma, 0.67);
  }
  function catchFrame() {
    deck();
    panel(28, 45, 530, 94);
    label(119, 90, "1 / 6", 35, cyan);
    label(296, 90, "Level 1", 28);
    label(471, 90, caught ? "10 pts" : "0 pts", 32, "#ffd18a");
    pause(641, 92);
    housing();
  }
  function housing() {
    group(360, 269, () => {
      mirror(() => {
        path(
          "M167 -50H239L365 -88V-45L309 28H172Z",
          grad(0, -70, 0, 102, steel),
          dark,
          3,
        );
        for (let i = 0; i < 6; i++)
          path("M" + (207 + 14 * i) + " -24l-12 28", null, dark, 8);
        lamp(266, 12, 48);
      });
      panel(-201, -73, 402, 145);
      lamp(-60, 67, 120);
      if (!layer) label(0, -7, caught ? "1 + 1 = 2" : "1 + 1 = ?", 72);
    });
  }
  function recovery() {
    if (caught) {
      group(594, 1102, () => {
        glow(0, -38, 230, 258, green, 0.45);
        // Draw the scoop and net in front, or tuck the cell inside the rim.
        if (ore || rescue) {
          group(0, ore ? -55 : -23, () => target(2));
          dock();
        } else {
          dock();
          c.save();
          c.clip(new Path2D("M-100 -230H100V0Q0 44 -100 0Z"));
          group(0, -58, () => target(2));
          c.restore();
        }
        glow(0, 5, 123, 18, green, 0.74);
        lamp(-28, 91, 56, green);
        mirror(() => lamp(81, -5, 17, green));
      });
      group(360, 793, () => {
        glow(0, 0, 226, 110, green, 0.24);
        box(-157, -46, 314, 92, glass, 46, green, 3);
        path("M-126 0l17 17 33 -36", null, green, 10);
        label(35, -2, "+10 points", 40, green);
      });
    } else {
      [4, 0, 2].forEach((n, i) =>
        group(126 + 234 * i, miss ? 1102 : [530, 551, 524][i], () =>
          miss ? crash() : target(n),
        ),
      );
      group(246, 1102, dock);
    }
    panel(29, 1379, 662, 167);
    label(
      360,
      1427,
      caught
        ? ore
          ? "Ore caught!"
          : rescue
            ? "Pod caught!"
            : "Cell caught!"
        : miss
          ? "Missed the catch!"
          : "Slide to catch",
      37,
      caught ? green : miss ? "#ffbc68" : white,
    );
    box(103, 1484, 514, 16, steel, 6);
    box(103, 1486, 514, 9, dark, 4);
    const handle = caught ? 503 : 212;
    box(handle, 1471, 105, 40, chrome, 9, dark, 2);
    lamp(handle + 17, 1488, 71, caught ? green : cyan);
  }

  function hoop(n) {
    oval(0, 0, 95, 95, "#071426d9", grad(-80, -81, 159, 163, chrome), 19);
    oval(0, 0, 80, 80, null, cyan, 3);
    for (let j = 0; j < 12; j++)
      group(
        0,
        0,
        () => {
          box(-21, -103, 42, 17, steel, 3, dark, 2);
          lamp(-16, -99, 32);
        },
        1,
        (j * pi) / 6,
      );
    glow(0, 0, 123, 123, "#1174bf", 0.48);
    if (!layer) label(0, -4, n, 99);
  }
  function fighter() {
    mirror(() => {
      path(
        "M0 -129L29 -39L112 37L115 65L44 45L30 73H0Z",
        grad(0, -80, 0, 159, chrome),
        dark,
        3,
      );
      path("M30 -17L96 43L45 27Z", "#182334");
      path("M81 13L95 26L98 56L83 52Z", "#dd4c22");
      box(29, -9, 30, 86, grad(29, 0, 30, 0, chrome), 10, dark, 2);
      box(27, 58, 34, 16, steel, 3);
      glow(44, 94, 21, 68, "#00baff");
      lamp(32, 74, 24);
      path("M0 -129L19 -74L35 49L0 73Z", grad(0, 0, 35, 0, chrome));
    });
    path(
      "M0 -89 Q-21 -57 -17 -4L0 -14L17 -4Q21 -57 0 -89",
      grad(0, -83, 0, 79, ["#cbfeff", "#126384", "#030b1a"]),
      dark,
      3,
    );
    lamp(-13, 53, 26);
  }
  function tunnel() {
    group(360, 618, () => {
      for (let i = 0; i < 240; i++)
        group(
          0,
          0,
          () => {
            const r = 140 + rand() * 570;
            box(r, 0, rand() * r * 0.25, rand() * 2, "#cef4ff71");
          },
          1,
          rand() * pi * 2,
        );
      for (const r of [93, 172, 293, 480, 670]) {
        c.globalAlpha = Math.min(1, r / 620);
        oval(0, 0, r, r, null, grad(-r, -r, r * 2, r * 2, steel), r * 0.065);
        for (let i = 0; i < 36; i++)
          group(
            0,
            0,
            () => {
              box(
                -r * 0.074,
                -r * 1.03,
                r * 0.148,
                r * 0.064,
                glass,
                2,
                "#607d9d",
              );
              if (i % 3 === 0)
                lamp(-r * 0.05, -r, r * 0.1, i % 2 ? "#507eff" : "#73eaff");
            },
            1,
            (i * pi) / 18,
          );
      }
      c.globalAlpha = 1;
      glow(0, 0, 293, 286, "#5676ff", 0.55);
    });
  }
  function comet() {
    for (let i = 0; i < 400; i++) {
      const t = rand();
      glow(
        191 + 389 * t,
        496 - 164 * t + (rand() - 0.5) * (13 + 105 * t),
        18,
        9,
        "#51adff",
        0.45 * (1 - t),
      );
    }
    glow(191, 496, 93, 90, "#44baff");
    glow(191, 496, 39, 35, white);
    glow(191, 496, 157, 4, "#aafaff");
  }
  function rushFrame() {
    [4, 3, 5].forEach((n, i) =>
      group(
        360 + (i - 1) * (miss ? 230 : 172),
        miss ? 823 : 642,
        () => hoop(n),
        miss ? 1 : 0.61,
      ),
    );
    panel(29, 53, 662, 254);
    label(184, 102, "Comet Rush", 40, cyan);
    label(592, 102, "Level 1", 29);
    label(181, 188, "Count the dots", 32);
    for (let i = 0; i < 8; i++)
      box(66 + i * 56, 256, 46, 14, dark, 4, "#70879f", 2);
    label(596, 261, "0 / 8", 32, "#ffc166");
    for (let i = 0; i < 5; i++) {
      const dot = (x, y) =>
        oval(
          x,
          y,
          18,
          18,
          grad(x, y - 18, 0, 36, ["#fff6c8", "#ffbf32", "#db7019"]),
          "#fff5bd",
          2,
        );
      dot(373 + i * 62, 189);
    }
    if (miss) {
      panel(31, 968, 658, 350);
      label(360, 1030, "Missed the rings!", 42, "#ffba65");
      for (let i = 0; i < 5; i++) {
        const x = 220 + i * 70;
        oval(x, 1114, 20, 20, "#ffbf32", "#fff5bd", 2);
        label(x, 1173, i + 1, 31, cyan);
      }
      label(360, 1255, "5 dots need ring 5.", 38);
    } else {
      group(360, 1040, fighter);
      panel(27, 1206, 666, 342);
      label(360, 1253, "Steer, then tap Fly through in time!", 32, cyan);
      [4, 3, 5].forEach((n, i) => {
        panel(55 + i * 210, 1304, 189, 94);
        label(150 + i * 210, 1349, n, 52);
      });
    }
    panel(54, 1430, 492, 96);
    label(
      300,
      1476,
      miss ? "Try again" : "Fly through",
      38,
      miss ? cyan : "#b6c7db",
    );
    pause(612, 1478);
  }
  if (object) {
    const painters = {pod: target, net: dock, burst: crash, housing, comet, hoop, fighter};
    painters[layer]();
  } else if (rush) {
    tunnel();
    if (!layer) { comet(); rushFrame(); }
  } else if (layer) deck();
  else { catchFrame(); recovery(); }
  const frame = c.getImageData(0, 0, c.canvas.width, c.canvas.height);
  for (let i = 0; i < frame.data.length; i += 4) {
    const grain = (rand() + rand() - 1) * 9;
    for (let j = 0; j < 3; j++) frame.data[i + j] += grain;
  }
  c.putImageData(frame, 0, 0);
}
