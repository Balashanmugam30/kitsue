# Reference review · 28 December 2026

These are behaviour references. No source, branding, artwork or third-party component was imported. Review licences afresh before any reuse.

| Reference | Behaviour and location | Original implementation | Cost, mobile and accessibility |
|---|---|---|---|
| [Apple Liquid Glass](https://developer.apple.com/documentation/TechnologyOverviews/liquid-glass) and [materials](https://developer.apple.com/design/human-interface-guidelines/materials) | Foreground separation, rover controls and bottom navigation | Bordered translucent surfaces against illustration or gradient. No Apple API. | Limit blur area. Native fallback is tinted. Text stays opaque. |
| [21st contour navigation](https://21st.dev/@automateflows/components/liquid-glass-contour-navigation) | Active grouping for native tabs | One raised rail with a filled selection. | No shader, 48 dp minimum control heights, system selection state. |
| [Motion shared layout](https://motion.dev/docs/react-layout-animations), [GSAP Flip](https://gsap.com/docs/v3/Plugins/Flip/) | Maintain context from discovery to blueprint | Measure the image before and after, move by delta on Android. | One visible image, skip when offscreen or motion disabled. No library shipped. |
| [Android Views animation](https://developer.android.com/develop/ui/views/animations/overview) | Short heading and filter transitions | ViewPropertyAnimator | Avoid full scroll-container opacity. Disable with system motion settings. |
| [Codrops lens editor](https://tympanus.net/codrops/discover/liquid-glass/) | Edge light on translucent callouts | CSS inset highlights and opaque text | No full-frame filter. Small view omits lines. |
| [Codrops grid](https://tympanus.net/codrops/2026/09/08/building-an-infinite-liquid-glass-grid-with-three-js-webgpu-and-tsl/) and [shader reveals](https://tympanus.net/codrops/2025/10/08/how-to-animate-webgl-shaders-with-gsap-ripples-reveals-and-dynamic-blur-effects/) | Depth around the exploded rover | Static masked grid and a single CSS entrance | All three candidate Codrops pages resolved. Avoid continuous distortion, GPU dependency and motion for reduced-motion users. |

React Bits, Magic UI, Aceternity UI, shadcn, Three.js, model-viewer, Rive and Lottie were screened. A single illustration and native CSS were sufficient. Motion Primitives and Awwwards were inconclusive via the research tool. No external template adopted.
