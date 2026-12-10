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
    private final com.arcanedomination.rifts.common.construction.FacilityConstruction construction=new com.arcanedomination.rifts.common.construction.FacilityConstruction();
    public boolean beginConstruction(){boolean started=construction.begin(worldPosition);if(started)setChanged();return started;}
    public String constructionStatus(){return construction.status();}
    public int constructionPercent(){return construction.percent();}
    public boolean constructing(){return construction.active();}
    private static final int ALCHEMY_LANES=8;
    private final int[] brewProgress=new int[ALCHEMY_LANES], brewHash=new int[ALCHEMY_LANES];
    private final ItemStacksResourceHandler alchemy=new ItemStacksResourceHandler(16){
        @Override public boolean isValid(int i,ItemResource r){return !r.isEmpty()&&(i<ALCHEMY_LANES)==r.toStack(1).has(net.minecraft.core.component.DataComponents.POTION_CONTENTS);}
        @Override protected void onContentsChanged(int i,ItemStack previous){brewProgress[i%ALCHEMY_LANES]=0;brewHash[i%ALCHEMY_LANES]=0;setChanged();}
    };
    private final ResourceHandler<ItemResource> alchemyPort=itemPort(alchemy,true);
    private final ItemStacksResourceHandler recycleFilter=new ItemStacksResourceHandler(1){
        @Override public long getCapacityAsLong(int i,ItemResource r){return 1;}
        @Override protected void onContentsChanged(int i,ItemStack previous){setChanged();}
    };
    private boolean recycling;
    public ItemStacksResourceHandler alchemy(){return alchemy;}
    public ResourceHandler<ItemResource> alchemyInput(){return alchemyPort;}
    public ItemStacksResourceHandler recycleFilter(){return recycleFilter;}
    public boolean recycling(){return recycling;}
    public void toggleRecycling(){recycling=!recycling;setChanged();}
    public int brewPercent(int i){return (int)Math.min(100,100L*brewProgress[i]/RiftsConfig.ALCHEMY_TICKS.get());}
    public int energyCapacity(){return battery.getCapacityAsInt();}
    public int noeticCapacity(){return (int)noeticTank.getCapacityAsLong(0,noetic());}
    public int templateProgress(boolean wood,int i){
        var h=wood?woodworking:agriculture;
        var item=h.getResource(i);if(item.isEmpty())return 0;
        var recipe=NoeticRecipes.find(BuiltInRegistries.ITEM.getKey(item.toStack(1).getItem()));
        return recipe==null?0:(int)Math.min(100,100L*(wood?woodProgress[i]:farmProgress[i])/recipe.duration());
    }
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
    private boolean activeTemplate(int i){return i>=0&&i<LIMIT&&i/15<gridSize&&i%15<gridSize;}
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
                if(!activeTemplate(i)||r.isEmpty())return false;
                var recipe=NoeticRecipes.find(BuiltInRegistries.ITEM.getKey(r.toStack(1).getItem()));
                return recipe!=null&&discipline.equals(recipe.discipline());
            }
            @Override public long getCapacityAsLong(int i,ItemResource r){return activeTemplate(i)?1:0;}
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
        if(construction.active()){if(level instanceof net.minecraft.server.level.ServerLevel server)construction.tick(server,this);return;}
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
        if(level instanceof net.minecraft.server.level.ServerLevel server){
            for(int i=0;i<ALCHEMY_LANES;i++)brew(server,i,step);
        }
        if(recycling&&RiftsConfig.ENERGY_ENABLED.get()&&noeticAmount()<noeticCapacity()/2)recycle();
        if(noeticAmount()>0){
            int span=slots*2;
            for(int offset=0;offset<span;offset++){
                int k=(cursor+offset)%span, logical=k%slots, i=(logical/gridSize)*15+logical%gridSize;
                if(k<slots){if(farmActive.get(i))work(agriculture,i,farmProgress,farmHash,BOTANY,step);}
                else if(woodActive.get(i))work(woodworking,i,woodProgress,woodHash,WOOD,step);
                if(noeticAmount()==0)break;
            }
            cursor=(cursor+1)%span;
        }
    }
    private boolean insertProduct(ItemStack stack,TransactionContext tx){
        if(stack.isEmpty())return true;
        var r=ItemResource.of(stack);int n=stack.getCount();
        for(int i=0;i<outputSlots()&&n>0;i++)n-=product.insert(i,r,n,tx);
        return n==0;
    }
    private void brew(net.minecraft.server.level.ServerLevel server,int i,int step){
        var bottle=alchemy.getResource(i);var reagent=alchemy.getResource(i+ALCHEMY_LANES);
        if(bottle.isEmpty()||reagent.isEmpty())return;
        int cost=RiftsConfig.ALCHEMY_FLUID.get(), duration=RiftsConfig.ALCHEMY_TICKS.get();
        if(noeticAmount()<cost)return;
        var input=new net.minecraft.world.item.crafting.BrewingInput(bottle.toStack(1),reagent.toStack(1));
        var match=server.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.BREWING,input,server);
        if(match.isEmpty()){brewProgress[i]=0;brewHash[i]=0;return;}
        var output=match.get().value().assemble(input);
        if(output.isEmpty())return;
        int signature=Objects.hash(bottle,reagent,ItemStack.hashItemAndComponents(output),duration,cost);
        if(brewHash[i]!=signature){brewHash[i]=signature;brewProgress[i]=0;}
        int base=Math.min(step,Math.max(0,duration-brewProgress[i])),price=RiftsConfig.FE_PER_EXTRA_WORK.get();
        int extra=RiftsConfig.ENERGY_ENABLED.get()?Math.min(Math.max(0,duration-brewProgress[i]-base),Math.min(base*(RiftsConfig.MAX_SPEED.get()-1),battery.getAmountAsInt()/price)):0;
        int next=brewProgress[i]+base+extra;
        try(Transaction tx=Transaction.openRoot()){
            if(extra>0&&battery.extract(extra*price,tx)!=extra*price)return;
            if(next>=duration){
                var remainder=reagent.toStack(1).getCraftingRemainder();
                if(!insertProduct(output,tx)||(remainder!=null&&!insertProduct(remainder.create(),tx)))return;
                if(noeticTank.extract(0,noetic(),cost,tx)!=cost)return;
                if(alchemy.extract(i,bottle,1,tx)!=1||alchemy.extract(i+ALCHEMY_LANES,reagent,1,tx)!=1)return;
                next=0;
            }
            tx.commit();brewProgress[i]=next;setChanged();
        }
    }
    private void recycle(){
        var filter=recycleFilter.getResource(0);if(filter.isEmpty())return;
        // Only route resources with a dedicated, one-solid-input Noetic Fluid recipe.
        var id=BuiltInRegistries.ITEM.getKey(filter.toStack(1).getItem());
        var recipe=NoeticMixingRecipes.snapshot().values().stream().filter(r->r.itemsIn().size()==1&&r.itemsIn().getFirst().id().equals(id)&&r.fluidsIn().isEmpty()&&r.itemsOut().isEmpty()&&r.fluidsOut().size()==1&&r.fluidsOut().getFirst().id().equals(Identifier.fromNamespaceAndPath("arcane_rifts","noetic_fluid"))).findFirst().orElse(null);
        if(recipe==null)return;
        int need=recipe.itemsIn().getFirst().amount();
        for(int i=0;i<inputs().size();i++)if(!inputs().getResource(i).isEmpty())return;
        try(Transaction tx=Transaction.openRoot()){
            int remaining=need;
            for(int i=0;i<product.size()&&remaining>0;i++){
                var item=product.getResource(i);if(item.equals(filter))remaining-=product.extract(i,item,remaining,tx);
            }
            if(remaining!=0)return;
            for(int i=0;i<inputs().size()&&need>0;i++)need-=inputs().insert(i,filter,need,tx);
            if(need==0)tx.commit();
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
        super.saveAdditional(out);construction.save(out);out.putString("facility_id",facilityId);if(energyPortPosition!=null)out.store("energy_port",BlockPos.CODEC,energyPortPosition);out.putChild("agriculture",agriculture);out.putChild("woodworking",woodworking);out.putChild("products",product);out.putChild("noetic_tank",noeticTank);out.putChild("facility_energy",battery);out.putInt("grid_size",gridSize);out.putChild("alchemy",alchemy);out.putChild("recycle_filter",recycleFilter);out.putBoolean("recycling",recycling);out.store("brew_progress",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(brewProgress));out.store("brew_hash",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(brewHash));
        out.store("farm_progress",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(farmProgress));
        out.store("wood_progress",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(woodProgress));
        out.store("farm_hash",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(farmHash));
        out.store("wood_hash",com.mojang.serialization.Codec.INT_STREAM,java.util.Arrays.stream(woodHash));
    }
    private static void restore(ValueInput in,String key,int[] dst){var data=in.read(key,com.mojang.serialization.Codec.INT_STREAM).map(java.util.stream.IntStream::toArray).orElse(new int[0]);System.arraycopy(data,0,dst,0,Math.min(data.length,dst.length));}
    @Override protected void loadAdditional(ValueInput in){
        super.loadAdditional(in);construction.load(in);facilityId=in.getStringOr("facility_id",facilityId);energyPortPosition=in.read("energy_port",BlockPos.CODEC).orElse(null);gridSize=Math.max(1,Math.min(RiftsConfig.GRID_LIMIT,in.getIntOr("grid_size",3)));
        in.readChild("agriculture",agriculture);in.readChild("woodworking",woodworking);in.readChild("products",product);in.readChild("noetic_tank",noeticTank);in.readChild("facility_energy",battery);
        in.readChild("alchemy",alchemy);in.readChild("recycle_filter",recycleFilter);recycling=in.getBooleanOr("recycling",false);restore(in,"brew_progress",brewProgress);restore(in,"brew_hash",brewHash);
        restore(in,"farm_progress",farmProgress);restore(in,"wood_progress",woodProgress);restore(in,"farm_hash",farmHash);restore(in,"wood_hash",woodHash);
        farmActive.clear();woodActive.clear();for(int i=0;i<LIMIT;i++){farmActive.set(i,!agriculture.getResource(i).isEmpty());woodActive.set(i,!woodworking.getResource(i).isEmpty());}
    }
    @Override public void preRemoveSideEffects(BlockPos pos,BlockState state){
        super.preRemoveSideEffects(pos,state);if(level!=null&&!level.isClientSide()){Containers.dropContents(level,pos,agriculture.copyToList());Containers.dropContents(level,pos,woodworking.copyToList());Containers.dropContents(level,pos,product.copyToList());Containers.dropContents(level,pos,alchemy.copyToList());Containers.dropContents(level,pos,recycleFilter.copyToList());}
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,net.minecraft.world.entity.player.Player player){return new com.arcanedomination.rifts.common.menus.FacilityMenu(id,inv,this);}
    @Override public Component getDisplayName(){return Component.translatable("block.arcane_rifts.noetic_crafter");}
}
