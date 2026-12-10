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
public class BasicMixerBlock extends RenderingBaseEntityBlock implements MenuBlock {
    public BasicMixerBlock(Properties p){super(p);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new BasicMixerBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide()?null:createTickerHelper(type,ModBlockEntityTypes.BASIC_MIXER.get(),BasicMixerBlockEntity::tick);}
    @Override public InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return MenuBlock.super.useWithoutItem(state,level,pos,player,hit);}
    @Override protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,net.minecraft.world.InteractionHand hand,BlockHitResult hit){
        if(!(stack.getItem() instanceof net.minecraft.world.item.BucketItem)&&!stack.is(net.minecraft.world.item.Items.BUCKET))return super.useItemOn(stack,state,level,pos,player,hand,hit);
        if(level.isClientSide())return InteractionResult.SUCCESS;
        if(level.getBlockEntity(pos) instanceof BasicMixerBlockEntity mixer){
            var result=mixer.exchangeBucket(stack);
            if(!result.isEmpty()){
                player.setItemInHand(hand,net.minecraft.world.item.ItemUtils.createFilledResult(stack,player,result));
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.FAIL;
    }
}
