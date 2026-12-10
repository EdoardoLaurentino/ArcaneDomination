package com.arcanedomination.rifts.client;

import com.arcanedomination.rifts.common.registries.minecraft.ModFluids;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

@EventBusSubscriber(modid="arcane_rifts",value=Dist.CLIENT)
public final class RiftsClient {
    @SubscribeEvent public static void registerMenuScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){
        event.register(com.arcanedomination.rifts.common.registries.minecraft.ModMenuTypes.FACILITY.get(),com.arcanedomination.rifts.client.screen.FacilityScreen::new);
        event.register(com.arcanedomination.rifts.common.registries.minecraft.ModMenuTypes.BASIC_MIXER.get(),com.arcanedomination.rifts.client.screen.BasicMixerScreen::new);
    }
    @SubscribeEvent public static void registerFluidModels(RegisterFluidModelsEvent event){
        event.register(new FluidModel.Unbaked(
            new Material(Identifier.fromNamespaceAndPath("arcane_rifts","block/noetic_still"),true),
            new Material(Identifier.fromNamespaceAndPath("arcane_rifts","block/noetic_flow"),true),
            null,FluidTintSources.constant(0xffffffff,0xffffffff)),
            ModFluids.NOETIC_FLUID,ModFluids.FLOWING_NOETIC_FLUID);
    }
}
