# Arcane Domination — design baseline

Three acquisition systems and one personal application of knowledge. The systems are separate Gradle modules and JARs: Matter, Rifts and Knowledge, all depending on Core.

| Source | Tool | Acquisition | Automation |
| --- | --- | --- | --- |
| Arcane portals | Vessel and confinement ritual | Finite manual extraction or permanent confinement | Universal essence and ore duplication |
| Dimensional rifts | Orb | Stabilize and capture a rift | Transmutation using a tuning material |
| Knowledge monoliths | Grimoire | Learn without moving the monument | Replication of learned materials |
| Personal sorcery | Player | Learn spells through monoliths | Forbidden |

## Rules
- Sources occur naturally in the world (world generation pending).
- Cores and rifts cannot be mined normally. Only the corresponding tool should extract them. Monoliths stay in place.
- Tools start with basic material recipes; capture consumes durability; XP upgrades tool abilities. Exact recipes, tier costs and limits remain to be designed.
- Cores have fixed resource identities; rifts have rarity and accept a tuning material; monoliths unlock knowledge.
- Personal spells are learned and cast by the player. No machine, fake-player or automated spell casting.
- Keep XP progression separate from mana consumption; exact casting rules remain open.

## First implementation
Iron/gold core, rift and monolith blocks; wand, orb and grimoire item registrations; placeholder vanilla visuals; creative tab access. The source blocks are unbreakable by ordinary mining and have no loot tables. Creative mode and commands can still place or remove them.
The tools do not yet extract, capture or teach; their durability values are placeholders. World generation, recipes, player persistence, upgrades, rift transmutation, replication and spells are not implemented. Existing rune altar remains a prototype and is not yet linked to the new sources.
Namespace migration completed in source. Compilation and runtime validation pending.


Matter's earlier fixed-resource design is superseded by [MATTER.md](MATTER.md). Rifts and Knowledge are unchanged.
