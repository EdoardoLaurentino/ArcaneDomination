package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.blockentities.RuneAltarBlockEntity;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefulbees.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
public final class ModBlockEntityTypes {
    private ModBlockEntityTypes() {}
    public static final ResourcefulRegistry<BlockEntityType<?>> BLOCK_ENTITY_TYPES = RegistryHelper.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModConstants.MOD_ID);
    public static final RegistryEntry<BlockEntityType<RuneAltarBlockEntity>> RUNE_ALTAR = BLOCK_ENTITY_TYPES.register("rune_altar", () -> new BlockEntityType<>(RuneAltarBlockEntity::new, ModBlocks.RUNE_ALTAR.get()));
}
