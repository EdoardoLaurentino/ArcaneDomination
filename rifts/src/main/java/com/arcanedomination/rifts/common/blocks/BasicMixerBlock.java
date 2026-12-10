package com.arcanedomination.rifts.common.blocks;
import com.arcanedomination.core.common.blocks.base.MenuBlock;
import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import com.arcanedomination.rifts.common.blockentities.BasicMixerBlockEntity;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class BasicMixerBlock extends RenderingBaseEntityBlock implements MenuBlock {
    public BasicMixerBlock(Properties p){super(p);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new BasicMixerBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide()?null:createTickerHelper(type,ModBlockEntityTypes.BASIC_MIXER.get(),BasicMixerBlockEntity::tick);}
    @Override public InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return MenuBlock.super.useWithoutItem(state,level,pos,player,hit);}
}
