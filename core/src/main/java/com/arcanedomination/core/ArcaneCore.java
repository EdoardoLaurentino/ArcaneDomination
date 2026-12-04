package com.arcanedomination.core;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
@Mod("arcane_core")
public final class ArcaneCore {
    public ArcaneCore(IEventBus modBus) {
        CreativeGeneratorRegistry.init();
        modBus.addListener(CreativeGeneratorRegistry::registerCapabilities);
    }
}
