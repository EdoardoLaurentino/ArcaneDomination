package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.rifts.common.lib.constants.ModConstants;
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
    public static final RegistryEntry<Block> DIMENSIONAL_RIFT = source("dimensional_rift", Discipline.DIMENSIONAL);
    public static final RegistryEntry<Block> PORT_ENERGY=BLOCKS.register("port_energy",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_energy").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.ENERGY));
    public static final RegistryEntry<Block> PORT_AGRICULTURE=BLOCKS.register("port_agriculture",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_agriculture").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.AGRICULTURE));
    public static final RegistryEntry<Block> PORT_WOODWORKING=BLOCKS.register("port_woodworking",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_woodworking").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.WOODWORKING));
    public static final RegistryEntry<Block> PORT_ITEM_INPUT=BLOCKS.register("port_item_input",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_item_input").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.ITEM_INPUT));
    public static final RegistryEntry<Block> PORT_ITEM_OUTPUT=BLOCKS.register("port_item_output",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_item_output").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.ITEM_OUTPUT));
    public static final RegistryEntry<Block> PORT_FLUID_INPUT=BLOCKS.register("port_fluid_input",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_fluid_input").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.FLUID_INPUT));
    public static final RegistryEntry<Block> PORT_FLUID_OUTPUT=BLOCKS.register("port_fluid_output",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_fluid_output").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.FLUID_OUTPUT));
    public static final RegistryEntry<Block> PORT_NOETIC_INPUT=BLOCKS.register("port_noetic_input",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_noetic_input").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.NOETIC_INPUT));
    public static final RegistryEntry<Block> PORT_ALCHEMY=BLOCKS.register("port_alchemy",()->new com.arcanedomination.rifts.common.blocks.FacilityPortBlock(properties("port_alchemy").strength(3F),com.arcanedomination.rifts.common.blocks.FacilityPortBlock.Role.ALCHEMY));
    // Placeable prototypes; gameplay and final models are intentionally deferred.
    public static final RegistryEntry<Block> BASIC_MIXER = BLOCKS.register("basic_mixer", () -> new com.arcanedomination.rifts.common.blocks.BasicMixerBlock(properties("basic_mixer").strength(3.0F)));
    public static final RegistryEntry<Block> NOETIC_PRESS = BLOCKS.register("noetic_press", () -> new Block(properties("noetic_press").strength(3.0F)));
    public static final RegistryEntry<Block> NOETIC_CRAFTER = BLOCKS.register("noetic_crafter", () -> new com.arcanedomination.rifts.common.blocks.NoeticFacilityBlock(properties("noetic_crafter").strength(3.0F)));
    public static final RegistryEntry<Block> KNOWLEDGE_LOG = BLOCKS.register("knowledge_log", () -> new Block(properties("knowledge_log").sound(SoundType.WOOD).strength(2.0F)));
    public static final RegistryEntry<Block> KNOWLEDGE_LEAVES = BLOCKS.register("knowledge_leaves", () -> new Block(properties("knowledge_leaves").sound(SoundType.GRASS).strength(0.2F)));
}
