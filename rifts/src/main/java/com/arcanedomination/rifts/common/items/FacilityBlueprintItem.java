package com.arcanedomination.rifts.common.items;

import com.arcanedomination.rifts.common.blockentities.NoeticFacilityBlockEntity;
import com.arcanedomination.rifts.common.construction.FacilityBlueprint;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlocks;
import com.arcanedomination.rifts.config.RiftsConfig;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import com.arcanedomination.rifts.common.construction.FacilityPlacementPreview;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public final class FacilityBlueprintItem extends Item {
    public FacilityBlueprintItem(Properties properties){super(properties);}
    @Override public InteractionResult useOn(UseOnContext context){
        var level=context.getLevel();var player=context.getPlayer();
        if(player==null)return InteractionResult.FAIL;
        if(level.isClientSide())return InteractionResult.SUCCESS;
        if(!RiftsConfig.ENABLED.get()||!RiftsConfig.CONSTRUCTION_ENABLED.get())return InteractionResult.FAIL;
        if(RiftsConfig.CONSTRUCTION_CREATIVE_ONLY.get()&&!player.isCreative()){
            player.sendOverlayMessage(Component.literal("Facility construction is restricted to creative mode on this server."));return InteractionResult.FAIL;
        }
        if(FacilityBlueprint.plan()==null){player.sendOverlayMessage(Component.literal(FacilityBlueprint.error()));return InteractionResult.FAIL;}
        if(!(player instanceof ServerPlayer server))return InteractionResult.FAIL;
        if(player.isShiftKeyDown()&&FacilityPlacementPreview.anchor(server)!=null){
            FacilityPlacementPreview.vertical(server,player.getXRot()<0?1:-1);return InteractionResult.SUCCESS;
        }
        FacilityPlacementPreview.move(server,context.getClickedPos().above());
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(level.isClientSide())return InteractionResult.SUCCESS;
        if(!(player instanceof ServerPlayer server))return InteractionResult.FAIL;
        var anchor=FacilityPlacementPreview.anchor(server);
        if(anchor==null){player.sendOverlayMessage(Component.literal("Right-click a block to start the preview."));return InteractionResult.SUCCESS;}
        if(player.isShiftKeyDown()){
            FacilityPlacementPreview.vertical(server,player.getXRot()<0?1:-1);return InteractionResult.SUCCESS;
        }
        if(!RiftsConfig.ENABLED.get()||!RiftsConfig.CONSTRUCTION_ENABLED.get()||
            (RiftsConfig.CONSTRUCTION_CREATIVE_ONLY.get()&&!player.isCreative())||FacilityBlueprint.plan()==null)return InteractionResult.FAIL;
        if(!level.hasChunkAt(anchor)||level.isOutsideBuildHeight(anchor)||player.distanceToSqr(anchor.getX()+.5,anchor.getY()+.5,anchor.getZ()+.5)>128D*128D){
            player.sendOverlayMessage(Component.literal("Move closer to the preview controller before confirming."));return InteractionResult.FAIL;
        }
        if(!level.getBlockState(anchor).isAir()||!level.getWorldBorder().isWithinBounds(anchor))return InteractionResult.FAIL;
        if(!level.setBlock(anchor,ModBlocks.NOETIC_CRAFTER.get().defaultBlockState(),Block.UPDATE_ALL))return InteractionResult.FAIL;
        if(!(level.getBlockEntity(anchor) instanceof NoeticFacilityBlockEntity controller)||!controller.beginConstruction()){
            level.removeBlock(anchor,false);return InteractionResult.FAIL;
        }
        if(!player.isCreative())player.getItemInHand(hand).shrink(1);
        FacilityPlacementPreview.clear(server);
        player.sendOverlayMessage(Component.literal("Noetic construction started. Keep the site and controller loaded."));
        return InteractionResult.SUCCESS;
    }
}
