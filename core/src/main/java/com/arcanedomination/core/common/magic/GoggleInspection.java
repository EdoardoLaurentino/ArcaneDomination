package com.arcanedomination.core.common.magic;
import com.arcanedomination.core.config.CommonsConfig;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
public final class GoggleInspection {
    private GoggleInspection() {}
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!CommonsConfig.GOGGLES_ENABLED.get() || player.level().getGameTime() % CommonsConfig.GOGGLES_INTERVAL.get() != 0 || !player.getItemBySlot(EquipmentSlot.HEAD).is(CreativeGeneratorRegistry.GOGGLES.get())) return;
        if (!(player.pick(CommonsConfig.GOGGLES_RANGE.get(), 1, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var pos = hit.getBlockPos();
        if (!player.level().hasChunkAt(pos)) return;
        var state = player.level().getBlockState(pos);
        if (player.level().getBlockEntity(pos) instanceof ArcaneInspectable inspectable) {
            player.sendOverlayMessage(inspectable.arcaneInspection(state));
        } else if (state.getBlock() instanceof ArcaneInspectable inspectable) {
            player.sendOverlayMessage(inspectable.arcaneInspection(state));
        }
    }
}
