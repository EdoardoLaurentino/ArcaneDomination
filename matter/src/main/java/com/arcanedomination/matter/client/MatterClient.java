package com.arcanedomination.matter.client;
import com.arcanedomination.matter.client.screen.RuneAltarScreen;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.matter.common.registries.minecraft.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
public final class MatterClient {
    @SubscribeEvent public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.RUNE_ALTAR.get(), RuneAltarScreen::new);
    }
}
