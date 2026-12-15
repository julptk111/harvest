# Art Direction

Harvest Chronicles aims for a richly textured, colorful 2D farming-RPG look on a 240 × 320 portrait screen. The target is crisp pixel art with readable silhouettes, saturated spring greens, warm timber and roof colors, varied grass, and clear tile contrast.

## In-game asset set

- `tiles.png`: 4 × 4 tile atlas, each tile 16 × 16 pixels
- `player.png`: 4 direction rows × 4 walking frames, each frame 28 × 44 pixels
- `tree.png`: larger canopy object sprite
- `pond.png`: continuous pond surface overlay
- Rock and fence textures are included in `tiles.png`.

The assets are adapted to compact PNG files so they can be decoded once at scene startup and reused by MIDP rendering. They are palette-optimized to keep the JAR compact.

## Device constraints

“HD” on this target means better-authored detail and a cleaner 16-bit-style palette at the device's native resolution, not rendering the MIDlet at 1080p. The game keeps its native 240 × 320 coordinate system, avoids runtime image scaling, and uses small sprite sheets to reduce memory pressure on older J2ME runtimes.
