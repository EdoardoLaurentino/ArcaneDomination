package com.arcanedomination.knowledge;
import com.arcanedomination.knowledge.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;
@Mod("arcane_knowledge")
public final class ArcaneKnowledge {
    public ArcaneKnowledge(net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, com.arcanedomination.knowledge.config.KnowledgeConfig.SPEC, "arcane-knowledge.toml");
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
}
