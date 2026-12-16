# WOLF FPS PACK — FCL profile

Target: Minecraft Java 1.21.11, Fabric, Java 21, Android / Fold Craft Launcher.

## Core strategy
- Use Ferrum as the main Android-oriented renderer/performance mod; do not stack Sodium into this profile by default.
- Add non-overlapping logic/memory optimizations only after their exact 1.21.11 Fabric builds are verified.
- No shaders, high-resolution textures, animated cosmetic packs or heavy visual extras.
- Start with Ferrum MOBILE preset, render scale 60–75%, render distance 6–8 and simulation distance 4–6. On weaker GPUs use POTATO and 55–65% scale.
- Keep the physical 8 GB RAM in mind: start with a 3–4 GB Java heap, not 8 GB. Android memory extension is not equivalent to physical RAM.

## Current status
This is the separate pack project specification. A downloadable Modrinth pack still needs exact version/hash resolution and a clean FCL launch test; this README is not an installable pack.
