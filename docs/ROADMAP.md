# Development Roadmap

## Stage 1 — Exploration foundation

- MIDlet lifecycle and fixed-rate game loop
- 240 x 320 portrait layout and compact HUD
- 16 x 16 tile map with a small village
- Keypad and directional-pad movement
- Tile-based collision and camera clamping
- Placeholder player sprite and primitive pixel-art tiles
- Automated CLDC preverification and JAR/JAD packaging

Acceptance: the JAR installs in a MIDP 2.0 / CLDC 1.1 runtime, opens directly into the village, and the player can walk around without passing through trees, water, or buildings.

## Stage 2 — Farm interaction

- Tool selection and action targeting
- Hoe, watering can, seeds, crop growth, and harvesting
- Stamina use and day rollover
- Farm plot state and item drops

## Stage 3 — Player RPG and inventory

- HP, MP, stamina, level, experience, and attributes
- Stack-based inventory and quick bar
- Equipment and consumables
- Item pickup, use, drop, and shipping

## Stage 4 — Combat and monsters

- Directional attacks and hit boxes
- Enemy state machine and damage feedback
- Weapons, magic, drops, and healing
- First outdoor combat area

## Stage 5 — Dungeons and progression

- Multi-room dungeon maps and exits
- Keys, switches, treasure, hazards, and bosses
- Resource gates and equipment progression
- Dungeon save flags

## Stage 6 — Village simulation

- NPC schedules and dialogue
- Shops, requests, birthdays, and relationship points
- Gift preferences and character events
- Story flags and location unlocks

## Stage 7 — Calendar, crafting, and economy

- Four seasons, weather, and seasonal crops
- Cooking, forging, alchemy, and workbench
- Farm facilities and animal systems
- Shipping prices and shop stock

## Stage 8 — Save, content, and polish

- Versioned RMS save slots
- Sprite sheets, animation, audio, and menus
- Device-size testing and performance pass
- Memory and battery optimizations
- Full playthrough balancing and regression checks

## Performance rules

- Keep the game loop allocation-free after startup where practical.
- Draw only visible map tiles.
- Prefer integer math and small fixed-size arrays.
- Reuse Graphics and image resources; do not decode images every frame.
- Keep tile and entity update work bounded for older phones.
- Test on a real J2ME runtime, not only the desktop emulator.
