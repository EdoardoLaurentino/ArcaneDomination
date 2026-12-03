package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.blocks.RuneAltarBlock;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
public final class ModBlocks {
    private ModBlocks() {}
    public static final com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry<Block> BLOCKS = ResourcefulRegistries.createForBlocks(ModConstants.MOD_ID);
    public static final RegistryEntry<Block> RUNE_ALTAR = BLOCKS.register("rune_altar", () -> new RuneAltarBlock(
        BlockBehaviour.Properties.of().strength(2).sound(SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID,"rune_altar")))));
}
