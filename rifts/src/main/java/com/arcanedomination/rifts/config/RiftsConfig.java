package com.arcanedomination.rifts.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RiftsConfig {
    public static final int GRID_LIMIT=15;
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue ENABLED = B.define("enabled",true);
    public static final ModConfigSpec.IntValue INITIAL_GRID, MAX_GRID, EXPANSION_STEP, FLUID_CAPACITY, OUTPUT_SLOTS, PROCESS_INTERVAL;
    public static final ModConfigSpec.BooleanValue ENERGY_ENABLED;
    public static final ModConfigSpec.IntValue ENERGY_CAPACITY, MAX_RECEIVE, FE_PER_EXTRA_WORK, MAX_SPEED;
    public static final ModConfigSpec.IntValue PRESS_TICKS, FLUID_PER_FRUIT;
    public static final ModConfigSpec.IntValue BASIC_MIXER_TIME_MULTIPLIER, FACILITY_MIXER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ALCHEMY_TICKS, ALCHEMY_FLUID;
    public static final ModConfigSpec.BooleanValue CONSTRUCTION_ENABLED, CONSTRUCTION_CREATIVE_ONLY;
    public static final ModConfigSpec.IntValue CONSTRUCTION_BUDGET;
    public static final ModConfigSpec SPEC;
    static {
        B.push("noetic_crafter");
        INITIAL_GRID=B.defineInRange("initialGridSize",3,1,GRID_LIMIT);
        MAX_GRID=B.defineInRange("maxGridSize",9,1,GRID_LIMIT);
        EXPANSION_STEP=B.defineInRange("gridExpansionStep",2,1,GRID_LIMIT);
        FLUID_CAPACITY=B.defineInRange("fluidCapacity",64000,1,100000000);
        OUTPUT_SLOTS=B.defineInRange("outputSlots",27,1,108);
        PROCESS_INTERVAL=B.defineInRange("processIntervalTicks",5,1,20);
        B.pop();
        B.push("energy");
        ENERGY_ENABLED=B.define("enabled",true);
        ENERGY_CAPACITY=B.defineInRange("capacity",100000,1,100000000);
        MAX_RECEIVE=B.defineInRange("maxReceive",1000,1,100000000);
        FE_PER_EXTRA_WORK=B.comment("FE per extra productive work tick per occupied template slot. Base production is always free of FE.").defineInRange("fePerExtraWorkTick",20,1,1000000);
        MAX_SPEED=B.defineInRange("maxSpeedMultiplier",16,1,64);
        B.pop();
        B.push("noetic_press");
        PRESS_TICKS=B.defineInRange("productionTicks",200,1,72000);
        FLUID_PER_FRUIT=B.defineInRange("fluidPerFruit",1000,1,100000000);
        B.pop();
        B.push("mixing");
        BASIC_MIXER_TIME_MULTIPLIER=B.defineInRange("basicTimeMultiplier",8,1,100);
        FACILITY_MIXER_FE_PER_TICK=B.defineInRange("facilityFePerWorkTick",40,1,1000000);
        B.pop();
        B.push("alchemy");
        ALCHEMY_TICKS=B.defineInRange("brewTicks",400,1,72000);
        ALCHEMY_FLUID=B.defineInRange("noeticPerPotion",100,1,100000000);
        B.pop();
        B.push("construction");
        CONSTRUCTION_ENABLED=B.define("enabled",true);
        CONSTRUCTION_CREATIVE_ONLY=B.comment("Keep enabled until claim integration and survival costs are finalized.").define("creativeOnly",true);
        CONSTRUCTION_BUDGET=B.defineInRange("blocksPerTickPerDimension",128,1,1024);
        B.pop();
        SPEC=B.build();
    }
    public static int initialGrid(){return Math.min(INITIAL_GRID.get(),MAX_GRID.get());}
    public static int expand(int current){return Math.max(current,Math.min(MAX_GRID.get(),current+EXPANSION_STEP.get()));}
    private RiftsConfig() {}
}
