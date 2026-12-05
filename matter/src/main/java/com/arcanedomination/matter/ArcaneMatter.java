package com.arcanedomination.matter;
import com.arcanedomination.matter.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_matter")
public final class ArcaneMatter {
    public ArcaneMatter(net.neoforged.bus.api.IEventBus modBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, com.arcanedomination.matter.config.MatterConfig.SPEC, "arcane-matter.toml");
        com.arcanedomination.matter.common.worldgen.MatterWorldgen.TYPES.register(modBus);
        modBus.addListener(this::registerCapabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.matter.common.ritual.ConfinementRitual::onTick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.matter.common.ritual.ConfinementRitual::onLogout);
        com.arcanedomination.core.common.codex.CodexRegistry.register("10_matter",ArcaneMatter.class,"/assets/arcane_matter/codex/matter.json",com.arcanedomination.matter.common.codex.MatterCodex::values);
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.init();
        ModMenuTypes.MENUS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
    private void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, ModBlockEntityTypes.ARCANE_MACHINE.get(), (machine, side) -> machine.energyInput());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, ModBlockEntityTypes.ARCANE_MACHINE.get(), (machine, side) -> machine.fluidPort());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, ModBlockEntityTypes.ARCANE_MACHINE.get(), (machine, side) -> machine.automationItems(side));
    }
}
