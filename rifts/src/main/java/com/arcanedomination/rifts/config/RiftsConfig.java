package com.arcanedomination.rifts.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RiftsConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    // Reserved for gameplay settings as the discipline is implemented.
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("Reserved until this discipline has gameplay mechanics.").define("enabled", true);
    public static final ModConfigSpec SPEC = B.build();
    private RiftsConfig() {}
}
