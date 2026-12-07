package com.arcanedomination.rifts.common.recipe;

import com.mojang.serialization.JsonOps;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import java.util.*;

/** One immutable index per reload. No resource scans or JSON parsing during machine ticks. */
public final class NoeticRecipes extends SimplePreparableReloadListener<Map<Identifier,NoeticRecipe>> {
    private static final FileToIdConverter FILES=FileToIdConverter.json("noetic_crafting");
    private static volatile Map<Identifier,NoeticRecipe> index=Map.of();
    public static void register(AddServerReloadListenersEvent event){
        event.addListener(Identifier.fromNamespaceAndPath("arcane_rifts","noetic_crafting"),new NoeticRecipes());
    }
    public static Map<Identifier,NoeticRecipe> snapshot(){return index;}
    public static NoeticRecipe find(Identifier template){return index.get(template);}
    @Override protected Map<Identifier,NoeticRecipe> prepare(ResourceManager manager,ProfilerFiller profiler){
        return SimpleJsonResourceReloadListener.scanDirectory(manager,FILES,JsonOps.INSTANCE,NoeticRecipe.CODEC,new HashMap<>());
    }
    @Override protected void apply(Map<Identifier,NoeticRecipe> definitions,ResourceManager manager,ProfilerFiller profiler){
        var next=new HashMap<Identifier,NoeticRecipe>();
        var ordered=definitions.entrySet().stream().sorted(Comparator.<Map.Entry<Identifier,NoeticRecipe>>comparingInt(e->e.getValue().priority()).reversed().thenComparing(e->e.getKey().toString())).toList();
        for(var entry:ordered){
            var recipe=entry.getValue();
            if(!validItem(recipe.template().item())||recipe.outputs().stream().anyMatch(o->!validItem(o.id()))){
                LogUtils.getLogger().warn("Skipping Noetic recipe {}: missing or air item",entry.getKey());
                continue;
            }
            if(next.putIfAbsent(recipe.template().item(),recipe)!=null)
                LogUtils.getLogger().warn("Skipping lower-priority Noetic recipe {} for template {}",entry.getKey(),recipe.template().item());
        }
        index=Map.copyOf(next);
        LogUtils.getLogger().info("Loaded {} Noetic production recipes",index.size());
    }
    private static boolean validItem(Identifier id){
        return BuiltInRegistries.ITEM.containsKey(id)&&!id.equals(Identifier.withDefaultNamespace("air"));
    }
}
