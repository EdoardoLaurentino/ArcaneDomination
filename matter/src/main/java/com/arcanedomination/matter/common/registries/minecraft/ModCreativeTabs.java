package com.arcanedomination.matter.common.registries.minecraft;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
public final class ModCreativeTabs {
    private ModCreativeTabs() {}
    public static final ResourcefulRegistry<CreativeModeTab> CREATIVE_TABS = RegistryHelper.create(BuiltInRegistries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);
    public static final RegistryEntry<CreativeModeTab> TAB = CREATIVE_TABS.register("matter", () -> CreativeModeTab.builder()
        .icon(() -> ModItems.ARCANE_WAND.get().getDefaultInstance()).title(Component.translatable("itemGroup.arcane_matter"))
        .displayItems((parameters, output) -> {
            output.accept(ModItems.RUNE_ALTAR.get());
            output.accept(ModItems.IRON_CORE.get());
            output.accept(ModItems.GOLD_CORE.get());
            output.accept(ModItems.ARCANE_WAND.get());
            output.accept(ModItems.IRON_RUNE.get());
            output.accept(ModItems.GOLD_RUNE.get());
            output.accept(ModItems.IRON_ESSENCE.get());
            output.accept(ModItems.GOLD_ESSENCE.get());
        }).build());
}
