# Harvest Chronicles — Game Design

## High concept

Harvest Chronicles is an original top-down farming action RPG set in the welcoming valley of Willowbrook. The player inherits a neglected farm, rebuilds a relationship with the village, grows seasonal crops, explores nearby wilds, and uncovers the old magic beneath the valley.

The intended feel is a compact handheld adventure: daily farm routines create a home base, while exploration and combat provide longer-term goals. The game takes inspiration from the broad farming-RPG genre, not from any existing game's characters, story, maps, dialogue, or artwork.

## Platform and presentation

- Target: Java ME MIDP 2.0 / CLDC 1.1
- Primary layout: 240 x 320 portrait
- World grid: 16 x 16 pixels per tile
- Camera: follows the player and clamps to map bounds
- Rendering: low-allocation Canvas/GameCanvas renderer; sprite sheets can replace primitive prototype art
- Input: numeric keypad, directional pad, and fire key
- Persistence: RMS with versioned save records

## Core pillars

1. **A satisfying daily rhythm.** Wake, check the weather, tend crops, visit the village, and decide how to spend the remaining stamina.
2. **Exploration with purpose.** Forest paths, caves, seasonal areas, hidden items, and resource nodes reward curiosity.
3. **Action combat.** Real-time movement, readable enemy tells, short attack windows, and limited magic keep encounters suitable for a small screen.
4. **A living village.** NPC routines, birthdays, requests, gifts, and relationship events make the town feel persistent.
5. **Long-term progression.** Better tools, recipes, equipment, farm facilities, and dungeon access create clear milestones.

## World and story

The starting area is Willowbrook, a small settlement surrounded by fields, woods, a river, and sealed ruins. The player arrives to restore an inherited farm. The valley's seasons are becoming irregular because old ward stones beneath the region have begun to fail. Rebuilding the farm and helping residents gradually reveals how the valley's history, spirits, and underground ruins are connected.

Main locations planned:
- Player farm: farmhouse, crop plots, tool shed, animal area, shipping bin
- Willowbrook village: plaza, general store, inn, clinic, blacksmith, residents' homes
- Whispering Woods: forage, low-level monsters, gathering nodes
- Old Aqueduct: first dungeon, water puzzles, guardian encounter
- Seasonal regions: later unlockable areas with unique crops and materials

## Day, calendar, and seasons

A year has four seasons. Each season contains 28 days and has its own crop set, forage table, weather, and village events. A normal day begins at 06:00. Time advances during outdoor activity and pauses in selected menus and story scenes. The player should be able to return home before the late-night penalty.

Weather types planned: sunny, cloudy, rain, storm, and special seasonal weather. Rain waters eligible outdoor crops automatically. Storms can damage neglected structures until upgrades are acquired.

## Farming loop

- Clear weeds, stones, and branches from plots.
- Use a hoe to till a tile.
- Plant a season-valid seed on tilled soil.
- Water the plot once per day unless rain has handled it.
- Crops advance through growth stages at day rollover.
- Harvest mature crops and sell, cook, gift, or craft with them.

Crop data will be table-driven: seed cost, season mask, growth days, regrowth days, sell price, and quality. Farm actions consume stamina. Upgraded tools affect area and stamina cost.

## RPG and combat

Player progression tracks level, experience, HP, MP, stamina, strength, defense, and magic. Experience comes from combat, gathering, crafting, and selected farm milestones.

Combat is real-time and designed for keypad input:
- Directional movement
- One primary attack button
- Optional charged or magic action
- Brief invulnerability feedback after damage
- Enemy telegraphs that remain legible at 240 x 320

Weapons and magic are equipment/data definitions, not hard-coded special cases. Enemies have a small state machine: idle, approach, wind-up, attack, hurt, and defeated. Dungeon floors add hazards, keys, resource drops, and a guardian encounter.

## Inventory, crafting, and economy

Inventory is slot-based with stack limits. The quick bar assigns tools and weapons to a small number of keypad actions. Planned item categories are crops, seeds, forage, materials, food, tools, weapons, armor, quest items, and gifts.

Crafting stations:
- Kitchen: meals and stamina recovery
- Forge: weapons, armor, and tool upgrades
- Workbench: farm facilities and storage
- Alchemy table: potions and elemental materials

The shipping bin converts selected items into next-day income. Shops have rotating or seasonal stock, with upgrades unlocked through story and currency milestones.

## NPCs and relationships

Every major resident has a daily schedule, home location, preferred gifts, birthday, dialogue pool, and relationship score. Relationship events unlock through location, time, season, and relationship conditions. The relationship model should remain data-driven so the cast can expand without changing the dialogue engine.

## Save system

RMS records will store:
- Save format version and play time
- Calendar, weather, money, and player stats
- Farm tile state, crop growth, and facility upgrades
- Inventory and equipment
- NPC relationship values and event flags
- Dungeon progress and important quest flags

Writes should be small and versioned. A new save format must either migrate older records or start a separate save slot safely; corrupt data should never crash startup.

## Technical architecture

The code is divided into small CLDC-friendly classes and avoids desktop Java APIs, generics, reflection, and unnecessary object allocation.

Planned packages:
- harvest.game: game loop, scene transitions, input, HUD
- harvest.world: maps, tiles, camera, collision
- harvest.entity: player, NPCs, monsters
- harvest.farm: soil, crop definitions, growth, farm actions
- harvest.item: item definitions, inventory, equipment
- harvest.combat: weapons, hit detection, enemy state machines
- harvest.dialogue: dialogue data and event conditions
- harvest.time: clock, calendar, seasons, weather
- harvest.save: RMS serialization and save migrations
- harvest.ui: menus, inventory, shops, dialogue panels

The first prototype intentionally implements only the game loop, player movement, map rendering, collision, and camera tracking. Later systems should attach to these boundaries rather than be added to one oversized MIDlet class.
