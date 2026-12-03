package com.arcanedomination.knowledge.common.registries.minecraft;
import com.arcanedomination.knowledge.common.lib.constants.ModConstants;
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
    public static final RegistryEntry<Item> KNOWLEDGE_MONOLITH = ITEMS.register("knowledge_monolith", () -> new BlockItem(ModBlocks.KNOWLEDGE_MONOLITH.get(), properties("knowledge_monolith").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> GRIMOIRE = ITEMS.register("grimoire", () -> new Item(properties("grimoire").stacksTo(1)));
}
