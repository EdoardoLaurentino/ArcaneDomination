package com.arcanedomination.matter.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

public final class MatterConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue MANUAL_ENABLED = B.define("portal.manualExtraction", true);
    public static final ModConfigSpec.BooleanValue CONFINEMENT_ENABLED = B.define("portal.confinement", true);
    public static final ModConfigSpec.IntValue STABILITY = B.defineInRange("portal.initialUsableStability", 8, 1, 128);
    public static final ModConfigSpec.IntValue MANUAL_OUTPUT = B.defineInRange("portal.manualOutput", 1, 1, 64);
    public static final ModConfigSpec.BooleanValue EXTRACTOR_ENABLED = B.define("extractor.enabled", true);
    public static final ModConfigSpec.BooleanValue ADJACENT_ENABLED = B.define("extractor.adjacentPortal", true);
    public static final ModConfigSpec.IntValue EXTRACTOR_TICKS = B.defineInRange("extractor.cycleTicks", 400, 1, 72000);
    public static final ModConfigSpec.IntValue EXTRACTOR_FE = B.defineInRange("extractor.energyPerCycle", 400, 0, 100000000);
    public static final ModConfigSpec.IntValue EXTRACTOR_OUTPUT = B.defineInRange("extractor.output", 1, 1, 64);
    public static final ModConfigSpec.BooleanValue DUPLICATOR_ENABLED = B.define("duplicator.enabled", true);
    public static final ModConfigSpec.IntValue DUPLICATOR_TICKS = B.defineInRange("duplicator.cycleTicks", 200, 1, 72000);
    public static final ModConfigSpec.IntValue DUPLICATOR_FE = B.defineInRange("duplicator.energyPerEssence", 2000, 0, 1000000);
    public static final ModConfigSpec.IntValue COMMON_COST = B.defineInRange("duplicator.commonEssence", 1, 1, 64);
    public static final ModConfigSpec.IntValue MEDIUM_COST = B.defineInRange("duplicator.mediumEssence", 2, 1, 64);
    public static final ModConfigSpec.IntValue RARE_COST = B.defineInRange("duplicator.rareEssence", 4, 1, 64);
    public static final ModConfigSpec.IntValue DUPLICATOR_OUTPUT = B.defineInRange("duplicator.output", 2, 2, 64);
    public static final ModConfigSpec.BooleanValue LOCATOR_ENABLED = B.define("locator.enabled", true);
    public static final ModConfigSpec.IntValue LOCATOR_RADIUS = B.defineInRange("locator.radius", 48, 1, 64);
    public static final ModConfigSpec.IntValue LOCATOR_COOLDOWN = B.defineInRange("locator.cooldownTicks", 100, 20, 1200);
    public static final ModConfigSpec.IntValue EXTRACTOR_CAPACITY = B.defineInRange("extractor.capacity", 20000, 1, 100000000);
    public static final ModConfigSpec.IntValue DUPLICATOR_CAPACITY = B.defineInRange("duplicator.capacity", 20000, 1, 100000000);
    public static final ModConfigSpec.BooleanValue CONFINED_ENABLED = B.define("extractor.confinedPortal", true);
    public static final ModConfigSpec.BooleanValue WORLDGEN_ENABLED = B.define("worldgen.enabled", true);
    public static final ModConfigSpec.IntValue WORLDGEN_CHANCE = B.comment("Additional chance filter; baseline rarity remains in the placed feature datapack.").defineInRange("worldgen.additionalRarity", 1, 1, 10000);
    public static final ModConfigSpec.IntValue WORLDGEN_MIN_Y = B.defineInRange("worldgen.minY", -48, -2048, 2048);
    public static final ModConfigSpec.IntValue WORLDGEN_MAX_Y = B.defineInRange("worldgen.maxY", 48, -2048, 2048);
    public static final ModConfigSpec.IntValue LOCATOR_MIN_Y = B.defineInRange("locator.minY", -64, -2048, 2048);
    public static final ModConfigSpec.IntValue LOCATOR_MAX_Y = B.defineInRange("locator.maxY", 320, -2048, 2048);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ALLOWED_TAGS = B.comment("Item tags automatically accepted by the duplicator. No leading # required.")
        .defineListAllowEmpty("duplicator.materials.allowedTags", List.of("arcane_matter:duplicable_ores", "c:ores", "c:ingots"), () -> "c:ingots", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> WHITELIST = B.comment("Additional item IDs. Missing mods are safe.")
        .defineListAllowEmpty("duplicator.materials.whitelist", List.<String>of(), () -> "minecraft:iron_ingot", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST = B.comment("Excluded item IDs; overrides whitelist and allowed tags.")
        .defineListAllowEmpty("duplicator.materials.blacklist", List.of("minecraft:netherite_ingot"), () -> "minecraft:netherite_ingot", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CUSTOM_COSTS = B.comment("Entries use namespace:item=cost, with cost between 1 and 64. Last entry wins; does not whitelist items.")
        .defineListAllowEmpty("duplicator.materials.customEssenceCosts", List.<String>of(), () -> "minecraft:gold_ingot=3", MaterialRules::validCost);
    public static final ModConfigSpec.IntValue RITUAL_RADIUS = B.defineInRange("ritual.radius", 5, 1, 12);
    public static final ModConfigSpec.IntValue RITUAL_TICKS = B.defineInRange("ritual.durationTicks", 200, 1, 12000);
    public static final ModConfigSpec.ConfigValue<String> MATTER_ITEM = B.define("ritual.matterItem", "minecraft:diamond_block", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<String> ENERGY_ITEM = B.define("ritual.energyItem", "minecraft:redstone_block", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<String> ESSENCE_ITEM = B.define("ritual.essenceItem", "arcane_matter:arcane_essence", MaterialRules::validId);
    public static final ModConfigSpec.ConfigValue<String> LIFE_ITEM = B.define("ritual.lifeItem", "minecraft:nether_star", MaterialRules::validId);
    public static final ModConfigSpec.IntValue MATTER_COUNT = B.defineInRange("ritual.matterCount", 4, 1, 64);
    public static final ModConfigSpec.IntValue ENERGY_COUNT = B.defineInRange("ritual.energyCount", 4, 1, 64);
    public static final ModConfigSpec.IntValue ESSENCE_COUNT = B.defineInRange("ritual.essenceCount", 32, 1, 64);
    public static final ModConfigSpec.IntValue LIFE_COUNT = B.defineInRange("ritual.lifeCount", 1, 1, 64);
    public static final ModConfigSpec.BooleanValue RITUAL_PARTICLES = B.define("ritual.particlesEnabled", true);
    public static final ModConfigSpec.IntValue RITUAL_PARTICLE_DENSITY = B.defineInRange("ritual.particlesPerStream", 5, 1, 12);
    public static final ModConfigSpec SPEC = B.build();
    private MatterConfig() {}
}
