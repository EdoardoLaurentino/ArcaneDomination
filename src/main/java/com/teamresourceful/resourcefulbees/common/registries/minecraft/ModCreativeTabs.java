package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
public final class ModCreativeTabs {
    private ModCreativeTabs() {}
    public static final ResourcefulRegistry<CreativeModeTab> CREATIVE_TABS = ResourcefulRegistries.create(BuiltInRegistries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);
    public static final RegistryEntry<CreativeModeTab> RUNES = CREATIVE_TABS.register("runes", () -> CreativeModeTab.builder()
        .icon(() -> ModItems.IRON_RUNE.get().getDefaultInstance()).title(Component.literal("Arcane Domination"))
        .displayItems((parameters, output) -> {
            output.accept(ModItems.RUNE_ALTAR.get());
            output.accept(ModItems.IRON_RUNE.get());
            output.accept(ModItems.GOLD_RUNE.get());
            output.accept(ModItems.IRON_ESSENCE.get());
            output.accept(ModItems.GOLD_ESSENCE.get());
            output.accept(ModItems.ARCANE_WAND.get());
            output.accept(ModItems.ARCANE_ORB.get());
            output.accept(ModItems.GRIMOIRE.get());
            output.accept(ModItems.IRON_CORE.get());
            output.accept(ModItems.GOLD_CORE.get());
            output.accept(ModItems.DIMENSIONAL_RIFT.get());
            output.accept(ModItems.KNOWLEDGE_MONOLITH.get());
        }).build());
}
