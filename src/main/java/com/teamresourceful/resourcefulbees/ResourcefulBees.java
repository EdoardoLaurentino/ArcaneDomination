package com.teamresourceful.resourcefulbees;

import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.*;
import net.neoforged.fml.common.Mod;

@Mod(ModConstants.MOD_ID)
public final class ResourcefulBees {
    public ResourcefulBees() {
        ModBlocks.BLOCKS.init();
        ModItems.ITEMS.init();
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.init();
        ModMenuTypes.MENUS.init();
        ModCreativeTabs.CREATIVE_TABS.init();
    }
}
