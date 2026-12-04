package com.arcanedomination.matter.common.worldgen;
import com.arcanedomination.matter.config.MatterConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
public final class PortalConfigFilter extends PlacementFilter {
    public static final PortalConfigFilter INSTANCE = new PortalConfigFilter();
    public static final MapCodec<PortalConfigFilter> CODEC = MapCodec.unit(INSTANCE);
    @Override protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        if (!MatterConfig.SPEC.isLoaded()) return false;
        return MatterConfig.WORLDGEN_ENABLED.get() && pos.getY() >= MatterConfig.WORLDGEN_MIN_Y.get()
            && pos.getY() <= MatterConfig.WORLDGEN_MAX_Y.get()
            && random.nextInt(MatterConfig.WORLDGEN_CHANCE.get()) == 0;
    }
    @Override public PlacementModifierType<?> type() { return MatterWorldgen.PORTAL_CONFIG.get(); }
}
