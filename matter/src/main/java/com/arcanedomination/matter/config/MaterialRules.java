package com.arcanedomination.matter.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

/** Server-owned item policy; identifiers are compared without resolving absent mods. */
public final class MaterialRules {
    private MaterialRules() {}

    public static boolean validId(Object value) {
        return value instanceof String text && text.indexOf(':') > 0 && Identifier.tryParse(text) != null;
    }

    private static int parseCost(String entry) {
        int split = entry.lastIndexOf('=');
        if (split <= 0 || !validId(entry.substring(0, split))) return -1;
        try {
            int cost = Integer.parseInt(entry.substring(split + 1));
            return cost >= 1 && cost <= 64 ? cost : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public static boolean validCost(Object value) {
        return value instanceof String text && parseCost(text) > 0;
    }

    public static boolean allowed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null) return false;
        // Never allow recursive duplication of any Arcane Domination item.
        String namespace = id.getNamespace();
        if (namespace.equals("arcane_core") || namespace.equals("arcane_matter")
                || namespace.equals("arcane_rifts") || namespace.equals("arcane_knowledge")) return false;
        String key = id.toString();
        // Unprocessed ores and raw metals are never templates, including legacy config tags.
        if (stack.is(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c","ores")))
                || stack.is(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c","raw_materials")))
                || id.getPath().startsWith("raw_") || id.getPath().endsWith("_ore")) return false;
        if (!MatterConfig.SPEC.isLoaded()) {
            return !key.equals("minecraft:netherite_ingot") && isIngot(stack);
        }
        if (MatterConfig.BLACKLIST.get().contains(key)) return false;
        if (MatterConfig.WHITELIST.get().contains(key)) return true;
        if (!isIngot(stack)) return false;
        for (String tag : MatterConfig.ALLOWED_TAGS.get()) {
            Identifier parsed = Identifier.tryParse(tag);
            if (parsed != null && stack.is(TagKey.create(Registries.ITEM, parsed))) return true;
        }
        return false;
    }

    public static boolean allowedGem(ItemStack stack) {
        if(stack.isEmpty()) return false;
        Identifier id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(id==null || id.getNamespace().startsWith("arcane_")) return false;
        String key=id.toString();
        if(id.getPath().endsWith("_ore") || id.getPath().startsWith("raw_") || stack.is(TagKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath("c","ores")))) return false;
        if(MatterConfig.SPEC.isLoaded()) {
            if(MatterConfig.GEM_BLACKLIST.get().contains(key)) return false;
            if(MatterConfig.GEM_WHITELIST.get().contains(key)) return true;
        }
        return java.util.Set.of("minecraft:diamond","minecraft:emerald","minecraft:amethyst_shard","minecraft:lapis_lazuli","minecraft:quartz").contains(key)
            || stack.is(TagKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath("c","gems")));
    }

    private static boolean isIngot(ItemStack stack) {
        String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return key.equals("minecraft:iron_ingot") || key.equals("minecraft:gold_ingot") || key.equals("minecraft:copper_ingot")
            || key.equals("minecraft:netherite_ingot")
            || stack.is(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c","ingots")));
    }

    public static int essenceCost(ItemStack stack, int fallback) {
        String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (!MatterConfig.SPEC.isLoaded()) return fallback;
        int cost = fallback;
        for (String entry : MatterConfig.CUSTOM_COSTS.get()) {
            int split = entry.lastIndexOf('=');
            if (split > 0 && entry.substring(0, split).equals(key)) {
                int parsed = parseCost(entry);
                if (parsed > 0) cost = parsed;
            }
        }
        return cost;
    }
}
