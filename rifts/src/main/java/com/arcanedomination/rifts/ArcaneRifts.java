package com.arcanedomination.rifts;
import com.arcanedomination.rifts.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_rifts")
public final class ArcaneRifts {
    public ArcaneRifts() {
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
}
