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
        if(!level.isClientSide() && level.getBlockEntity(pos) instanceof InfiniteFluidTankBlockEntity tank) {
            if(player.isShiftKeyDown()) {
                var report = new StringBuilder("Tank diagnostic ").append(pos);
                var lava = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA);
                for(var side : net.minecraft.core.Direction.values()) {
                    var handler=level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,pos,side);
                    var adjacent=level.getBlockState(pos.relative(side)).getBlock();
                    report.append(" | ").append(side).append(": ").append(handler==null?"NULL":"OK");
                    report.append(" neighbor=").append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(adjacent));
                    if(handler!=null) {
                        try(var tx=net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                            report.append(" lava test=").append(handler.insert(lava,1000,tx)).append("mB");
                            // Deliberately do not commit: diagnostic only.
                        }
                    }
                }
                com.mojang.logging.LogUtils.getLogger().info("{}",report);
                player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Tank diagnostic written to latest.log"));
            } else player.sendOverlayMessage(tank.arcaneInspection(state));
        }
        return InteractionResult.SUCCESS;
    }
}
