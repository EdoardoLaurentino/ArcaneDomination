package com.arcanedomination.matter.client;
import com.arcanedomination.matter.client.screen.ArcaneMachineScreen;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.matter.common.registries.minecraft.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
public final class MatterClient {
    @SubscribeEvent public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.ARCANE_MACHINE.get(), ArcaneMachineScreen::new);
    }
    @SubscribeEvent public static void registerRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(com.arcanedomination.matter.common.registries.minecraft.ModBlockEntityTypes.ARCANE_PORTAL.get(), com.arcanedomination.matter.client.render.ArcanePortalRenderer::new);
    }
}
