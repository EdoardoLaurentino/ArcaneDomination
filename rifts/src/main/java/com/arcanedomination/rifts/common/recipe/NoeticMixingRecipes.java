package com.arcanedomination.rifts.common.recipe;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import java.util.*;

public final class NoeticMixingRecipes extends SimplePreparableReloadListener<Map<Identifier, NoeticMixingRecipe>> {
    private static final FileToIdConverter FILES = FileToIdConverter.json("noetic_mixing");
    private static volatile Map<Identifier, NoeticMixingRecipe> index = Map.of();
    public static void register(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath("arcane_rifts", "noetic_mixing"), new NoeticMixingRecipes());
    }
    public static Map<Identifier, NoeticMixingRecipe> snapshot() { return index; }
    public static NoeticMixingRecipe find(Identifier id) { return index.get(id); }
    @Override protected Map<Identifier, NoeticMixingRecipe> prepare(ResourceManager manager, ProfilerFiller profiler) {
        return SimpleJsonResourceReloadListener.scanDirectory(manager, FILES, JsonOps.INSTANCE, NoeticMixingRecipe.CODEC, new HashMap<>());
    }
    @Override protected void apply(Map<Identifier, NoeticMixingRecipe> definitions, ResourceManager manager, ProfilerFiller profiler) {
        var next = new HashMap<Identifier, NoeticMixingRecipe>();
        definitions.forEach((id, recipe) -> {
            boolean valid = recipe.itemsIn().stream().allMatch(NoeticMixingRecipes::validItem)
                && recipe.itemsOut().stream().allMatch(NoeticMixingRecipes::validItem)
                && recipe.fluidsIn().stream().allMatch(NoeticMixingRecipes::validFluid)
                && recipe.fluidsOut().stream().allMatch(NoeticMixingRecipes::validFluid);
            if (valid) next.put(id, recipe);
            else LogUtils.getLogger().warn("Skipping invalid Noetic mixer recipe {}", id);
        });
        index = Map.copyOf(next);
    }
    private static boolean validItem(NoeticMixingRecipe.Stack s) {
        return BuiltInRegistries.ITEM.containsKey(s.id()) && !s.id().equals(Identifier.withDefaultNamespace("air"));
    }
    private static boolean validFluid(NoeticMixingRecipe.Stack s) {
        return BuiltInRegistries.FLUID.containsKey(s.id()) && !s.id().equals(Identifier.withDefaultNamespace("empty"));
    }
}
