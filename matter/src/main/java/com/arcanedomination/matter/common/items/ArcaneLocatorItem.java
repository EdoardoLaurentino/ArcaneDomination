package com.arcanedomination.matter.common.items;

import com.arcanedomination.matter.config.MatterConfig;
import com.arcanedomination.matter.common.registries.minecraft.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class ArcaneLocatorItem extends Item {
    public ArcaneLocatorItem(Properties properties) { super(properties); }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!MatterConfig.LOCATOR_ENABLED.get()) return InteractionResult.FAIL;
        int RADIUS = MatterConfig.LOCATOR_RADIUS.get();
        BlockPos origin = player.blockPosition();
        BlockPos best = null;
        long bestDistance = Long.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Search only existing loaded chunks; never request or generate a chunk.
        for (int cx = (origin.getX()-RADIUS)>>4; cx <= (origin.getX()+RADIUS)>>4; cx++) {
            for (int cz = (origin.getZ()-RADIUS)>>4; cz <= (origin.getZ()+RADIUS)>>4; cz++) {
                var chunk = server.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (int x = Math.max(cx<<4, origin.getX()-RADIUS); x <= Math.min((cx<<4)+15, origin.getX()+RADIUS); x++) {
                    for (int z = Math.max(cz<<4, origin.getZ()-RADIUS); z <= Math.min((cz<<4)+15, origin.getZ()+RADIUS); z++) {
                        long dx = x-origin.getX(), dz = z-origin.getZ();
                        long horizontal = dx*dx+dz*dz;
                        if (horizontal > RADIUS*RADIUS || horizontal >= bestDistance) continue;
                        for (int y = Math.max(server.getMinY(), MatterConfig.LOCATOR_MIN_Y.get()); y <= Math.min(server.getMaxY(), MatterConfig.LOCATOR_MAX_Y.get()); y++) {
                            long dy = y-origin.getY(), distance = horizontal+dy*dy;
                            if (distance >= bestDistance) continue;
                            if (chunk.getBlockState(cursor.set(x,y,z)).is(ModBlocks.ARCANE_PORTAL.get())) {
                                best = cursor.immutable();
                                bestDistance = distance;
                            }
                        }
                    }
                }
            }
        }
        player.getCooldowns().addCooldown(player.getItemInHand(hand), MatterConfig.LOCATOR_COOLDOWN.get());
        if (best == null) {
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.locator_empty", RADIUS));
        } else {
            int dx=best.getX()-origin.getX(), dz=best.getZ()-origin.getZ(), dy=best.getY()-origin.getY();
            String direction = dx==0 && dz==0 ? "here" : new String[]{"S","SW","W","NW","N","NE","E","SE"}[(int)Math.round(Math.atan2(-dx,dz)*4/Math.PI)&7];
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.locator_found", Math.round(Math.sqrt(bestDistance)), direction, dy, best.getX(), best.getY(), best.getZ()));
        }
        return InteractionResult.SUCCESS;
    }
}
