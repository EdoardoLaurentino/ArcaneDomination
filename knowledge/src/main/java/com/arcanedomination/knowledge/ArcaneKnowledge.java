package com.arcanedomination.knowledge;
import com.arcanedomination.knowledge.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_knowledge")
public final class ArcaneKnowledge {
    public ArcaneKnowledge() {
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
}
