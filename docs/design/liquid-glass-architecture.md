# Optical surfaces

[RuntimeShader](https://developer.android.com/reference/android/graphics/RuntimeShader) supports an explicit image shader input. [RenderEffect](https://developer.android.com/reference/android/graphics/RenderEffect) operates on the layer supplied to it. Neither requires screen capture.

- [Prismal](https://github.com/styropyr0/Prismal), MIT, demonstrates OpenGL ES materials. A second graphics surface would add lifecycle and composition work.
- [PrismalAGSL](https://github.com/styropyr0/PrismalAGSL), MIT, informed the tiered approach. Its Kotlin UI layer was unnecessary here.
- [LiquidGlass](https://github.com/BuildItCode/LiquidGlass) and the [ViewGroup example](https://github.com/griffinkrutherford/liquid-glass-react-native-android-open-source) informed source isolation. GitHub did not return an unambiguous SPDX grant for either. No library source or dependencies imported.

## Android

OrbitDock paints the visible bench strip and passes the identical bitmap and centre-crop matrix into the shader. A capsule distance field controls the rim normal. A second normalised ellipse travels between centres. Pixels move towards the centre and further at the lip. Directional highlight, white bias and a warm contact line protect labels. Children are drawn afterwards. No recursive view read, CPU blur, MediaProjection or camera texture. Workbench retains a bounded photo cache.

API 33+ hardware canvas uses AGSL. API 31–32 blurs a dedicated texture node and adds the bevel. API 26–30, software canvases and shader rejection keep tint, outline and selection. Preferences can remove the texture. Camera controls stay outside the feed. The dock samples the photographed environment only, never private scroll content.

## Browser

The two PNGs store signed displacement about 128 in red and green. Distance to a rounded edge modulates the offset. Chromium combines an SVG image and feDisplacementMap with backdrop filtering. Other engines can use the blur and reflective border. High contrast and reduced transparency request solid material. The filter runs on bounded surfaces. See [displaced](../../reports/K01-R/evidence/web-glass.png), [identical flat control](../../reports/K01-R/evidence/web-flat.png), [native](../../reports/K01-R/evidence/android-optics.webp) and [native reduced](../../reports/K01-R/evidence/android-reduced.webp).
