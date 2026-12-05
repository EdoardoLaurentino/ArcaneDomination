# Configuration standard
Each module registers an independent NeoForge SYNCED TOML config. Restart the world/server after changing values, especially capacities. Recipes use datapacks; duplicator material rules can be edited directly in TOML.

- Commons: goggles range, enabled, update interval; creative generator capacity, output and enabled.
- Matter: portal usable stability (1–128; default 8), manual output, confinement, adjacent and confined extraction, machine toggles, capacities, costs, cycle lengths, output counts, rarity-tier essence costs, locator radius/cooldown and vertical range. Worldgen enabled, additional rarity and vertical filter are configurable. The two placed features control cave/open-air and surface placement and biome/dimension eligibility; use datapacks to change baseline rarity or expand the cave candidate range. The filter only narrows candidate positions. Existing portals keep their saved state; default state is 128 and usable stability is capped by config when first consumed. Changing config does not regenerate chunks. Existing stored energy may need adjustment when lowering capacity; test on a backup. Machine costs above capacity prevent operation. GUI sends large FE values in two 16-bit slots. A machine advances at most once per world tick.
- Rifts and Knowledge: reserved specs; no gameplay yet. Add actual settings alongside their implementations, not fictitious controls.

Worldgen paths: data/arcane_matter/worldgen/placed_feature/arcane_portal.json, worldgen/feature/arcane_portal.json and neoforge/biome_modifier/arcane_portal.json. Item eligibility: TOML lists and item tags; default rarity tiers remain item tags. Compile and runtime verification required.

## Duplicator material rules
```toml
[duplicator.materials]
allowedTags = ["arcane_matter:duplicable_ores", "c:ores", "c:ingots"]
whitelist = ["mekanism:ingot_osmium", "thermal:invar_ingot"]
blacklist = ["minecraft:netherite_ingot"]
customEssenceCosts = ["mekanism:ingot_osmium=3", "thermal:invar_ingot=5", "minecraft:diamond=8"]
```
The lists may be empty. Whitelist and costs are empty by default. Blacklist overrides whitelist and tags. All four Arcane Domination namespaces are intrinsically excluded. Costs do not grant eligibility; for example diamond must also be whitelisted or included in an accepted tag. Missing item IDs/tags are harmless. Custom costs are validated between 1 and 64; last matching entry wins. A cost that exceeds machine energy capacity prevents production. Restart the world/server after editing. No GUI or additional mod dependency.

## Natural portal generation and structure integration
Portals are single blocks, not ores. The normal placed feature samples open air/cave air from near dimension bottom to Y128 (one candidate per 12 chunks on average); the surface feature samples the world surface heightmap (one candidate per 32 chunks on average). Both require an air position, use the same config filter and run during vegetal decoration in Overworld biomes. Actual success rate is lower and depends on terrain and config. Default worldgen minY/maxY are -64/320; existing TOML values are not migrated automatically. Changes apply only to newly generated chunks. Structure templates can directly contain `arcane_matter:arcane_portal`; structure-specific placement/processors belong in independent datapacks or addons. Direct template placement does not use natural worldgen rarity or enable filters. No BlockItem is required; use `/setblock ~ ~ ~ arcane_matter:arcane_portal` to place a portal while authoring a template. Existing vanilla/mod structures are not altered by this change.

## Item automation
All six faces expose finished product extraction. Top inserts the primary input; horizontal faces insert essence (Duplicator) or confined portal (Extractor). Bottom and unsided queries are output-only. Automation cannot extract templates, confined portals or fuel. Manual menu access and internal machine transactions are unchanged.

## Machine energy transfer
Each machine has a separate capacity and maxReceive setting under extractor, duplicator, gemDuplicator or fluidDuplicator. Default maxReceive is 100 FE per insertion operation, shared by the same capability view on all faces; multiple calls in one tick may exceed this rate. External energy extraction is disabled. Internal energy consumption remains progressive. Restart the game/server and reload machine block entities after configuration changes. The creative generator is unchanged.

## Extractor speed upgrades
The extractor's second slot accepts up to `extractor.speedUpgradeLimit` (default 8) reusable Arcane Speed Upgrades. Cycle duration is ceil(base ticks / speedUpgradeFactor^count), minimum one tick. Default factor 2.0. Energy per cycle is unchanged; changing upgrades resets partial progress without refunding spent energy. Upgrades are inserted manually. At eight upgrades default duration is 2 ticks, requiring 200 FE/t; increase extractor.maxReceive if necessary. Recipe is datapack-editable.

## Infinite Fluid Tank (Core test utility)
Creative-only block `arcane_core:infinite_fluid_tank`. One fluid including its components, capacity Long.MAX_VALUE mB, accepts and supplies fluid on every face through NeoForge fluid capabilities. No generation, no automatic pushing, no ticking. Right-click or inspect with goggles to see amount. Contents persist in the placed block across saves; breaking the tank discards contents. No survival recipe.
