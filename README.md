# Arcane Domination

Magic, automation and resource generation for Minecraft 26.3 / NeoForge 26.3.0.119.

This is an experimental independent project derived from Resourceful Bees via Beellionaire. Original contributors and history remain credited. Code: LGPL-3.0 (LICENSE-CODE). The inherited asset license (LICENSE-ASSETS, CC BY-NC-SA 4.0) is retained for historical assets; current prototype uses vanilla model references.

## Build
Java 25, Gradle wrapper: `./gradlew build` (Windows: `gradlew.bat build`).

## Cleanup milestone
Only the creative-mode rune altar prototype and its required infrastructure are active. Legacy bee entities, world generation, networking, machines and assets were removed from the current tree, but are recoverable from the parent commit and Beellionaire. The old Java package and mod ID remain intentionally until the namespace migration. Do not install alongside Resourceful Bees yet. Use a fresh test world.

No final recipes, mana or progression rules yet. Build and runtime tests pending.
