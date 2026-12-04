package com.arcanedomination.core.common.blocks;

import com.arcanedomination.core.common.blockentities.CreativeGeneratorBlockEntity;
import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CreativeGeneratorBlock extends RenderingBaseEntityBlock {
    public CreativeGeneratorBlock(Properties properties) { super(properties); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeGeneratorBlockEntity(pos, state);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, CreativeGeneratorRegistry.GENERATOR_ENTITY.get(), CreativeGeneratorBlockEntity::tick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendOverlayMessage(Component.literal("Creative Generator: " + (com.arcanedomination.core.config.CommonsConfig.GENERATOR_ENABLED.get() ? com.arcanedomination.core.config.CommonsConfig.GENERATOR_OUTPUT.get() + " FE/t per face" : "Disabled")));
        return InteractionResult.SUCCESS;
    }
}
