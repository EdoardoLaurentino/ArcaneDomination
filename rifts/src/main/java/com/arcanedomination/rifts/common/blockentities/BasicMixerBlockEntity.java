package com.arcanedomination.rifts.common.blockentities;

import com.arcanedomination.core.common.blockentities.base.ContentContainerBlock;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.rifts.common.menus.BasicMixerMenu;
import com.arcanedomination.rifts.common.mixing.MixingEngine;
import com.arcanedomination.rifts.common.recipe.NoeticMixingRecipe;
import com.arcanedomination.rifts.common.recipe.NoeticMixingRecipes;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlockEntityTypes;
import com.arcanedomination.rifts.config.RiftsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import java.util.*;

public class BasicMixerBlockEntity extends BlockEntity implements ContentContainerBlock<PositionContent> {
    public static final int SLOTS=16, TANKS=6, TANK_CAPACITY=8000;
    private boolean dirty=true;
    private final ItemStacksResourceHandler inputs=items(), outputs=items();
    protected final FluidStacksResourceHandler fluidInputs=fluids(), fluidOutputs=fluids();
    private final ResourceHandler<ItemResource> itemInPort=itemPort(inputs,true), itemOutPort=itemPort(outputs,false);
    private final ResourceHandler<FluidResource> fluidInPort=fluidPort(fluidInputs,true), fluidOutPort=fluidPort(fluidOutputs,false);
    private Map<Identifier,NoeticMixingRecipe> cachedIndex;
    private Identifier activeId;
    private NoeticMixingRecipe active;
    private int progress, savedRecipeHash, savedDuration;
    private boolean ready;
    public BasicMixerBlockEntity(BlockPos pos,BlockState state){this(ModBlockEntityTypes.BASIC_MIXER.get(),pos,state);}
    protected BasicMixerBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,BlockPos pos,BlockState state){super(type,pos,state);}
    private ItemStacksResourceHandler items(){
        return new ItemStacksResourceHandler(SLOTS){
            @Override protected void onContentsChanged(int index,ItemStack previous){dirty=true;setChanged();}
        };
    }
    private FluidStacksResourceHandler fluids(){
        return new FluidStacksResourceHandler(TANKS,TANK_CAPACITY){
            @Override protected void onContentsChanged(int index,FluidStack previous){dirty=true;setChanged();}
        };
    }
    public ItemStacksResourceHandler inputs(){return inputs;}
    public ItemStacksResourceHandler outputs(){return outputs;}
    public ResourceHandler<ItemResource> automationItems(Direction side){return side==Direction.DOWN?itemOutPort:itemInPort;}
    public ResourceHandler<FluidResource> automationFluids(Direction side){return side==Direction.DOWN?fluidOutPort:fluidInPort;}
    public int progressPercent(){return savedDuration<=0?0:(int)Math.min(100,100L*progress/savedDuration);}
    public int inputFluid(){return amount(fluidInputs);}
    public int outputFluid(){return amount(fluidOutputs);}
    private int amount(FluidStacksResourceHandler h){int n=0;for(int i=0;i<h.size();i++)n+=h.getAmountAsInt(i);return n;}
    protected int duration(NoeticMixingRecipe recipe){return recipe.duration()*RiftsConfig.BASIC_MIXER_TIME_MULTIPLIER.get();}
    protected net.neoforged.neoforge.transfer.energy.EnergyHandler mixingEnergy(){return null;}
    protected int fePerWorkTick(){return 0;}
    public ItemStack exchangeBucket(ItemStack held){
        if(held.is(net.minecraft.world.item.Items.BUCKET)){
            for(int i=0;i<fluidOutputs.size();i++){
                var r=fluidOutputs.getResource(i);
                if(r.isEmpty()||fluidOutputs.getAmountAsInt(i)<1000)continue;
                var bucket=r.toStack(1).getFluid().getBucket();
                if(bucket==net.minecraft.world.item.Items.AIR)continue;
                try(var tx=net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()){
                    if(fluidOutputs.extract(i,r,1000,tx)!=1000)continue;
                    tx.commit();return new ItemStack(bucket);
                }
            }
        }else if(held.getItem() instanceof net.minecraft.world.item.BucketItem b && !(held.getItem() instanceof net.minecraft.world.item.MobBucketItem)){
            var fluid=b.getContent();
            if(fluid==net.minecraft.world.level.material.Fluids.EMPTY)return ItemStack.EMPTY;
            var r=FluidResource.of(new FluidStack(fluid,1000));
            try(var tx=net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()){
                int remaining=1000;
                for(int i=0;i<fluidInputs.size()&&remaining>0;i++)remaining-=fluidInputs.insert(i,r,remaining,tx);
                if(remaining==0){tx.commit();return new ItemStack(net.minecraft.world.item.Items.BUCKET);}
            }
        }
        return ItemStack.EMPTY;
    }
    private boolean fits(NoeticMixingRecipe r){return MixingEngine.canProcess(r,inputs,fluidInputs,outputs,fluidOutputs);}
    public void tick(){
        if(level==null||level.isClientSide()||!RiftsConfig.ENABLED.get())return;
        var index=NoeticMixingRecipes.snapshot();
        if(index!=cachedIndex){cachedIndex=index;dirty=true;active=activeId==null?null:index.get(activeId);}
        if(active!=null&&(savedRecipeHash!=active.hashCode()||savedDuration!=duration(active))){progress=0;savedRecipeHash=active.hashCode();savedDuration=duration(active);dirty=true;setChanged();}
        if(dirty){
            dirty=false;
            if(active!=null&&fits(active)){ready=true;}
            else {
                var oldId=activeId;
                var selected=index.entrySet().stream().filter(e->fits(e.getValue()))
                    .sorted(Comparator.<Map.Entry<Identifier,NoeticMixingRecipe>>comparingInt(e->e.getValue().itemsIn().size()+e.getValue().fluidsIn().size()).reversed().thenComparing(e->e.getKey().toString())).findFirst().orElse(null);
                if(selected!=null){
                    activeId=selected.getKey();active=selected.getValue();
                    if(!Objects.equals(oldId,activeId)||savedRecipeHash!=active.hashCode()||savedDuration!=duration(active))progress=0;
                    savedRecipeHash=active.hashCode();savedDuration=duration(active);ready=true;
                }else{ready=false;}
            }
        }
        if(!ready||active==null)return;
        int fe=fePerWorkTick();
        var energy=mixingEnergy();
        if(fe>0&&(energy==null||energy.getAmountAsInt()<fe))return;
        if(progress+1<savedDuration){
            if(fe>0)try(var tx=net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()){
                if(energy.extract(fe,tx)!=fe)return;tx.commit();
            }
            progress++;setChanged();return;
        }
        if(MixingEngine.finish(active,inputs,fluidInputs,outputs,fluidOutputs,energy,fe)){progress=0;dirty=true;setChanged();}
        else {dirty=true;ready=false;}
    }
    @Override protected void saveAdditional(ValueOutput out){
        super.saveAdditional(out);out.putChild("inputs",inputs);out.putChild("outputs",outputs);out.putChild("fluid_inputs",fluidInputs);out.putChild("fluid_outputs",fluidOutputs);
        out.putInt("progress",progress);out.putInt("recipe_hash",savedRecipeHash);out.putInt("duration",savedDuration);
        if(activeId!=null)out.store("recipe",Identifier.CODEC,activeId);
    }
    @Override protected void loadAdditional(ValueInput in){
        super.loadAdditional(in);in.readChild("inputs",inputs);in.readChild("outputs",outputs);in.readChild("fluid_inputs",fluidInputs);in.readChild("fluid_outputs",fluidOutputs);
        activeId=in.read("recipe",Identifier.CODEC).orElse(null);savedRecipeHash=in.getIntOr("recipe_hash",0);savedDuration=in.getIntOr("duration",0);progress=Math.max(0,Math.min(savedDuration-1,in.getIntOr("progress",0)));active=null;cachedIndex=null;dirty=true;ready=false;
    }
    @Override public void preRemoveSideEffects(BlockPos pos,BlockState state){
        if(level!=null&&!level.isClientSide()){Containers.dropContents(level,pos,inputs.copyToList());Containers.dropContents(level,pos,outputs.copyToList());}
    }
    @Override public Component getDisplayName(){return Component.translatable("block.arcane_rifts.basic_mixer");}
    @Override public PositionContent createContent(ServerPlayer player){return new PositionContent(getBlockPos());}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new BasicMixerMenu(id,inv,this);}
    protected static ResourceHandler<ItemResource> itemPort(ResourceHandler<ItemResource> h,boolean input){
        return new ResourceHandler<>(){
            public int size(){return h.size();}
            public ItemResource getResource(int i){return h.getResource(i);}
            public long getAmountAsLong(int i){return h.getAmountAsLong(i);}
            public long getCapacityAsLong(int i,ItemResource r){return h.getCapacityAsLong(i,r);}
            public boolean isValid(int i,ItemResource r){return input&&h.isValid(i,r);}
            public int insert(int i,ItemResource r,int n,TransactionContext tx){return input?h.insert(i,r,n,tx):0;}
            public int extract(int i,ItemResource r,int n,TransactionContext tx){return input?0:h.extract(i,r,n,tx);}
        };
    }
private static ResourceHandler<FluidResource> fluidPort(ResourceHandler<FluidResource> h,boolean input){
        return new ResourceHandler<>(){
            public int size(){return h.size();}
            public FluidResource getResource(int i){return h.getResource(i);}
            public long getAmountAsLong(int i){return h.getAmountAsLong(i);}
            public long getCapacityAsLong(int i,FluidResource r){return h.getCapacityAsLong(i,r);}
            public boolean isValid(int i,FluidResource r){return input&&h.isValid(i,r);}
            public int insert(int i,FluidResource r,int n,TransactionContext tx){return input?h.insert(i,r,n,tx):0;}
            public int extract(int i,FluidResource r,int n,TransactionContext tx){return input?0:h.extract(i,r,n,tx);}
        };
    }
}
