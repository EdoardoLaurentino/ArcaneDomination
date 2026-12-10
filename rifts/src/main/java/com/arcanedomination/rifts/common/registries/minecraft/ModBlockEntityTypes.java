package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.arcanedomination.rifts.common.blockentities.BasicMixerBlockEntity;
import com.teamresourceful.resourcefullib.common.registry.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
public final class ModBlockEntityTypes {
    public static final ResourcefulRegistry<BlockEntityType<?>> TYPES=RegistryHelper.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,"arcane_rifts");
    public static final RegistryEntry<BlockEntityType<BasicMixerBlockEntity>> BASIC_MIXER=TYPES.register("basic_mixer",()->new BlockEntityType<>(BasicMixerBlockEntity::new,ModBlocks.BASIC_MIXER.get()));
    public static final RegistryEntry<BlockEntityType<com.arcanedomination.rifts.common.blockentities.NoeticFacilityBlockEntity>> NOETIC_FACILITY=TYPES.register("noetic_facility",()->new BlockEntityType<>(com.arcanedomination.rifts.common.blockentities.NoeticFacilityBlockEntity::new,ModBlocks.NOETIC_CRAFTER.get()));
    private ModBlockEntityTypes(){}
}
