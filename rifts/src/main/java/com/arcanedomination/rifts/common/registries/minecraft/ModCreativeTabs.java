package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.rifts.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
public final class ModCreativeTabs {
    private ModCreativeTabs() {}
    public static final ResourcefulRegistry<CreativeModeTab> CREATIVE_TABS = RegistryHelper.create(BuiltInRegistries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);
    public static final RegistryEntry<CreativeModeTab> TAB = CREATIVE_TABS.register("rifts", () -> CreativeModeTab.builder()
        .icon(() -> ModItems.NOETIC_CRAFTER.get().getDefaultInstance()).title(Component.translatable("itemGroup.arcane_rifts"))
        .displayItems((parameters, output) -> {
            output.accept(ModItems.PORT_ENERGY.get());
            output.accept(ModItems.PORT_AGRICULTURE.get());
            output.accept(ModItems.PORT_WOODWORKING.get());
            output.accept(ModItems.PORT_ITEM_INPUT.get());
            output.accept(ModItems.PORT_ITEM_OUTPUT.get());
            output.accept(ModItems.PORT_FLUID_INPUT.get());
            output.accept(ModItems.PORT_FLUID_OUTPUT.get());
            output.accept(ModItems.PORT_NOETIC_INPUT.get());
            output.accept(ModItems.PORT_ALCHEMY.get());
            output.accept(ModItems.FACILITY_BLUEPRINT.get());
            output.accept(ModItems.BASIC_MIXER.get());
            output.accept(ModItems.NOETIC_PRESS.get());
            output.accept(ModFluids.NOETIC_BUCKET.get());
            output.accept(ModItems.NOETIC_CRAFTER.get());
            output.accept(ModItems.NOETIC_EXPANSION.get());
            output.accept(ModItems.KNOWLEDGE_LOG.get());
            output.accept(ModItems.KNOWLEDGE_LEAVES.get());
            output.accept(ModItems.FRUIT_OF_KNOWLEDGE.get());
            output.accept(ModItems.DIMENSIONAL_RIFT.get());
            output.accept(ModItems.ARCANE_ORB.get());
        }).build());
}
