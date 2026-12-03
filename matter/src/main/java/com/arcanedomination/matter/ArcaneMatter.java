package com.arcanedomination.matter;
import com.arcanedomination.matter.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_matter")
public final class ArcaneMatter {
    public ArcaneMatter() {
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.init();
        ModMenuTypes.MENUS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
}
