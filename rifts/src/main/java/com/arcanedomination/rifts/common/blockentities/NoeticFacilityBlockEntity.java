package com.arcanedomination.rifts.common.blockentities;

import com.arcanedomination.rifts.common.recipe.*;
import com.arcanedomination.rifts.common.registries.minecraft.*;
import com.arcanedomination.rifts.config.RiftsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.*;
import net.neoforged.neoforge.transfer.fluid.*;
import net.neoforged.neoforge.transfer.item.*;
import net.neoforged.neoforge.transfer.transaction.*;
import java.util.*;

public final class NoeticFacilityBlockEntity extends BasicMixerBlockEntity {
    private static final int LIMIT=RiftsConfig.GRID_LIMIT*RiftsConfig.GRID_LIMIT;
    private static final Identifier BOTANY=Identifier.fromNamespaceAndPath("arcane_rifts","botany"), WOOD=Identifier.fromNamespaceAndPath("arcane_rifts","dendrology");
    private final int[] farmProgress=new int[LIMIT], woodProgress=new int[LIMIT], farmHash=new int[LIMIT], woodHash=new int[LIMIT];
    private final BitSet farmActive=new BitSet(LIMIT), woodActive=new BitSet(LIMIT);
    private int gridSize=RiftsConfig.SPEC.isLoaded()?RiftsConfig.initialGrid():3;
    private int cursor;
    private String facilityId=UUID.randomUUID().toString();
    private BlockPos energyPortPosition;
    public String facilityId(){return facilityId;}
    public void setEnergyPort(BlockPos pos){energyPortPosition=pos.immutable();setChanged();}
    public boolean isEnergyPort(BlockPos pos){return pos.equals(energyPortPosition);}
    private final ResourceHandler<ItemResource> combinedOutput=new ResourceHandler<>(){
        private ResourceHandler<ItemResource> handler(int i){return i<product.size()?productPort:mixerOutput();}
        private int index(int i){return i<product.size()?i:i-product.size();}
        public int size(){return product.size()+mixerOutput().size();}
        public ItemResource getResource(int i){return handler(i).getResource(index(i));}
        public long getAmountAsLong(int i){return handler(i).getAmountAsLong(index(i));}
        public long getCapacityAsLong(int i,ItemResource r){return 0;}
        public boolean isValid(int i,ItemResource r){return false;}
        public int insert(int i,ItemResource r,int n,TransactionContext tx){return 0;}
        public int extract(int i,ItemResource r,int n,TransactionContext tx){return handler(i).extract(index(i),r,n,tx);}
    };
    public ResourceHandler<ItemResource> allItemOutputs(){return combinedOutput;}
    private final ItemStacksResourceHandler agriculture=templates(BOTANY,farmProgress,farmHash,farmActive);
    private final ItemStacksResourceHandler woodworking=templates(WOOD,woodProgress,woodHash,woodActive);
    private final ItemStacksResourceHandler product=new ItemStacksResourceHandler(108){
        @Override public int insert(int i,ItemResource r,int n,TransactionContext tx){return i<outputSlots()?super.insert(i,r,n,tx):0;}
        @Override protected void onContentsChanged(int i,ItemStack previous){setChanged();}
    };
    private final SimpleEnergyHandler battery=new SimpleEnergyHandler(RiftsConfig.SPEC.isLoaded()?RiftsConfig.ENERGY_CAPACITY.get():100000){
        @Override protected void onEnergyChanged(int previous){super.onEnergyChanged(previous);setChanged();}
    };
    private final EnergyHandler energyInput=new LimitingEnergyHandler(battery,RiftsConfig.SPEC.isLoaded()?RiftsConfig.MAX_RECEIVE.get():1000,0);
    private final FluidStacksResourceHandler noeticTank=new FluidStacksResourceHandler(1,RiftsConfig.SPEC.isLoaded()?RiftsConfig.FLUID_CAPACITY.get():64000){
        @Override public boolean isValid(int i,FluidResource r){return isNoetic(r);}
        @Override public int insert(int i,FluidResource r,int n,TransactionContext tx){return isNoetic(r)?super.insert(i,r,n,tx):0;}
        @Override protected void onContentsChanged(int i,FluidStack previous){setChanged();}
    };
    private final ResourceHandler<FluidResource> tankPort=new ResourceHandler<>(){
        public int size(){return 1;}
        public FluidResource getResource(int i){return noeticTank.getResource(i);}
        public long getAmountAsLong(int i){return noeticTank.getAmountAsLong(i);}
        public long getCapacityAsLong(int i,FluidResource r){return noeticTank.getCapacityAsLong(i,r);}
        public boolean isValid(int i,FluidResource r){return isNoetic(r);}
        public int insert(int i,FluidResource r,int n,TransactionContext tx){return noeticTank.insert(i,r,n,tx);}
        public int extract(int i,FluidResource r,int n,TransactionContext tx){return 0;}
    };
    private final ResourceHandler<ItemResource> farmPort=itemPort(agriculture,true), woodPort=itemPort(woodworking,true), productPort=itemPort(product,false);
    public NoeticFacilityBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntityTypes.NOETIC_FACILITY.get(),pos,state);}
    public int activeSlots(){return gridSize*gridSize;}
    public int outputSlots(){return RiftsConfig.SPEC.isLoaded()?RiftsConfig.OUTPUT_SLOTS.get():27;}
    public ItemStacksResourceHandler agriculture(){return agriculture;}
    public ItemStacksResourceHandler woodworking(){return woodworking;}
    public ItemStacksResourceHandler products(){return product;}
    public int gridSize(){return gridSize;}
    public boolean expand(){int next=RiftsConfig.expand(gridSize);if(next==gridSize)return false;gridSize=next;setChanged();return true;}
    public int noeticAmount(){return noeticTank.getAmountAsInt(0);}
    public int energyAmount(){return battery.getAmountAsInt();}
    private static boolean isNoetic(FluidResource r){return !r.isEmpty()&&r.toStack(1).getFluid()==ModFluids.NOETIC_FLUID.get();}
    private static FluidResource noetic(){return FluidResource.of(new FluidStack(ModFluids.NOETIC_FLUID.get(),1));}
    private ItemStacksResourceHandler templates(Identifier discipline,int[] progress,int[] hash,BitSet active){
        return new ItemStacksResourceHandler(LIMIT){
            @Override public boolean isValid(int i,ItemResource r){
                if(i>=activeSlots()||r.isEmpty())return false;
                var recipe=NoeticRecipes.find(BuiltInRegistries.ITEM.getKey(r.toStack(1).getItem()));
                return recipe!=null&&discipline.equals(recipe.discipline());
            }
            @Override public long getCapacityAsLong(int i,ItemResource r){return i<activeSlots()?1:0;}
            @Override protected void onContentsChanged(int i,ItemStack previous){
                progress[i]=0;hash[i]=0;active.set(i,!getResource(i).isEmpty());setChanged();
            }
        };
    }
    public ResourceHandler<ItemResource> farmInput(){return farmPort;}
    public ResourceHandler<ItemResource> woodInput(){return woodPort;}
    public ResourceHandler<ItemResource> productOutput(){return productPort;}
    public ResourceHandler<ItemResource> mixerInput(){return super.automationItems(Direction.UP);}
    public ResourceHandler<ItemResource> mixerOutput(){return super.automationItems(Direction.DOWN);}
    public ResourceHandler<FluidResource> mixerFluidInput(){return super.automationFluids(Direction.UP);}
    public ResourceHandler<FluidResource> mixerFluidOutput(){return super.automationFluids(Direction.DOWN);}
    public ResourceHandler<FluidResource> noeticInput(){return tankPort;}
    public EnergyHandler energyInput(){return RiftsConfig.SPEC.isLoaded()&&RiftsConfig.ENERGY_ENABLED.get()?energyInput:null;}
    @Override public ResourceHandler<ItemResource> automationItems(Direction side){
        if(side==null)return null;
        return switch(side){case NORTH->woodInput();case SOUTH->farmInput();case WEST->mixerInput();case EAST->mixerOutput();case DOWN->productOutput();default->null;};
    }
    @Override public ResourceHandler<FluidResource> automationFluids(Direction side){
        if(side==null)return null;
        return switch(side){case UP->noeticInput();case WEST->mixerFluidInput();case EAST->mixerFluidOutput();default->null;};
    }
    @Override protected int duration(NoeticMixingRecipe r){return r.duration();}
    @Override protected EnergyHandler mixingEnergy(){return battery;}
    @Override protected int fePerWorkTick(){return RiftsConfig.FACILITY_MIXER_FE_PER_TICK.get();}
    @Override public ItemStack exchangeBucket(ItemStack held){
        if(held.is(ModFluids.NOETIC_BUCKET.get())){
            try(Transaction tx=Transaction.openRoot()){
                if(noeticTank.insert(0,noetic(),1000,tx)!=1000)return ItemStack.EMPTY;
                tx.commit();return new ItemStack(Items.BUCKET);
            }
        }
        return super.exchangeBucket(held);
    }
    @Override public void tick(){
        if(level==null||level.isClientSide()||!RiftsConfig.ENABLED.get())return;
        if(RiftsConfig.ENERGY_ENABLED.get())super.tick();
        if(level.getGameTime()%RiftsConfig.PROCESS_INTERVAL.get()!=0)return;
        for(int i=0;i<fluidOutputs.size();i++){
            var r=fluidOutputs.getResource(i);if(!isNoetic(r))continue;
            try(Transaction tx=Transaction.openRoot()){
                int n=noeticTank.insert(0,r,fluidOutputs.getAmountAsInt(i),tx);
                if(n>0&&fluidOutputs.extract(i,r,n,tx)==n)tx.commit();
            }
        }
        int slots=activeSlots(), step=RiftsConfig.PROCESS_INTERVAL.get();
        if(noeticAmount()>0){
            int span=slots*2;
            for(int offset=0;offset<span;offset++){
                int k=(cursor+offset)%span, i=k%slots;
                if(k<slots){if(farmActive.get(i))work(agriculture,i,farmProgress,farmHash,BOTANY,step);}
                else if(woodActive.get(i))work(woodworking,i,woodProgress,woodHash,WOOD,step);
                if(noeticAmount()==0)break;
            }
            cursor=(cursor+1)%span;
        }
    }
    private void work(ItemStacksResourceHandler templates,int i,int[] progress,int[] hash,Identifier discipline,int step){
        var r=templates.getResource(i);if(r.isEmpty())return;
        var recipe=NoeticRecipes.find(BuiltInRegistries.ITEM.getKey(r.toStack(1).getItem()));
        if(recipe==null||!discipline.equals(recipe.discipline()))return;
        if(hash[i]!=recipe.hashCode()){progress[i]=0;hash[i]=recipe.hashCode();setChanged();}
        if(noeticAmount()<recipe.fluidCost())return;
        int base=Math.min(step,Math.max(0,recipe.duration()-progress[i]));
        int extra=0, price=RiftsConfig.FE_PER_EXTRA_WORK.get();
        if(RiftsConfig.ENERGY_ENABLED.get())extra=Math.min(Math.max(0,recipe.duration()-progress[i]-base),Math.min(base*(RiftsConfig.MAX_SPEED.get()-1),battery.getAmountAsInt()/price));
        int next=progress[i]+base+extra;
        try(Transaction tx=Transaction.openRoot()){
            if(extra>0&&battery.extract(extra*price,tx)!=extra*price)return;
            if(next>=recipe.duration()){
                if(noeticTank.extract(0,noetic(),recipe.fluidCost(),tx)!=recipe.fluidCost())return;
                for(var o:recipe.outputs()){
                    var out=ItemResource.of(new ItemStack(BuiltInRegistries.ITEM.getValue(o.id())));
                    int n=o.count();
                    for(int j=0;j<outputSlots()&&n>0;j++)n-=product.insert(j,out,n,tx);
                    if(n!=0)return;
                }
                next=0;
            }
            tx.commit();progress[i]=next;setChanged();
        }
    }
    @Override protected void saveAdditional(ValueOutput out){
        super.saveAdditional(out);out.putString("facility_id",facilityId);if(energyPortPosition!=null)out.store("energy_port",BlockPos.CODEC,energyPortPosition);out.putChild("agriculture",agriculture);out.putChild("woodworking",woodworking);out.putChild("products",product);out.putChild("noetic_tank",noeticTank);out.putChild("facility_energy",battery);out.putInt("grid_size",gridSize);
        out.store("farm_progress",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(farmProgress));
        out.store("wood_progress",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(woodProgress));
        out.store("farm_hash",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(farmHash));
        out.store("wood_hash",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(woodHash));
    }
    private static void restore(ValueInput in,String key,int[] dst){var data=in.read(key,com.mojang.serialization.Codec.INT_STREAM).map(java.util.stream.IntStream::toArray).orElse(new int[0]);System.arraycopy(data,0,dst,0,Math.min(data.length,dst.length));}
    @Override protected void loadAdditional(ValueInput in){
        super.loadAdditional(in);facilityId=in.getStringOr("facility_id",facilityId);energyPortPosition=in.read("energy_port",BlockPos.CODEC).orElse(null);gridSize=Math.max(1,Math.min(RiftsConfig.GRID_LIMIT,in.getIntOr("grid_size",3)));
        in.readChild("agriculture",agriculture);in.readChild("woodworking",woodworking);in.readChild("products",product);in.readChild("noetic_tank",noeticTank);in.readChild("facility_energy",battery);
        restore(in,"farm_progress",farmProgress);restore(in,"wood_progress",woodProgress);restore(in,"farm_hash",farmHash);restore(in,"wood_hash",woodHash);
        farmActive.clear();woodActive.clear();for(int i=0;i<LIMIT;i++){farmActive.set(i,!agriculture.getResource(i).isEmpty());woodActive.set(i,!woodworking.getResource(i).isEmpty());}
    }
    @Override public void preRemoveSideEffects(BlockPos pos,BlockState state){
        super.preRemoveSideEffects(pos,state);if(level!=null&&!level.isClientSide()){Containers.dropContents(level,pos,agriculture.copyToList());Containers.dropContents(level,pos,woodworking.copyToList());Containers.dropContents(level,pos,product.copyToList());}
    }
    @Override public Component getDisplayName(){return Component.translatable("block.arcane_rifts.noetic_crafter");}
}
