package com.arcanedomination.matter;
import com.arcanedomination.matter.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_matter")
public final class ArcaneMatter {
    public ArcaneMatter(net.neoforged.bus.api.IEventBus modBus) {
        modBus.addListener(this::registerCapabilities);
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.init();
        ModMenuTypes.MENUS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
    private void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, ModBlockEntityTypes.ARCANE_MACHINE.get(), (machine, side) -> machine.battery());
    }
}
