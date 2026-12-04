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
        if (!level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        ItemStack confined = new ItemStack(ModItems.CONFINED_PORTAL.get());
        if (!player.getInventory().add(confined) && !confined.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), confined);
        }
        player.sendOverlayMessage(Component.translatable("message.arcane_matter.confined"));
        return InteractionResult.SUCCESS;
    }
}
