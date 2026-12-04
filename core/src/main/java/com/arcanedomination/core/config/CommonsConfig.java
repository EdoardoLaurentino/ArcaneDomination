package com.arcanedomination.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CommonsConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue GOGGLES_ENABLED = B.define("goggles.enabled", true);
    public static final ModConfigSpec.IntValue GOGGLES_RANGE = B.defineInRange("goggles.range", 6, 1, 16);
    public static final ModConfigSpec.IntValue GOGGLES_INTERVAL = B.defineInRange("goggles.intervalTicks", 10, 5, 100);
    public static final ModConfigSpec.BooleanValue GENERATOR_ENABLED = B.define("creativeGenerator.enabled", true);
    public static final ModConfigSpec.IntValue GENERATOR_OUTPUT = B.defineInRange("creativeGenerator.outputPerFace", 20000, 1, 1000000);
    public static final ModConfigSpec.IntValue GENERATOR_CAPACITY = B.defineInRange("creativeGenerator.capacity", 1000000, 1, 100000000);
    public static final ModConfigSpec SPEC = B.build();
    private CommonsConfig() {}
}
