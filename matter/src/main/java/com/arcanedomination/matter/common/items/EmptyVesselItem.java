package com.arcanedomination.matter.common.items;

import com.arcanedomination.matter.common.blocks.ArcanePortalBlock;
import com.arcanedomination.matter.common.registries.minecraft.ModItems;
import com.arcanedomination.matter.config.MatterConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

public final class EmptyVesselItem extends Item {
    public EmptyVesselItem(Properties properties) { super(properties); }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var player = context.getPlayer();
        if (player == null || !(level.getBlockState(pos).getBlock() instanceof ArcanePortalBlock)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!MatterConfig.CONFINEMENT_ENABLED.get()) {
            player.sendOverlayMessage(Component.literal("Portal confinement is disabled."));
            return InteractionResult.FAIL;
        }
        if (!player.isShiftKeyDown()) {
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.confine_hint"));
            return InteractionResult.SUCCESS;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            return com.arcanedomination.matter.common.ritual.ConfinementRitual.start(serverPlayer,serverLevel,pos,context.getHand()) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        return InteractionResult.FAIL;
    }
}
