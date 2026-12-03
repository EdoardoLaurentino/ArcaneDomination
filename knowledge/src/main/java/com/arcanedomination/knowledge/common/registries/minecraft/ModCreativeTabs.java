package com.arcanedomination.knowledge.common.registries.minecraft;
import com.arcanedomination.knowledge.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
public final class ModCreativeTabs {
    private ModCreativeTabs() {}
    public static final ResourcefulRegistry<CreativeModeTab> CREATIVE_TABS = RegistryHelper.create(BuiltInRegistries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);
    public static final RegistryEntry<CreativeModeTab> TAB = CREATIVE_TABS.register("knowledge", () -> CreativeModeTab.builder()
        .icon(() -> ModItems.GRIMOIRE.get().getDefaultInstance()).title(Component.translatable("itemGroup.arcane_knowledge"))
        .displayItems((parameters, output) -> {
            output.accept(ModItems.KNOWLEDGE_MONOLITH.get());
            output.accept(ModItems.GRIMOIRE.get());
        }).build());
}
