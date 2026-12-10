package com.arcanedomination.rifts.common.blocks;
import com.arcanedomination.rifts.common.blockentities.NoeticFacilityBlockEntity;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlockEntityTypes;
import com.arcanedomination.rifts.common.registries.minecraft.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class NoeticFacilityBlock extends BasicMixerBlock {
    public NoeticFacilityBlock(Properties p){super(p);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new NoeticFacilityBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide()?null:createTickerHelper(type,ModBlockEntityTypes.NOETIC_FACILITY.get(),NoeticFacilityBlockEntity::tick);}
    @Override public InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide()&&level.getBlockEntity(pos) instanceof NoeticFacilityBlockEntity c&&c.constructing()){
            player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(c.constructionStatus()+" ("+c.constructionPercent()+"%)"));return InteractionResult.SUCCESS;
        }
        if(player.isShiftKeyDown()){
            if(!level.isClientSide()&&level.getBlockEntity(pos) instanceof NoeticFacilityBlockEntity facility)
                com.arcanedomination.rifts.common.blockentities.FacilityPortBlockEntity.select(player,facility);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state,level,pos,player,hit);
    }
    @Override protected InteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(stack.is(ModItems.NOETIC_EXPANSION.get())){
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(level.getBlockEntity(pos) instanceof NoeticFacilityBlockEntity facility&&facility.expand()){
                if(!player.isCreative())stack.shrink(1);return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        return super.useItemOn(stack,state,level,pos,player,hand,hit);
    }
}
