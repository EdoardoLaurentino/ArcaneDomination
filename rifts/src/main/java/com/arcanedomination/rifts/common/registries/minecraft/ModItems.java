package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.rifts.common.lib.constants.ModConstants;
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
    public static final RegistryEntry<Item> DIMENSIONAL_RIFT = ITEMS.register("dimensional_rift", () -> new BlockItem(ModBlocks.DIMENSIONAL_RIFT.get(), properties("dimensional_rift").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> ARCANE_ORB = ITEMS.register("arcane_orb", () -> new Item(properties("arcane_orb").durability(32)));
}
