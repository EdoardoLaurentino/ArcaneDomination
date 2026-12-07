package com.arcanedomination.rifts.common.registries.minecraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    private static final String MOD_ID="arcane_rifts";
    private static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES,MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(BuiltInRegistries.FLUID,MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(MOD_ID);
    public static final DeferredHolder<FluidType,FluidType> NOETIC_TYPE=TYPES.register("noetic_fluid",()->new FluidType(FluidType.Properties.create()
        .density(1200).viscosity(1800).canConvertToSource(false).canHydrate(false).canExtinguish(false)));
    public static final DeferredHolder<Fluid,FlowingFluid> NOETIC_FLUID=FLUIDS.register("noetic_fluid",()->new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<Fluid,FlowingFluid> FLOWING_NOETIC_FLUID=FLUIDS.register("flowing_noetic_fluid",()->new BaseFlowingFluid.Flowing(properties()));
    public static final DeferredBlock<LiquidBlock> NOETIC_BLOCK=BLOCKS.registerBlock("noetic_fluid",p->new LiquidBlock(NOETIC_FLUID.value(),p.noCollision().strength(100F).noLootTable()));
    public static final DeferredItem<Item> NOETIC_BUCKET=ITEMS.registerItem("noetic_fluid_bucket",p->new BucketItem(NOETIC_FLUID.value(),p.craftRemainder(Items.BUCKET).stacksTo(1)));
    private static BaseFlowingFluid.Properties properties(){
        return new BaseFlowingFluid.Properties(NOETIC_TYPE,NOETIC_FLUID,FLOWING_NOETIC_FLUID).bucket(NOETIC_BUCKET).block(NOETIC_BLOCK).tickRate(15).slopeFindDistance(2).levelDecreasePerBlock(2);
    }
    public static void register(IEventBus bus){
        TYPES.register(bus); FLUIDS.register(bus); BLOCKS.register(bus); ITEMS.register(bus);
    }
    private ModFluids(){}
}
