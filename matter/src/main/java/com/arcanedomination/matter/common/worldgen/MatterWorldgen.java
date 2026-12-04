package com.arcanedomination.matter.common.worldgen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class MatterWorldgen {
    public static final DeferredRegister<PlacementModifierType<?>> TYPES = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, "arcane_matter");
    public static final Supplier<PlacementModifierType<PortalConfigFilter>> PORTAL_CONFIG = TYPES.register("portal_config", () -> () -> PortalConfigFilter.CODEC);
    private MatterWorldgen() {}
}
