package com.arcanedomination.rifts;
import com.arcanedomination.rifts.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_rifts")
public final class ArcaneRifts {
    public ArcaneRifts(net.neoforged.fml.ModContainer container, net.neoforged.bus.api.IEventBus modBus) {
        ModFluids.register(modBus);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, com.arcanedomination.rifts.config.RiftsConfig.SPEC, "arcane-rifts.toml");
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.rifts.common.recipe.NoeticRecipes::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.rifts.common.recipe.NoeticMixingRecipes::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.rifts.common.construction.FacilityBlueprint::load);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.arcanedomination.rifts.common.construction.FacilityPlacementPreview::tick);
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModBlockEntityTypes.TYPES.init();
        ModMenuTypes.MENUS.init();
        modBus.addListener(this::registerCapabilities);
        ModCreativeTabs.CREATIVE_TABS.init();
    }
    private void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event){
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK,ModBlockEntityTypes.FACILITY_PORT.get(),(m,side)->m.itemCapability());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,ModBlockEntityTypes.FACILITY_PORT.get(),(m,side)->m.fluidCapability());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK,ModBlockEntityTypes.FACILITY_PORT.get(),(m,side)->m.energyCapability());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK,ModBlockEntityTypes.BASIC_MIXER.get(),(m,side)->m.automationItems(side));
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK,ModBlockEntityTypes.BASIC_MIXER.get(),(m,side)->m.automationFluids(side));
    }
}
