package com.arcanedomination.matter.common.ritual;
import com.arcanedomination.matter.common.blockentities.RitualPillarBlockEntity;
import com.arcanedomination.matter.common.blocks.ArcanePortalBlock;
import com.arcanedomination.matter.common.registries.minecraft.ModItems;
import com.arcanedomination.matter.config.MatterConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public final class ConfinementRitual {
    private record Active(ServerLevel level, BlockPos portal, InteractionHand hand, long started, long finish, Map<Sacrifice,BlockPos> pillars) {}
    private static final Map<UUID,Active> ACTIVE = new HashMap<>();
    private ConfinementRitual() {}
    public static boolean start(ServerPlayer player, ServerLevel level, BlockPos portal, InteractionHand hand) {
        if (ACTIVE.containsKey(player.getUUID())) return false;
        int r = MatterConfig.RITUAL_RADIUS.get();
        Map<Sacrifice,BlockPos> pillars = new EnumMap<>(Sacrifice.class);
        for (BlockPos p : BlockPos.betweenClosed(portal.offset(-r,-r,-r),portal.offset(r,r,r))) {
            if (p.distSqr(portal)>r*r || !level.hasChunkAt(p)) continue;
            if (!(level.getBlockEntity(p) instanceof RitualPillarBlockEntity pillar)) continue;
            Sacrifice type = pillar.sacrifice();
            if (pillar.ready(type)) pillars.putIfAbsent(type,p.immutable());
        }
        if (pillars.size()!=4) {
            StringBuilder missing=new StringBuilder("Missing complete pillars:");
            for (Sacrifice type : Sacrifice.values()) if (!pillars.containsKey(type)) missing.append(" ").append(type.name());
            player.sendOverlayMessage(Component.literal(missing.toString()));
            return false;
        }
        ACTIVE.put(player.getUUID(),new Active(level,portal.immutable(),hand,level.getGameTime(),level.getGameTime()+MatterConfig.RITUAL_TICKS.get(),pillars));
        player.sendOverlayMessage(Component.literal("Confinement started. Keep the vessel and stay near the portal."));
        return true;
    }
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Active ritual = ACTIVE.get(player.getUUID());
        if (ritual==null) return;
        var level=ritual.level();
        var pos=ritual.portal();
        ItemStack vessel=player.getItemInHand(ritual.hand());
        if (player.level()!=level || !player.isAlive() || player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>64
            || !vessel.is(ModItems.EMPTY_VESSEL.get()) || !MatterConfig.CONFINEMENT_ENABLED.get()
            || !level.hasChunkAt(pos) || !(level.getBlockState(pos).getBlock() instanceof ArcanePortalBlock)) {
            cancel(player); return;
        }
        for (var entry : ritual.pillars().entrySet()) {
            if (!level.hasChunkAt(entry.getValue()) || !(level.getBlockEntity(entry.getValue()) instanceof RitualPillarBlockEntity pillar) || !pillar.ready(entry.getKey())) { cancel(player); return; }
        }
        long remaining=ritual.finish()-level.getGameTime();
        if (remaining>0) {
            if (MatterConfig.RITUAL_PARTICLES.get() && level.getGameTime()%2==0) spawnStreams(ritual);
            if (remaining%20==0) player.sendOverlayMessage(Component.literal("Confinement: "+((remaining+19)/20)+"s"));
            return;
        }
        if (!level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState())) { cancel(player); return; }
        for (var entry : ritual.pillars().entrySet()) ((RitualPillarBlockEntity)level.getBlockEntity(entry.getValue())).consume(entry.getKey());
        if (!player.getAbilities().instabuild) vessel.shrink(1);
        ItemStack result=new ItemStack(ModItems.CONFINED_PORTAL.get());
        if (!player.getInventory().add(result) && !result.isEmpty()) net.minecraft.world.Containers.dropItemStack(level,player.getX(),player.getY(),player.getZ(),result);
        if (MatterConfig.RITUAL_PARTICLES.get()) {
            level.sendParticles(ParticleTypes.PORTAL,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,32,.35,.35,.35,.2);
            level.sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,16,.25,.25,.25,.12);
        }
        ACTIVE.remove(player.getUUID());
        player.sendOverlayMessage(Component.translatable("message.arcane_matter.confined"));
    }
    private static int color(Sacrifice type) {
        return switch(type) {
            case MATTER -> 0x4DD9D5;
            case ENERGY -> 0xF04C4C;
            case ESSENCE -> 0xB875FF;
            case LIFE -> 0xFFD05A;
        };
    }
    private static void spawnStreams(Active ritual) {
        var level=ritual.level();
        double elapsed=level.getGameTime()-ritual.started();
        double progress=Math.min(1.0,elapsed/Math.max(1,ritual.finish()-ritual.started()));
        Vec3 target=Vec3.atCenterOf(ritual.portal());
        int count=MatterConfig.RITUAL_PARTICLE_DENSITY.get();
        double phase=elapsed*(.025+.015*progress);
        for (var entry : ritual.pillars().entrySet()) {
            Vec3 from=Vec3.atCenterOf(entry.getValue()).add(0,.65,0);
            var dust=new DustParticleOptions(color(entry.getKey()),.8f);
            for (int i=0;i<count;i++) {
                double t=(phase+(double)i/count)%1.0;
                Vec3 point=from.lerp(target,t);
                double wave=Math.sin(t*Math.PI)*.12;
                level.sendParticles(dust,point.x,point.y+wave,point.z,1,.025,.025,.025,0);
            }
        }
        level.sendParticles(ParticleTypes.PORTAL,target.x,target.y,target.z,2+(int)(progress*4),.15,.15,.15,.05);
    }
    private static void cancel(ServerPlayer player) {
        ACTIVE.remove(player.getUUID()); player.sendOverlayMessage(Component.literal("Confinement interrupted. Sacrifices preserved."));
    }
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) { ACTIVE.remove(event.getEntity().getUUID()); }
}
