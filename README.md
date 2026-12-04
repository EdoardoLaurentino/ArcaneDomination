# Arcane Domination

Minecraft 26.3 / NeoForge 26.3.0.119 / Java 25.

Independent modules in one Gradle repository:
- Core (arcane_core): shared blocks, menus, transactions, discipline types.
- Matter (arcane_matter): universal portals, vessels, essence extractor and ore duplicator.
- Rifts (arcane_rifts): dimensional rift and orb.
- Knowledge (arcane_knowledge): monolith, grimoire and future personal sorcery.

Each gameplay module requires Core and ResourcefulLib 6.0.1, never another gameplay module. Four separate JARs. Do not mix with the old prototype namespace in an existing test world.

Build all: `gradlew.bat build`. Build a single discipline with its core: `gradlew.bat :core:build :matter:build` (replace matter with rifts or knowledge). Outputs in each module's build/libs. Dev client: `gradlew.bat :matter:runClient` (or corresponding module). Compilation and runtime validation pending.

Code derived from Team Resourceful / Beellionaire; original authors and history credited. LGPL-3.0 (LICENSE-CODE); historical assets CC BY-NC-SA 4.0 (LICENSE-ASSETS). Current models reference vanilla assets.

### Combined mod output
Run `gradlew.bat build` to build all modules and collect their four distributable JARs in `build/mods/`. The `collectMods` task can also be run separately. External dependencies such as ResourcefulLib are not bundled.
