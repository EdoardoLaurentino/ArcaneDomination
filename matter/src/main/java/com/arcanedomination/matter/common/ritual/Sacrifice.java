package com.arcanedomination.matter.common.ritual;
import com.arcanedomination.matter.config.MatterConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
public enum Sacrifice {
    MATTER, ENERGY, ESSENCE, LIFE;
    public String itemId() { return switch(this) {
        case MATTER -> MatterConfig.MATTER_ITEM.get();
        case ENERGY -> MatterConfig.ENERGY_ITEM.get();
        case ESSENCE -> MatterConfig.ESSENCE_ITEM.get();
        case LIFE -> MatterConfig.LIFE_ITEM.get();
    }; }
    public int count() { return switch(this) {
        case MATTER -> MatterConfig.MATTER_COUNT.get();
        case ENERGY -> MatterConfig.ENERGY_COUNT.get();
        case ESSENCE -> MatterConfig.ESSENCE_COUNT.get();
        case LIFE -> MatterConfig.LIFE_COUNT.get();
    }; }
    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && itemId().equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }
    public static Sacrifice match(ItemStack stack) {
        for (Sacrifice value : values()) if (value.matches(stack)) return value;
        return null;
    }
}
