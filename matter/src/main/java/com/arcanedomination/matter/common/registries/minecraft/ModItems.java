package com.arcanedomination.matter.common.registries.minecraft;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
public final class ModItems {
    private ModItems() {}
    public static final ResourcefulRegistry<Item> ITEMS = ResourcefulRegistries.createForItems(ModConstants.MOD_ID);
    private static Item.Properties properties(String id) { return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID,id))); }
    public static final RegistryEntry<Item> ARCANE_EXTRACTOR = ITEMS.register("arcane_extractor", () -> new BlockItem(ModBlocks.ARCANE_EXTRACTOR.get(), properties("arcane_extractor").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> ARCANE_DUPLICATOR = ITEMS.register("arcane_duplicator", () -> new BlockItem(ModBlocks.ARCANE_DUPLICATOR.get(), properties("arcane_duplicator").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> ARCANE_ESSENCE = ITEMS.register("arcane_essence", () -> new Item(properties("arcane_essence")));
    public static final RegistryEntry<Item> EMPTY_VESSEL = ITEMS.register("empty_vessel", () -> new com.arcanedomination.matter.common.items.EmptyVesselItem(properties("empty_vessel")));
    public static final RegistryEntry<Item> CONFINED_PORTAL = ITEMS.register("confined_portal", () -> new Item(properties("confined_portal").stacksTo(1)));
    public static final RegistryEntry<Item> ARCANE_LOCATOR = ITEMS.register("arcane_locator", () -> new com.arcanedomination.matter.common.items.ArcaneLocatorItem(properties("arcane_locator").stacksTo(1)));
    public static final RegistryEntry<Item> RITUAL_PILLAR = ITEMS.register("ritual_pillar", () -> new BlockItem(ModBlocks.RITUAL_PILLAR.get(), properties("ritual_pillar").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> ARCANE_PORTAL = ITEMS.register("arcane_portal", () -> new BlockItem(ModBlocks.ARCANE_PORTAL.get(), properties("arcane_portal").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> GEM_DUPLICATOR = ITEMS.register("gem_duplicator", () -> new BlockItem(ModBlocks.GEM_DUPLICATOR.get(), properties("gem_duplicator").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> FLUID_DUPLICATOR = ITEMS.register("fluid_duplicator", () -> new BlockItem(ModBlocks.FLUID_DUPLICATOR.get(), properties("fluid_duplicator").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> SPEED_UPGRADE = ITEMS.register("arcane_speed_upgrade", () -> new Item(properties("arcane_speed_upgrade")));
}
