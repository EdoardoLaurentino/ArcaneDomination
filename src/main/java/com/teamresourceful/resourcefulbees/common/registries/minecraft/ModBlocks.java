package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.blocks.RuneAltarBlock;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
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
    public static final RegistryEntry<Block> RUNE_ALTAR = BLOCKS.register("rune_altar", () -> new RuneAltarBlock(
        BlockBehaviour.Properties.of().strength(2).sound(SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID,"rune_altar")))));
    private static RegistryEntry<Block> source(String id, com.teamresourceful.resourcefulbees.common.magic.Discipline discipline) {
        return BLOCKS.register(id, () -> new com.teamresourceful.resourcefulbees.common.magic.ArcaneSourceBlock(
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F)
                .sound(SoundType.STONE).lightLevel(state -> 7)
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID,id))), discipline));
    }
    public static final RegistryEntry<Block> IRON_CORE = source("iron_core", com.teamresourceful.resourcefulbees.common.magic.Discipline.MATTER);
    public static final RegistryEntry<Block> GOLD_CORE = source("gold_core", com.teamresourceful.resourcefulbees.common.magic.Discipline.MATTER);
    public static final RegistryEntry<Block> DIMENSIONAL_RIFT = source("dimensional_rift", com.teamresourceful.resourcefulbees.common.magic.Discipline.DIMENSIONAL);
    public static final RegistryEntry<Block> KNOWLEDGE_MONOLITH = source("knowledge_monolith", com.teamresourceful.resourcefulbees.common.magic.Discipline.KNOWLEDGE);
}
