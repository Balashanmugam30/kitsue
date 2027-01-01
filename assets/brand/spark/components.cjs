// Authoring source for the Spark project illustrations. No photos, remote assets or model inputs.
// From the repository root with Playwright Core and Chrome available, run
// node assets/brand/spark/components.cjs
const fs = require("node:fs");
const { chromium } = require("playwright-core");
const palette = {
  sea: ["#60d7c3", "#218e8e", "#075058"],
  deep: ["#398482", "#14545a", "#082e32"],
  sky: ["#e6fffa", "#9ae1d1", "#55ada5"],
  honey: ["#fff4c3", "#ffbd65", "#ce5723"],
  orange: ["#ffd996", "#ff813b", "#d94413"],
  tile: ["#ffffff", "#f9f9eb", "#c5dfd4"],
  alloy: ["#ffffff", "#c6e2dd", "#6c9493"],
  ink: ["#436565", "#1d373c", "#091c21"],
  steel: ["#c7dbd5", "#90aaa9", "#465c60"],
  wood: ["#ffe4ae", "#fbbe77", "#b76937"],
};
const defs =
  Object.entries(palette)
    .map(
      ([id, colors]) =>
        '<linearGradient id="' +
        id +
        '" x2=".38" y2="1">' +
        colors
          .map(
            (c, i) =>
              '<stop offset="' + [0, 0.48, 1][i] + '" stop-color="' + c + '"/>',
          )
          .join("") +
        "</linearGradient>",
    )
    .join("") +
  '<filter id="blur" x="-90%" y="-120%" width="290%" height="380%"><feGaussianBlur stdDeviation="6"/></filter>';
const fill = (c) => (c in palette ? "url(#" + c + ")" : c);
const many = (n, f) => Array.from({ length: n }, (_, i) => f(i)).join("");
const group = (t, svg) => '<g transform="' + t + '">' + svg + "</g>";
const box = (x, y, w, h, r, c) =>
  '<rect x="' +
  x +
  '" y="' +
  y +
  '" width="' +
  w +
  '" height="' +
  h +
  '" rx="' +
  r +
  '" fill="' +
  fill(c) +
  '"/>';
const dot = (x, y, r, c, ry = r) =>
  '<ellipse cx="' +
  x +
  '" cy="' +
  y +
  '" rx="' +
  r +
  '" ry="' +
  ry +
  '" fill="' +
  fill(c) +
  '"/>';
const path = (d, c) => '<path d="' + d + '" fill="' + fill(c) + '"/>';
const line = (d, c, w = 3) =>
  '<path d="' +
  d +
  '" fill="none" stroke="' +
  fill(c) +
  '" stroke-width="' +
  w +
  '" stroke-linejoin="round" stroke-linecap="round"/>';
const relief = (x, y, w, h, r, c, side = "#123b3d", depth = 6) =>
  box(x, y + depth, w, h, r, side) +
  box(x, y, w, h, r, c) +
  line("M" + (x + r) + " " + (y + 1) + "h" + (w - 2 * r), "#ffffff60", 1.6);
const shine = (x, y, w) => box(x, y, w, 3, 2, "#ffffff90");
const hole = (x, y) => dot(x, y, 6, "honey") + dot(x, y, 3.8, "#093938");
const feet = (x, y, n) =>
  relief(x, y, n * 10 + 4, 13, 4, "ink", "#071c20", 6) +
  many(
    n,
    (i) =>
      box(x + 4 + 10 * i, y + 3, 6, 7, 2, "#799593") +
      box(x + 5 + 10 * i, y + 3, 4, 5, 1, "#031e1f"),
  );
const chip = (x, y, n) => {
  const pins = many(n, (i) => box(x + 6 + i * 7, y - 4, 3.6, 45, 1, "alloy"));
  return (
    pins +
    relief(x, y, n * 7 + 7, 34, 5, "ink", "#081e22", 4) +
    dot(x + 7, y + 8, 2.5, "#678381") +
    shine(x + 13, y + 4, n * 5)
  );
};
const traces = many(5, (i) =>
  line(
    "M" + (99 + i * 7) + " 90 v-19 l25 -21 h61 l16 16 v59",
    "#9cf5db60",
    1.8,
  ),
);
const lamp = (x, y) =>
  dot(x, y, 9, "#693324") +
  dot(x, y - 2, 8, "orange") +
  dot(x - 1, y - 4, 4, "#fff29c") +
  dot(x - 2, y - 5, 2, "white");
const usb =
  relief(31, 69, 51, 42, 5, "alloy", "#486e6c", 7) +
  box(31, 74, 11, 34, 4, "steel") +
  box(31, 78, 8, 26, 2, "ink") +
  shine(49, 73, 22);
const uno = group(
  "translate(-2 8) rotate(-12 160 120) skewX(5)",
  relief(50, 44, 211, 146, 16, "sea", "#104c4e", 9) +
    traces +
    hole(60, 57) +
    hole(247, 56) +
    hole(62, 177) +
    hole(245, 176) +
    feet(86, 47, 8) +
    feet(175, 47, 6) +
    feet(95, 163, 6) +
    feet(165, 163, 7) +
    usb +
    relief(35, 131, 43, 28, 6, "ink", "#102628", 6) +
    dot(37, 146, 8, "steel", 14) +
    dot(36, 146, 5, "ink", 10) +
    chip(124, 111, 14) +
    group(
      "translate(102 86) rotate(45) scale(.52) translate(-19 -16)",
      chip(0, 0, 4),
    ) +
    relief(66, 47, 16, 16, 3, "alloy") +
    dot(74, 54, 6, "orange") +
    many(
      2,
      (i) =>
        dot(91 + i * 20, 135, 9, "ink", 12) +
        dot(91 + i * 20, 128, 9, "alloy") +
        shine(86 + i * 20, 124, 10),
    ) +
    lamp(227, 85) +
    lamp(205, 85) +
    box(136, 74, 44, 23, 4, "#ffffffce") +
    '<text x="158" y="90" font-size="14" font-family="sans-serif" text-anchor="middle" font-weight="bold" fill="#125558">UNO</text>' +
    many(4, (i) => box(240, 81 + i * 12, 9, 6, 1, "honey")),
);
const esp = group(
  "rotate(-14 160 120)",
  relief(42, 55, 232, 128, 13, "ink", "#051b20", 9) +
    traces +
    [62, 166]
      .map((y) =>
        many(
          19,
          (i) =>
            dot(54 + 11.5 * i, y, 4.7, "honey") +
            dot(54 + 11.5 * i, y, 2.3, "#173438"),
        ),
      )
      .join("") +
    group("translate(16 46) scale(.61 .75)", usb) +
    chip(77, 94, 5) +
    relief(133, 77, 97, 75, 6, "alloy", "#577476") +
    line("M164 86h53v55h-73v-36", "#638582", 1.6) +
    line("M237 88h24v10h-20v11h20v11h-20v11h20v10h-24", "honey", 4) +
    many(3, (i) =>
      line("M157 " + (111 - i * 7) + "q23 -21 46 0", "#346463", 3.8),
    ) +
    dot(180, 116, 4, "#346463") +
    [79, 146]
      .map((y) => relief(58, y - 7, 14, 14, 3, "steel") + dot(65, y, 5, "ink"))
      .join("") +
    lamp(115, 83),
);
const code = group(
  "rotate(-7 160 120)",
  relief(54, 37, 208, 150, 18, "sea", "#0a3e41", 7) +
    relief(63, 46, 190, 132, 13, "ink", "#063334", 2) +
    many(3, (i) => dot(80 + 12 * i, 60, 3.6, ["orange", "honey", "sky"][i])) +
    line("M135 87l-28 24 28 22 M185 87l28 24-28 22", "sky", 10) +
    line("M171 79l-20 64", "orange", 10) +
    path("M55 180H261L288 201Q293 212 280 213H38Q23 211 32 201Z", "steel") +
    path("M55 176H261L288 199Q289 207 279 207H39Q22 206 32 199Z", "tile") +
    box(128, 190, 60, 11, 5, "alloy") +
    many(6, (i) => box(75 + i * 28, 180, 21, 5, 2, "#91afac")),
);
const logic = group(
  "rotate(-11 160 120)",
  relief(48, 38, 220, 156, 19, "deep", "#10383b", 8) +
    box(60, 50, 196, 124, 12, "#0c3034") +
    many(9, (i) => line("M" + (70 + i * 22) + " 54v116", "#2e5d5c", 1)) +
    many(6, (i) => line("M62 " + (61 + i * 20) + "h192", "#2e5d5c", 1)) +
    line("M68 134h23V82h43v52h40V82h42v52h31", "#60e0c0", 7) +
    dot(91, 82, 6, "honey") +
    dot(216, 134, 6, "orange") +
    many(
      4,
      (i) =>
        dot(93 + i * 41, 189, 12, "ink") +
        dot(93 + i * 41, 185, 11, i === 3 ? "orange" : "alloy") +
        line("M" + (93 + i * 41) + " 185l3 -6", "#385656", 2),
    ),
);
const pot =
  path("M97 131H221L205 197Q203 212 158 212Q112 212 110 197Z", "orange") +
  dot(159, 133, 66, "orange", 20) +
  dot(159, 131, 57, "#7e492e", 13) +
  shine(127, 163, 24);
const plant =
  pot +
  line("M155 137q1 -73 32 -91M156 122Q133 82 105 80", "deep", 7) +
  path("M164 91Q163 32 226 23Q232 87 164 91Z", "sea") +
  path("M148 107Q86 116 78 54Q147 43 148 107Z", "sea") +
  path("M166 124Q180 80 235 83Q217 133 166 124Z", "sky") +
  line("M163 91l42-46 M143 102L98 70 M173 120l42-28", "#ffffff80", 2) +
  group(
    "rotate(-14 98 153)",
    box(94, 123, 7, 44, 3, "steel") +
      relief(70, 109, 52, 32, 8, "deep") +
      lamp(83, 124) +
      box(97, 118, 16, 10, 3, "tile"),
  );
function gear(x, y, scale, c, r) {
  return group(
    "translate(" + x + " " + y + ") scale(" + scale + ") rotate(" + r + ")",
    ["#174a4a", c]
      .map((a, i) =>
        group(
          "translate(0 " + (i === 0 ? 7 : 0) + ")",
          many(10, (j) =>
            group("rotate(" + j * 36 + ")", box(-12, -72, 24, 33, 6, a)),
          ) + dot(0, 0, 57, a),
        ),
      )
      .join("") +
      dot(0, 0, 39, "#123e4640") +
      dot(0, -3, 31, c) +
      dot(0, -4, 21, "ink") +
      dot(0, -6, 13, "alloy") +
      line("M-6 0l12-12", "#235153", 3),
  );
}
const gears =
  gear(114, 132, 1.09, "sea", 7) + gear(224, 75, 0.77, "orange", 21);
const optic = group(
  "rotate(-12 160 120)",
  relief(48, 64, 217, 120, 24, "sea") +
    relief(79, 42, 48, 23, 8, "alloy") +
    relief(61, 70, 190, 26, 9, "sky") +
    dot(163, 121, 66, "deep") +
    dot(163, 116, 59, "alloy") +
    dot(163, 115, 52, "ink") +
    dot(163, 113, 40, "sea") +
    dot(163, 114, 24, "deep") +
    dot(144, 95, 13, "#e0fffa") +
    dot(174, 131, 6, "white") +
    lamp(229, 81),
);
const bridge =
  relief(33, 156, 254, 14, 7, "deep") +
  many(3, (i) => relief(57 + 91 * i, 171, 22, 27, 5, "steel")) +
  line(
    "M40 151L100 62L158 151L218 62L278 151 M100 62H218 M100 62V151 M218 62V151",
    "orange",
    12,
  ) +
  line("M36 151H280", "honey", 7) +
  many(5, (i) => dot(40 + 59 * i, i % 2 ? 62 : 151, 7, "alloy")) +
  line("M61 211h127m19 0h36", "sky", 5);
const rain =
  dot(201, 75, 45, "honey") +
  dot(122, 89, 41, "tile") +
  dot(168, 80, 51, "tile") +
  dot(210, 100, 31, "tile") +
  box(80, 91, 161, 40, 20, "tile") +
  many(5, (i) =>
    group(
      "translate(" +
        (96 + 32 * i) +
        " " +
        (142 + (i % 2) * 29) +
        ") rotate(16)",
      path("M0 0Q-20 30 0 31Q20 30 0 0", "sea") + dot(-3, 19, 2, "white", 5),
    ),
  );
const notes =
  group(
    "rotate(-11 148 126)",
    relief(76, 33, 164, 168, 15, "sea", "#0b4545", 9) +
      relief(84, 36, 143, 159, 12, "tile", "#abb9b1", 5) +
      many(6, (i) => relief(72, 48 + i * 25, 24, 7, 3, "alloy", "#799694", 3)) +
      many(3, (i) =>
        line("M112 " + (130 + i * 18) + "h" + (84 - i * 10), "steel", 4),
      ) +
      dot(151, 82, 25, "honey") +
      box(139, 100, 24, 13, 4, "deep") +
      line("M146 100l-7-19 12 5 12-5-8 19", "#fff5c9", 3),
  ) +
  group(
    "rotate(23 229 124)",
    relief(217, 61, 24, 124, 6, "orange", "#af491c", 3) +
      box(217, 76, 24, 14, 3, "alloy") +
      path("M217 185h24l-12 28Z", "wood") +
      path("M225 203h8l-4 10Z", "ink"),
  );
const kit = group(
  "rotate(-8 160 120)",
  line("M113 64V45Q113 33 126 33H186Q201 33 201 48V64", "deep", 13) +
    relief(42, 58, 236, 136, 20, "sea", "#0c4549", 9) +
    box(52, 70, 216, 109, 13, "#143f42") +
    box(62, 79, 80, 91, 8, "sky") +
    group("translate(55 69) scale(.29 .43)", uno) +
    group("translate(157 94) scale(.43)", chip(0, 0, 12)) +
    lamp(234, 105) +
    line("M164 152h90", "alloy", 5) +
    relief(184, 142, 47, 18, 8, "honey", "#944123", 2) +
    many(3, (i) =>
      box(194 + 11 * i, 142, 4, 18, 1, ["#b7461b", "#205c54", "#b7461b"][i]),
    ) +
    relief(137, 180, 44, 16, 6, "orange", "#a83f1e", 4),
);
const resistor = group(
  "rotate(-13 160 120)",
  line("M36 166V109Q36 100 45 100H275Q284 100 284 109V166", "steel", 9) +
    line("M36 157V109Q36 99 45 99H275Q284 99 284 109V157", "#e0f9f1", 3) +
    relief(68, 65, 184, 70, 34, "wood", "#99402a", 7) +
    many(4, (i) =>
      box(
        98 + 37 * i,
        65,
        i === 3 ? 10 : 17,
        70,
        2,
        ["deep", "orange", "deep", "honey"][i],
      ),
    ) +
    box(90, 77, 140, 9, 5, "#ffffff75") +
    [36, 284]
      .map((x) => dot(x, 168, 13, "deep", 6) + dot(x, 165, 12, "sea", 5))
      .join(""),
);
const sensor = group(
  "rotate(-10 160 120)",
  relief(40, 57, 240, 119, 14, "sea", "#0b4143", 9) +
    many(4, (i) => box(136 + 14 * i, 168, 6, 37, 2, "honey")) +
    feet(131, 161, 5) +
    [55, 264].map((x) => hole(x, 70) + hole(x, 162)).join("") +
    [107, 214]
      .map(
        (x) =>
          dot(x, 116, 49, "deep") +
          dot(x, 105, 49, "alloy") +
          dot(x, 103, 41, "steel") +
          dot(x, 102, 36, "ink") +
          many(11, (j) => {
            let dx = Math.sqrt(1050 - (j - 5) ** 2 * 36);
            return line(
              "M" + (x - dx) + " " + (102 + (j - 5) * 6) + "h" + dx * 2,
              "#739395",
              2,
            );
          }) +
          dot(x - 16, 83, 8, "#ffffff45"),
      )
      .join("") +
    lamp(159, 67),
);
const metrics = group(
  "rotate(-8 160 120)",
  relief(56, 37, 208, 167, 18, "sea") +
    relief(64, 42, 191, 150, 13, "tile", "#aacac3", 3) +
    many(5, (i) => {
      let h = [30, 61, 47, 72, 91][i];
      return relief(
        85 + i * 32,
        168 - h,
        22,
        h,
        6,
        i === 4 ? "orange" : "sea",
        i === 4 ? "#b64315" : "#174a4a",
        4,
      );
    }) +
    line("M89 110l38-37 28 13 37-29", "orange", 6) +
    dot(193, 56, 7, "orange"),
);
const bits = group(
  "rotate(-10 160 120)",
  relief(39, 47, 242, 133, 17, "sea", "#0c383b", 10) +
    many(2, (j) =>
      many(4, (i) => {
        let x = 55 + 54 * i,
          y = 60 + 53 * j,
          on = [1, 0, 1, 1, 0, 1, 0, 0][j * 4 + i];
        return (
          relief(
            x,
            y,
            47,
            43,
            9,
            on ? "orange" : "ink",
            on ? "#ba471e" : "#082b30",
            5,
          ) +
          (on
            ? line("M" + (x + 19) + " " + (y + 15) + "l6 -4v21", "#ffffff", 5)
            : dot(x + 23, y + 21, 10, "#90d0c5", 13) +
              dot(x + 23, y + 21, 5, "ink", 8))
        );
      }),
    ),
);
const temp = group(
  "rotate(12 160 120)",
  relief(97, 32, 125, 161, 20, "sea") +
    relief(105, 38, 108, 147, 15, "tile", "#a5c2bd", 3) +
    box(124, 51, 29, 96, 15, "alloy") +
    dot(139, 151, 26, "alloy") +
    box(131, 84, 15, 69, 7, "orange") +
    dot(139, 151, 18, "orange") +
    dot(132, 145, 5, "#ffdaa8") +
    many(6, (i) => box(170, 59 + 18 * i, i % 2 ? 17 : 28, 6, 3, "deep")),
);
const sample = group(
  "rotate(-9 160 120)",
  relief(80, 34, 160, 147, 19, "tile", "#a6bcb9", 7) +
    many(
      3,
      (i) =>
        relief(96 + i * 44, 58, 38, 106, 12, "alloy", "#839f9a", 3) +
        box(
          99 + i * 44,
          96 - 9 * i,
          32,
          63 + 9 * i,
          9,
          ["orange", "honey", "sea"][i],
        ) +
        box(101 + i * 44, 67, 6, 79, 3, "#ffffff85") +
        box(94 + i * 44, 53, 42, 11, 5, "tile"),
    ) +
    relief(61, 146, 198, 45, 12, "deep") +
    many(3, (i) => dot(93 + i * 26, 170, 8, i === 2 ? "orange" : "sky")) +
    box(195, 160, 42, 16, 4, "tile"),
);
const items = {
  resistor,
  sensor,
  metrics,
  bits,
  temp,
  sample,
  uno,
  esp,
  code,
  logic,
  plant,
  gears,
  optic,
  bridge,
  rain,
  notes,
  kit,
};
async function draw() {
  const browser = await chromium.launch({ channel: "chrome", headless: true });
  try {
    const page = await browser.newPage();
    for (const [key, body] of Object.entries(items)) {
      const svg =
        '<svg xmlns="http://www.w3.org/2000/svg" width="960" height="720" viewBox="0 0 320 240"><defs>' +
        defs +
        '</defs><ellipse cx="162" cy="209" rx="100" ry="11" fill="#164441" opacity=".23" filter="url(#blur)"/>' +
        body +
        "</svg>";
      const payload = await page.evaluate(async (src) => {
        const im = new Image();
        im.src = "data:image/svg+xml;charset=utf-8," + encodeURIComponent(src);
        await im.decode();
        const canvas = document.createElement("canvas");
        canvas.width = 640;
        canvas.height = 480;
        const ctx = canvas.getContext("2d");
        ctx.imageSmoothingQuality = "high";
        ctx.drawImage(im, 0, 0, 640, 480);
        return canvas.toDataURL("image/webp", 0.95).split(",")[1];
      }, svg);
      fs.writeFileSync(
        "apps/android/app/src/main/res/drawable-nodpi/spark_" + key + ".webp",
        Buffer.from(payload, "base64"),
      );
    }
  } finally {
    await browser.close();
  }
}
draw().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
