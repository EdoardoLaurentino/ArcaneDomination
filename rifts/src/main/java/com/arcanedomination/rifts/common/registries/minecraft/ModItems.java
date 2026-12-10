package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.rifts.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
public final class ModItems {
    private ModItems() {}
    public static final ResourcefulRegistry<Item> ITEMS = ResourcefulRegistries.createForItems(ModConstants.MOD_ID);
    private static Item.Properties properties(String id) { return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModConstants.MOD_ID,id))); }
    public static final RegistryEntry<Item> DIMENSIONAL_RIFT = ITEMS.register("dimensional_rift", () -> new BlockItem(ModBlocks.DIMENSIONAL_RIFT.get(), properties("dimensional_rift").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> ARCANE_ORB = ITEMS.register("arcane_orb", () -> new Item(properties("arcane_orb").durability(32)));
    public static final RegistryEntry<Item> PORT_ENERGY=ITEMS.register("port_energy",()->new BlockItem(ModBlocks.PORT_ENERGY.get(),properties("port_energy").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_AGRICULTURE=ITEMS.register("port_agriculture",()->new BlockItem(ModBlocks.PORT_AGRICULTURE.get(),properties("port_agriculture").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_WOODWORKING=ITEMS.register("port_woodworking",()->new BlockItem(ModBlocks.PORT_WOODWORKING.get(),properties("port_woodworking").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_ITEM_INPUT=ITEMS.register("port_item_input",()->new BlockItem(ModBlocks.PORT_ITEM_INPUT.get(),properties("port_item_input").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_ITEM_OUTPUT=ITEMS.register("port_item_output",()->new BlockItem(ModBlocks.PORT_ITEM_OUTPUT.get(),properties("port_item_output").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_FLUID_INPUT=ITEMS.register("port_fluid_input",()->new BlockItem(ModBlocks.PORT_FLUID_INPUT.get(),properties("port_fluid_input").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_FLUID_OUTPUT=ITEMS.register("port_fluid_output",()->new BlockItem(ModBlocks.PORT_FLUID_OUTPUT.get(),properties("port_fluid_output").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_NOETIC_INPUT=ITEMS.register("port_noetic_input",()->new BlockItem(ModBlocks.PORT_NOETIC_INPUT.get(),properties("port_noetic_input").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> PORT_ALCHEMY=ITEMS.register("port_alchemy",()->new BlockItem(ModBlocks.PORT_ALCHEMY.get(),properties("port_alchemy").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> FACILITY_BLUEPRINT=ITEMS.register("facility_blueprint",()->new com.arcanedomination.rifts.common.items.FacilityBlueprintItem(properties("facility_blueprint").stacksTo(1)));
    public static final RegistryEntry<Item> BASIC_MIXER = ITEMS.register("basic_mixer", () -> new BlockItem(ModBlocks.BASIC_MIXER.get(), properties("basic_mixer").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> NOETIC_PRESS = ITEMS.register("noetic_press", () -> new BlockItem(ModBlocks.NOETIC_PRESS.get(), properties("noetic_press").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> NOETIC_CRAFTER = ITEMS.register("noetic_crafter", () -> new BlockItem(ModBlocks.NOETIC_CRAFTER.get(), properties("noetic_crafter").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> KNOWLEDGE_LOG = ITEMS.register("knowledge_log", () -> new BlockItem(ModBlocks.KNOWLEDGE_LOG.get(), properties("knowledge_log").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> KNOWLEDGE_LEAVES = ITEMS.register("knowledge_leaves", () -> new BlockItem(ModBlocks.KNOWLEDGE_LEAVES.get(), properties("knowledge_leaves").useBlockDescriptionPrefix()));
    public static final RegistryEntry<Item> FRUIT_OF_KNOWLEDGE = ITEMS.register("fruit_of_knowledge", () -> new Item(properties("fruit_of_knowledge")));
    public static final RegistryEntry<Item> NOETIC_EXPANSION = ITEMS.register("noetic_expansion", () -> new Item(properties("noetic_expansion")));
}
