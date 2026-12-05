package com.arcanedomination.core.common.blocks;

import com.arcanedomination.core.common.blockentities.InfiniteFluidTankBlockEntity;
import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class InfiniteFluidTankBlock extends RenderingBaseEntityBlock {
    public InfiniteFluidTankBlock(Properties properties) { super(properties); }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state) {
        return new InfiniteFluidTankBlockEntity(pos,state);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit) {
        if(!level.isClientSide() && level.getBlockEntity(pos) instanceof InfiniteFluidTankBlockEntity tank)
            player.sendOverlayMessage(tank.arcaneInspection(state));
        return InteractionResult.SUCCESS;
    }
}
