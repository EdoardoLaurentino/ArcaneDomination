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
        .icon(() -> ModItems.ARCANE_ESSENCE.get().getDefaultInstance()).title(Component.translatable("itemGroup.arcane_matter"))
        .displayItems((parameters, output) -> {
            output.accept(ModItems.ARCANE_PORTAL.get());
            output.accept(ModItems.ARCANE_EXTRACTOR.get());
            output.accept(ModItems.SPEED_UPGRADE.get());
            output.accept(ModItems.ARCANE_DUPLICATOR.get());
            output.accept(ModItems.GEM_DUPLICATOR.get());
            output.accept(ModItems.FLUID_DUPLICATOR.get());
            output.accept(ModItems.ARCANE_ESSENCE.get());
            output.accept(ModItems.EMPTY_VESSEL.get());
            output.accept(ModItems.CONFINED_PORTAL.get());
            output.accept(ModItems.ARCANE_LOCATOR.get());
            output.accept(ModItems.RITUAL_PILLAR.get());
        }).build());
}
