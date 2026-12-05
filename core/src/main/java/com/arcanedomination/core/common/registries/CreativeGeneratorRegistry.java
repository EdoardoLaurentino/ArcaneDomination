package com.arcanedomination.core.common.registries;

import com.arcanedomination.core.common.blocks.CreativeGeneratorBlock;
import com.arcanedomination.core.common.blockentities.CreativeGeneratorBlockEntity;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class CreativeGeneratorRegistry {
    private static final String MOD_ID = "arcane_core";
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MOD_ID, "creative_generator");
    public static final ResourcefulRegistry<Block> BLOCKS = ResourcefulRegistries.createForBlocks(MOD_ID);
    public static final ResourcefulRegistry<Item> ITEMS = ResourcefulRegistries.createForItems(MOD_ID);
    public static final ResourcefulRegistry<BlockEntityType<?>> BLOCK_ENTITIES = RegistryHelper.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final ResourcefulRegistry<CreativeModeTab> TABS = RegistryHelper.create(BuiltInRegistries.CREATIVE_MODE_TAB, MOD_ID);
    public static final RegistryEntry<Block> GENERATOR = BLOCKS.register("creative_generator", () ->
        new CreativeGeneratorBlock(BlockBehaviour.Properties.of().strength(3).lightLevel(state -> 12)
            .setId(ResourceKey.create(Registries.BLOCK, ID))));
    public static final RegistryEntry<Item> GENERATOR_ITEM = ITEMS.register("creative_generator", () ->
        new BlockItem(GENERATOR.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ID)).useBlockDescriptionPrefix()));
    private static final Identifier TANK_ID = Identifier.fromNamespaceAndPath(MOD_ID,"infinite_fluid_tank");
    public static final RegistryEntry<Block> TANK = BLOCKS.register("infinite_fluid_tank", () ->
        new com.arcanedomination.core.common.blocks.InfiniteFluidTankBlock(BlockBehaviour.Properties.of().strength(3).noOcclusion()
            .setId(ResourceKey.create(Registries.BLOCK,TANK_ID))));
    public static final RegistryEntry<Item> TANK_ITEM = ITEMS.register("infinite_fluid_tank", () ->
        new BlockItem(TANK.get(),new Item.Properties().setId(ResourceKey.create(Registries.ITEM,TANK_ID)).useBlockDescriptionPrefix()));
    public static final RegistryEntry<BlockEntityType<com.arcanedomination.core.common.blockentities.InfiniteFluidTankBlockEntity>> TANK_ENTITY =
        BLOCK_ENTITIES.register("infinite_fluid_tank", () -> new BlockEntityType<>(com.arcanedomination.core.common.blockentities.InfiniteFluidTankBlockEntity::new,TANK.get()));
    public static final RegistryEntry<Item> GOGGLES = ITEMS.register("arcane_goggles", () ->
        new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID,"arcane_goggles")))
            .stacksTo(1).equippable(net.minecraft.world.entity.EquipmentSlot.HEAD)));
    public static final RegistryEntry<Item> CODEX = ITEMS.register("codex_arcana", () ->
        new com.arcanedomination.core.common.codex.CodexItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID,"codex_arcana"))).stacksTo(1)));
    public static final RegistryEntry<BlockEntityType<CreativeGeneratorBlockEntity>> GENERATOR_ENTITY = BLOCK_ENTITIES.register("creative_generator", () ->
        new BlockEntityType<>(CreativeGeneratorBlockEntity::new, GENERATOR.get()));
    public static final RegistryEntry<CreativeModeTab> COMMONS = TABS.register("commons", () ->
        CreativeModeTab.builder().title(Component.translatable("itemGroup.arcane_core.commons"))
            .icon(() -> GENERATOR_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> { output.accept(GENERATOR_ITEM.get()); output.accept(TANK_ITEM.get()); output.accept(GOGGLES.get()); output.accept(CODEX.get()); }).build());
    public static void init() {
        BLOCKS.init(); ITEMS.init(); BLOCK_ENTITIES.init(); TABS.init();
    }
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, TANK_ENTITY.get(), (tank, side) -> tank.storage());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, GENERATOR_ENTITY.get(), (generator, side) -> generator.energy());
    }
    private CreativeGeneratorRegistry() {}
}
