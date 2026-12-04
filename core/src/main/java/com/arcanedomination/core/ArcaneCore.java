package com.arcanedomination.core;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
@Mod("arcane_core")
public final class ArcaneCore {
    public ArcaneCore(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, com.arcanedomination.core.config.CommonsConfig.SPEC, "arcane-commons.toml");
        CreativeGeneratorRegistry.init();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.core.common.magic.GoggleInspection::onPlayerTick);
        modBus.addListener(CreativeGeneratorRegistry::registerCapabilities);
    }
}
