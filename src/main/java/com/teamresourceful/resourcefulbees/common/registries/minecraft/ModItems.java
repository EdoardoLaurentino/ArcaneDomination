package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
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
    public static final RegistryEntry<Item> RUNE_ALTAR = ITEMS.register("rune_altar", () -> new BlockItem(ModBlocks.RUNE_ALTAR.get(), properties("rune_altar").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> IRON_RUNE = ITEMS.register("iron_rune", () -> new Item(properties("iron_rune").stacksTo(1)));
    public static final RegistryEntry<Item> GOLD_RUNE = ITEMS.register("gold_rune", () -> new Item(properties("gold_rune").stacksTo(1)));
    public static final RegistryEntry<Item> IRON_ESSENCE = ITEMS.register("iron_essence", () -> new Item(properties("iron_essence")));
    public static final RegistryEntry<Item> GOLD_ESSENCE = ITEMS.register("gold_essence", () -> new Item(properties("gold_essence")));
    public static final RegistryEntry<Item> ARCANE_WAND = ITEMS.register("arcane_wand", () -> new Item(properties("arcane_wand").durability(32)));
    public static final RegistryEntry<Item> ARCANE_ORB = ITEMS.register("arcane_orb", () -> new Item(properties("arcane_orb").durability(32)));
    public static final RegistryEntry<Item> GRIMOIRE = ITEMS.register("grimoire", () -> new Item(properties("grimoire").stacksTo(1)));
    public static final RegistryEntry<Item> IRON_CORE = ITEMS.register("iron_core", () -> new BlockItem(ModBlocks.IRON_CORE.get(), properties("iron_core").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> GOLD_CORE = ITEMS.register("gold_core", () -> new BlockItem(ModBlocks.GOLD_CORE.get(), properties("gold_core").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> DIMENSIONAL_RIFT = ITEMS.register("dimensional_rift", () -> new BlockItem(ModBlocks.DIMENSIONAL_RIFT.get(), properties("dimensional_rift").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> KNOWLEDGE_MONOLITH = ITEMS.register("knowledge_monolith", () -> new BlockItem(ModBlocks.KNOWLEDGE_MONOLITH.get(), properties("knowledge_monolith").useBlockDescriptionPrefix()));
}
