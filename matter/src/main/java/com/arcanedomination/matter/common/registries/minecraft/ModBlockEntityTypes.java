package com.arcanedomination.matter.common.registries.minecraft;
import com.arcanedomination.matter.common.blockentities.ArcaneMachineBlockEntity;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
public final class ModBlockEntityTypes {
    private ModBlockEntityTypes() {}
    public static final ResourcefulRegistry<BlockEntityType<?>> BLOCK_ENTITY_TYPES = RegistryHelper.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModConstants.MOD_ID);
    public static final RegistryEntry<BlockEntityType<ArcaneMachineBlockEntity>> ARCANE_MACHINE = BLOCK_ENTITY_TYPES.register("arcane_machine", () -> new BlockEntityType<>(ArcaneMachineBlockEntity::new, ModBlocks.ARCANE_EXTRACTOR.get(), ModBlocks.ARCANE_DUPLICATOR.get(), ModBlocks.GEM_DUPLICATOR.get(), ModBlocks.FLUID_DUPLICATOR.get()));
    public static final RegistryEntry<BlockEntityType<com.arcanedomination.matter.common.blockentities.RitualPillarBlockEntity>> RITUAL_PILLAR = BLOCK_ENTITY_TYPES.register("ritual_pillar", () -> new BlockEntityType<>(com.arcanedomination.matter.common.blockentities.RitualPillarBlockEntity::new, ModBlocks.RITUAL_PILLAR.get()));
    public static final RegistryEntry<BlockEntityType<com.arcanedomination.matter.common.blockentities.ArcanePortalBlockEntity>> ARCANE_PORTAL = BLOCK_ENTITY_TYPES.register("arcane_portal", () -> new BlockEntityType<>(com.arcanedomination.matter.common.blockentities.ArcanePortalBlockEntity::new, ModBlocks.ARCANE_PORTAL.get()));
}
