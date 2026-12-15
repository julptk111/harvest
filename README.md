# Harvest Chronicles

**Harvest Chronicles** is an original top-down farming and action RPG for Java ME. Its colorful pixel-art direction takes inspiration from the classic handheld farming-RPG genre, including Rune Factory 3, while using original characters, locations, world design, and project artwork.

## Platform

- Java ME MIDP 2.0 / CLDC 1.1
- Portrait screen, designed around 240 × 320 pixels
- 16 × 16 world tiles with larger scenery sprites
- Four-direction movement and a four-frame walking animation
- Numeric keypad, directional pad, and fire key
- RMS save data is planned; the current exploration build does not save yet

## Current build — 0.2.0

The village exploration prototype now uses original PNG tile and character assets instead of drawing the world and player from colored rectangles. It includes textured grass, flower patches, dirt lanes, a pond, crop soil, trees, rocks, house tiles, fences, and an animated farmer sprite.

Controls:
- 2 / 4 / 6 / 8 or directional pad: move
- 5 or fire: interact

There is intentionally no footer HUD: some Android J2ME runtimes place a virtual keypad over the bottom of the game screen.

## Build

Use JDK 8 and run:

    ./tools/build.sh

The script downloads pinned MIDP/CLDC API stubs and ProGuard, compiles the game, pre-verifies the MIDlet classes, packages PNG resources, and creates both files in `dist/`.

GitHub Actions builds the JAR and JAD on every push to `main`. Download the `Harvest-Chronicles-J2ME` artifact from the workflow run.

## Project layout

- `src/main/java/harvest`: MIDlet, game loop, player, and village map
- `assets`: original PNG tile, scenery, and character sprites
- `docs/GAME_DESIGN.md`: full game design
- `docs/ROADMAP.md`: staged implementation plan
- `docs/ART_DIRECTION.md`: visual direction and art notes
- `tools`: reproducible build and archive checks
- `.github/workflows`: automated JAR build

## Art and licensing

The PNG game assets in `assets/` are original project artwork prepared for Harvest Chronicles. They do not reuse Rune Factory or other commercial game sprites. The code is MIT licensed; artwork is original project artwork and is not licensed as third-party game assets.
