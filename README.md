# Harvest Chronicles

Harvest Chronicles is an original top-down farming and action RPG for Java ME. Its visual direction takes inspiration from the colorful 2D farming-RPG era, including Rune Factory 3, while using original characters, locations, world design, and artwork.

## Project target

- Java ME MIDP 2.0 / CLDC 1.1
- Portrait layout, designed around 240 x 320 pixels
- 16 x 16 world tiles and a lightweight pixel-art renderer
- Keypad controls suitable for classic J2ME phones and modern J2ME emulators
- RMS save data (planned; the first prototype does not save yet)

## Current build

The first playable foundation is the village exploration prototype: movement, tile collision, camera tracking, a small village map, and a simple HUD.

The GitHub Actions workflow builds a preverified MIDlet JAR and matching JAD descriptor. Download them from the workflow's Artifacts section.

## Controls

- 2 / 4 / 6 / 8 or directional pad: move
- 5 or the fire key: interact (the first prototype displays a short welcome message)

## Build locally

Use JDK 8 for the CLDC-compatible bytecode target. Run:

    ./tools/build.sh

Build output is written to the dist directory. The script downloads pinned MIDP/CLDC API stubs and ProGuard, compiles the sources, performs CLDC preverification, and packages the JAR/JAD pair.

## Project layout

- src/main/java: MIDlet, game loop, player, and world code
- src/main/resources: MIDlet manifest
- docs/GAME_DESIGN.md: full-game design
- docs/ROADMAP.md: staged implementation plan
- tools: reproducible build and archive checks
- .github/workflows: automated JAR build

## Scope

The project is designed as a complete farming action RPG. The prototype deliberately starts with a compact exploration loop so that input, rendering, collision, and device compatibility can be tested before adding farming, combat, NPC schedules, and persistent progression.

## License

MIT. See LICENSE.
