# Configuration standard
Each independent module registers a NeoForge SERVER TOML config, normally under the world's serverconfig folder. Defaults are preserved. Restart the world/server after editing; use datapacks for recipes, item tags and worldgen (rarity, placement, biome modifier). Do not add gameplay constants without a configurable value or an explicit technical invariant.

- arcane-commons.toml: goggles enabled/range/interval, creative generator enabled/output.
- arcane-matter.toml: portal extraction/confinement/stability (1–8, existing block state limit), extraction output, machine toggles, cycle lengths, energy costs, output counts, essence cost per rarity, locator radius/cooldown. Machine buffer remains 20,000 FE; costs exceeding this will intentionally prevent a cycle until adjusted. Existing natural portal stability is capped by configuration on inspection/extraction, not rewritten globally. Locator search remains restricted to loaded chunks and current worldgen Y range.
- arcane-rifts.toml and arcane-knowledge.toml: reserved configuration specs; no gameplay yet, enabled key is a placeholder, not a functional toggle.

Worldgen controls live in data/arcane_matter/worldgen/placed_feature/arcane_portal.json and neoforge/biome_modifier/arcane_portal.json. Item eligibility and rarity in item tags. TOML worldgen integration and adjustable machine capacity are future work; changes need runtime verification.
