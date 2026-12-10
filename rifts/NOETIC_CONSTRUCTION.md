# Noetic facility test blueprint

The default greenhouse is loaded directly from the Arcane Rifts JAR at `data/arcane_rifts/structure/greenhouse.nbt`. No installation step is required for players. Server administrators may optionally override it by placing a custom `greenhouse.nbt` in `config/arcane-rifts/` before startup. Invalid overrides are reported rather than silently falling back. For development, the supplied cleaned NBT must be committed to `rifts/src/main/resources/data/arcane_rifts/structure/greenhouse.nbt` before packaging.

Use `/give @s arcane_rifts:facility_blueprint` in Creative, then right-click the top of a ground block. The controller is installed at the service entrance; the greenhouse extends toward positive Z, centered on the controller's X coordinate. The footprint is 150 x 122 blocks, and the original ground plane is at y=4 of the blueprint.

A preflight checks intended block positions and the nine service ports. Generation is incremental and pauses for unloaded chunks or obstructions. It never forces chunk loading. Keep the controller and the work area loaded. Right-click the controller for status. The server config limits checks/placements per tick across controllers in a dimension. The world is not cleared automatically. No entity or inventory NBT is imported; the bedrock layer and hoppers are omitted.

The blueprint is Creative-only by default pending survival balancing and claim protection integration. This is a prototype: use a disposable test world. A standalone controller can still be placed in Creative for testing the machines independently. JEI integration is deferred.
