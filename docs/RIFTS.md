# Arcane Rifts — production foundation

Prototype blocks and fruit are creative-placeable. The Noetic Expansion item is registered but does not yet expand a machine. Machine block entities, GUIs, tree generation and survival crafting recipes remain unimplemented.

## Server configuration

arcane-rifts.toml uses SYNCED config. Grid defaults: 3 to 9, step 2; hard technical ceiling 15 (225 slots), output 27, fluid capacity 64000 mB, production interval 5 ticks. Initial size clamps to configured maximum. Expansion never silently shrinks an existing grid. These are configuration definitions, not active machine behavior yet.

FE is optional: base production needs only Noetic Fluid. Extra work consumes FE per occupied template slot; default 20 FE per extra work tick, maximum speed 16x. Press defaults 200 ticks and 1000 mB per fruit.

## Production data

Custom reloadable datapack directory (not vanilla crafting recipe serializer):
data/<namespace>/noetic_crafting/<name>.json

Example:
```json
{"discipline":"arcane_rifts:botany","template":{"item":"farmersdelight:tomato_seeds"},"fluid_cost":100,"duration":200,"outputs":[{"id":"farmersdelight:tomato","count":4}],"priority":0}
```

Arbitrary namespaced discipline IDs are accepted; item IDs must exist. Missing items are skipped with a warning. One indexed recipe per template, highest priority wins, ties resolved by lexicographical resource ID. Multiple outputs supported (1–16). Definitions reload through /reload. Twenty vanilla definitions shipped. Lookup is O(1); immutable snapshot identity may be used for invalidating machine caches. Template matching currently uses item ID only, not tags or components. Ordinary crafting recipes for machines/upgrades will use vanilla data/<namespace>/recipe paths when introduced. No JEI integration yet.

## Planned machine execution

One controller, permanent template grid, shared transactional fluid and output storage. Process in bounded intervals, no actual crop growth, no chunk tickets, no continuous structure scan. Base work never requires FE. Additional work consumes FE only when it advances a productive cycle. Preserve pending work and inventory when config limits change; implement fair scheduling and transactional output insertion before consuming fluid. No schematic dependency. Grouping identical templates is an optimization, not a requirement; partial progress must never be lost or multiplied when groups change.

## Noetic Fluid

Registered source `arcane_rifts:noetic_fluid`, flowing variant `arcane_rifts:flowing_noetic_fluid`, liquid block and `arcane_rifts:noetic_fluid_bucket`. No infinite source conversion; temporary petrol-tinted vanilla water sprites. Native NeoForge transfer API compatible by design. Fluid production by the Press is not implemented yet.
