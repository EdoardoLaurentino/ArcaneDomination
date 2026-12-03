package com.arcanedomination.knowledge.common.registries.minecraft;
import com.arcanedomination.knowledge.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.magic.ArcaneSourceBlock;
import com.arcanedomination.core.common.magic.Discipline;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
public final class ModBlocks {
    private ModBlocks() {}
    public static final com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry<Block> BLOCKS = ResourcefulRegistries.createForBlocks(ModConstants.MOD_ID);
    private static BlockBehaviour.Properties properties(String id) {
        return BlockBehaviour.Properties.of().sound(SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, id)));
    }
    private static RegistryEntry<Block> source(String id, Discipline discipline) {
        return BLOCKS.register(id, () -> new ArcaneSourceBlock(properties(id).strength(-1.0F, 3600000.0F).lightLevel(state -> 7), discipline));
    }
    public static final RegistryEntry<Block> KNOWLEDGE_MONOLITH = source("knowledge_monolith", Discipline.KNOWLEDGE);
}
