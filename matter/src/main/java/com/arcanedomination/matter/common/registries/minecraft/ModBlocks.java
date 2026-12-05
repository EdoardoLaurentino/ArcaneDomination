package com.arcanedomination.matter.common.registries.minecraft;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.core.common.magic.ArcaneSourceBlock;
import com.arcanedomination.core.common.magic.Discipline;
import com.arcanedomination.matter.common.blocks.ArcanePortalBlock;
import com.arcanedomination.matter.common.blocks.ArcaneMachineBlock;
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
    public static final RegistryEntry<Block> ARCANE_PORTAL = BLOCKS.register("arcane_portal", () -> new ArcanePortalBlock(properties("arcane_portal").strength(-1,3600000).noCollision().noOcclusion().lightLevel(state -> 9)));
    public static final RegistryEntry<Block> ARCANE_EXTRACTOR = BLOCKS.register("arcane_extractor", () -> new ArcaneMachineBlock(properties("arcane_extractor").strength(3), true));
    public static final RegistryEntry<Block> ARCANE_DUPLICATOR = BLOCKS.register("arcane_duplicator", () -> new ArcaneMachineBlock(properties("arcane_duplicator").strength(3), false));
    public static final RegistryEntry<Block> RITUAL_PILLAR = BLOCKS.register("ritual_pillar", () -> new com.arcanedomination.matter.common.blocks.RitualPillarBlock(properties("ritual_pillar").strength(3).lightLevel(state -> state.getValue(com.arcanedomination.matter.common.blocks.RitualPillarBlock.COLOR)>=5 ? 13 : 0)));
    public static final RegistryEntry<Block> GEM_DUPLICATOR = BLOCKS.register("gem_duplicator", () -> new ArcaneMachineBlock(properties("gem_duplicator").strength(3), ArcaneMachineBlock.Kind.GEM));
    public static final RegistryEntry<Block> FLUID_DUPLICATOR = BLOCKS.register("fluid_duplicator", () -> new ArcaneMachineBlock(properties("fluid_duplicator").strength(3), ArcaneMachineBlock.Kind.FLUID));
}
