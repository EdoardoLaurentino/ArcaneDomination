package com.teamresourceful.resourcefulbees.client;
import com.teamresourceful.resourcefulbees.client.screen.RuneAltarScreen;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
public final class ResourcefulBeesClient {
    @SubscribeEvent public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.RUNE_ALTAR.get(), RuneAltarScreen::new);
    }
}
