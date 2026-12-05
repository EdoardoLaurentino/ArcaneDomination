package com.arcanedomination.core.client;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
@EventBusSubscriber(modid="arcane_core",value=Dist.CLIENT)
public final class CoreClient {
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CreativeGeneratorRegistry.TANK_ENTITY.get(),InfiniteTankRenderer::new);
    }
}
