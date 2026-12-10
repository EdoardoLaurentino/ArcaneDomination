package com.arcanedomination.rifts.common.blockentities;

import com.arcanedomination.rifts.common.blocks.FacilityPortBlock;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/** Ports have no inventory and no ticker. Cached capability objects resolve the controller at use time. */
public final class FacilityPortBlockEntity extends BlockEntity {
    private static final int MAX_RANGE=256;
    private record Selection(Level level,BlockPos pos,String id){}
    private static final WeakHashMap<Player,Selection> SELECTED=new WeakHashMap<>();
    private BlockPos target;
    private String targetId="";
    public FacilityPortBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntityTypes.FACILITY_PORT.get(),pos,state);}
    private FacilityPortBlock.Role role(){return ((FacilityPortBlock)getBlockState().getBlock()).role();}
    public static void select(Player player,NoeticFacilityBlockEntity controller){
        SELECTED.put(player,new Selection(player.level(),controller.getBlockPos(),controller.facilityId()));
        player.sendOverlayMessage(Component.literal("Noetic controller selected. Sneak-right-click an external port."));
    }
    public void linkSelected(Player player){
        var s=SELECTED.get(player);
        if(s==null||s.level()!=level||!withinRange(s.pos())||!level.hasChunkAt(s.pos())||
            !(level.getBlockEntity(s.pos()) instanceof NoeticFacilityBlockEntity c)||!s.id().equals(c.facilityId())){
            player.sendOverlayMessage(Component.literal("Select a loaded Noetic controller within 256 blocks first."));return;
        }
        target=s.pos().immutable();targetId=s.id();
        if(role()==FacilityPortBlock.Role.ENERGY)c.setEnergyPort(worldPosition);
        setChanged();player.sendOverlayMessage(Component.literal("Noetic port linked."));
    }
    public boolean connectedTo(NoeticFacilityBlockEntity c){return target!=null&&target.equals(c.getBlockPos())&&targetId.equals(c.facilityId());}
    public void linkGenerated(NoeticFacilityBlockEntity c){
        if(c.getLevel()!=level||!withinRange(c.getBlockPos()))return;
        target=c.getBlockPos().immutable();targetId=c.facilityId();
        if(role()==FacilityPortBlock.Role.ENERGY)c.setEnergyPort(worldPosition);
        setChanged();
    }
    private boolean withinRange(BlockPos p){
        return Math.abs((long)p.getX()-worldPosition.getX())<=MAX_RANGE&&Math.abs((long)p.getY()-worldPosition.getY())<=MAX_RANGE&&Math.abs((long)p.getZ()-worldPosition.getZ())<=MAX_RANGE;
    }
    public NoeticFacilityBlockEntity controller(){
        if(isRemoved()||level==null||level.isClientSide()||target==null||!withinRange(target)||!level.hasChunkAt(target))return null;
        if(!(level.getBlockEntity(target) instanceof NoeticFacilityBlockEntity c)||c.isRemoved()||!targetId.equals(c.facilityId()))return null;
        return role()==FacilityPortBlock.Role.ENERGY&&!c.isEnergyPort(worldPosition)?null:c;
    }
    public boolean isLinked(){return controller()!=null;}
    private ResourceHandler<ItemResource> itemTarget(){
        var c=controller();if(c==null)return null;
        return switch(role()){
            case AGRICULTURE->c.farmInput();case WOODWORKING->c.woodInput();
            case ALCHEMY->c.alchemyInput();case ITEM_INPUT->c.mixerInput();case ITEM_OUTPUT->c.allItemOutputs();default->null;
        };
    }
    private ResourceHandler<FluidResource> fluidTarget(){
        var c=controller();if(c==null)return null;
        return switch(role()){case FLUID_INPUT->c.mixerFluidInput();case FLUID_OUTPUT->c.mixerFluidOutput();case NOETIC_INPUT->c.noeticInput();default->null;};
    }
    private EnergyHandler energyTarget(){var c=controller();return c==null?null:c.energyInput();}
    private final ResourceHandler<ItemResource> itemProxy=proxy(this::itemTarget,ItemResource.EMPTY);
    private final ResourceHandler<FluidResource> fluidProxy=proxy(this::fluidTarget,FluidResource.EMPTY);
    private final EnergyHandler energyProxy=new EnergyHandler(){
        public long getAmountAsLong(){var h=energyTarget();return h==null?0:h.getAmountAsLong();}
        public long getCapacityAsLong(){var h=energyTarget();return h==null?0:h.getCapacityAsLong();}
        public int insert(int n,TransactionContext tx){var h=energyTarget();return h==null?0:h.insert(n,tx);}
        public int extract(int n,TransactionContext tx){return 0;}
    };
    public ResourceHandler<ItemResource> itemCapability(){return switch(role()){case AGRICULTURE,WOODWORKING,ALCHEMY,ITEM_INPUT,ITEM_OUTPUT->itemProxy;default->null;};}
    public ResourceHandler<FluidResource> fluidCapability(){return switch(role()){case FLUID_INPUT,FLUID_OUTPUT,NOETIC_INPUT->fluidProxy;default->null;};}
    public EnergyHandler energyCapability(){return role()==FacilityPortBlock.Role.ENERGY?energyProxy:null;}
    private static <R extends Resource> ResourceHandler<R> proxy(Supplier<ResourceHandler<R>> supplier,R empty){
        return new ResourceHandler<>(){
            private boolean valid(ResourceHandler<R> h,int i){return h!=null&&i>=0&&i<h.size();}
            public int size(){var h=supplier.get();return h==null?0:h.size();}
            public R getResource(int i){var h=supplier.get();return valid(h,i)?h.getResource(i):empty;}
            public long getAmountAsLong(int i){var h=supplier.get();return valid(h,i)?h.getAmountAsLong(i):0;}
            public long getCapacityAsLong(int i,R r){var h=supplier.get();return valid(h,i)?h.getCapacityAsLong(i,r):0;}
            public boolean isValid(int i,R r){var h=supplier.get();return valid(h,i)&&h.isValid(i,r);}
            public int insert(int i,R r,int n,TransactionContext tx){var h=supplier.get();return valid(h,i)?h.insert(i,r,n,tx):0;}
            public int extract(int i,R r,int n,TransactionContext tx){var h=supplier.get();return valid(h,i)?h.extract(i,r,n,tx):0;}
        };
    }
    @Override protected void saveAdditional(ValueOutput out){super.saveAdditional(out);if(target!=null)out.store("controller",BlockPos.CODEC,target);out.putString("controller_id",targetId);}
    @Override protected void loadAdditional(ValueInput in){super.loadAdditional(in);target=in.read("controller",BlockPos.CODEC).orElse(null);targetId=in.getStringOr("controller_id","");}
}
