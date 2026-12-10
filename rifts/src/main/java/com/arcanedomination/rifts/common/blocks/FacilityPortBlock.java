package com.arcanedomination.rifts.common.blocks;

import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import com.arcanedomination.rifts.common.blockentities.FacilityPortBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class FacilityPortBlock extends RenderingBaseEntityBlock {
    public enum Role { ENERGY, AGRICULTURE, WOODWORKING, ALCHEMY, ITEM_INPUT, ITEM_OUTPUT, FLUID_INPUT, FLUID_OUTPUT, NOETIC_INPUT }
    private final Role role;
    public FacilityPortBlock(Properties properties,Role role){super(properties);this.role=role;}
    public Role role(){return role;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new FacilityPortBlockEntity(pos,state);}
    @Override public InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide()&&level.getBlockEntity(pos) instanceof FacilityPortBlockEntity port){
            if(player.isShiftKeyDown())port.linkSelected(player);
            else player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(port.isLinked()?"Noetic port connected":"Noetic port disconnected"));
        }
        return InteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,net.minecraft.world.InteractionHand hand,BlockHitResult hit){
        if(role!=Role.NOETIC_INPUT||!stack.is(com.arcanedomination.rifts.common.registries.minecraft.ModFluids.NOETIC_BUCKET.get()))return super.useItemOn(stack,state,level,pos,player,hand,hit);
        if(level.isClientSide())return InteractionResult.SUCCESS;
        if(level.getBlockEntity(pos) instanceof FacilityPortBlockEntity port&&port.controller()!=null){
            var result=port.controller().exchangeBucket(stack);
            if(!result.isEmpty()){player.setItemInHand(hand,net.minecraft.world.item.ItemUtils.createFilledResult(stack,player,result));return InteractionResult.SUCCESS;}
        }
        return InteractionResult.FAIL;
    }
}
