package com.arcanedomination.rifts.common.menus;

import com.arcanedomination.core.common.menus.base.AbstractModContainerMenu;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.rifts.common.blockentities.NoeticFacilityBlockEntity;
import com.arcanedomination.rifts.common.registries.minecraft.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import java.util.Optional;

public final class FacilityMenu extends AbstractModContainerMenu<NoeticFacilityBlockEntity> {
    public static final int FARM=0, WOOD=1, ALCHEMY=2, MIXER=3, OUTPUT=4;
    public static final int TEMPLATES=225, OUTPUTS=108, MACHINE_SLOTS=225*2+16+32+1+108;
    private final DataSlot tab=DataSlot.standalone(), page=DataSlot.standalone(), grid=DataSlot.standalone(), recycle=DataSlot.standalone();
    private final DataSlot energyLo=DataSlot.standalone(),energyHi=DataSlot.standalone(),fluidLo=DataSlot.standalone(),fluidHi=DataSlot.standalone(), energyCapLo=DataSlot.standalone(),energyCapHi=DataSlot.standalone(),fluidCapLo=DataSlot.standalone(),fluidCapHi=DataSlot.standalone();
    private final DataSlot mixerProgress=DataSlot.standalone(), mixerIn=DataSlot.standalone(), mixerOut=DataSlot.standalone();
    private final DataSlot[] visibleProgress=new DataSlot[25];
    public FacilityMenu(int id,Inventory inv,Optional<PositionContent> content){this(id,inv,PositionContent.getOrNull(content,inv.player.level(),NoeticFacilityBlockEntity.class));}
    public FacilityMenu(int id,Inventory inv,NoeticFacilityBlockEntity machine){
        super(ModMenuTypes.FACILITY.get(),id,inv,machine);
        if(machine!=null)grid.set(machine.gridSize());
        for(var s:new DataSlot[]{tab,page,grid,recycle,energyLo,energyHi,fluidLo,fluidHi,energyCapLo,energyCapHi,fluidCapLo,fluidCapHi,mixerProgress,mixerIn,mixerOut})addDataSlot(s);
        for(int i=0;i<visibleProgress.length;i++){visibleProgress[i]=DataSlot.standalone();addDataSlot(visibleProgress[i]);}
    }
    private int templatePage(int i){return (i/15/5)*3+(i%15/5);}
    private boolean templateActive(int t,int i){return tab()==t&&page()==templatePage(i)&&i/15<grid()&&i%15<grid();}
    private void slot(ItemStacksResourceHandler h,int index,int x,int y,java.util.function.BooleanSupplier visible,boolean output,boolean template){
        addSlot(new ResourceHandlerSlot(h,h::set,index,x,y){
            @Override public boolean isActive(){return visible.getAsBoolean();}
            @Override public boolean mayPlace(ItemStack s){return isActive()&&!output&&(player.level().isClientSide()||h.isValid(index,ItemResource.of(s)));}
            @Override public boolean mayPickup(Player p){return isActive();}
            @Override public int getMaxStackSize(){return template?1:super.getMaxStackSize();}
            @Override public int getMaxStackSize(ItemStack s){return template?1:super.getMaxStackSize(s);}
        });
    }
    @Override protected void addMenuSlots(){
        for(int t=0;t<2;t++){
            final int type=t;var h=t==0?entity.agriculture():entity.woodworking();
            for(int i=0;i<TEMPLATES;i++){final int k=i;slot(h,i,73+(i%15%5)*18,55+(i/15%5)*18,()->templateActive(type,k),false,true);}
        }
        for(int i=0;i<16;i++){final int k=i;slot(entity.alchemy(),i,10+(i%8)*27,65+(i/8)*35,()->tab()==ALCHEMY,false,false);}
        for(int i=0;i<16;i++)slot(entity.inputs(),i,10+i%4*18,53+i/4*18,()->tab()==MIXER,false,false);
        for(int i=0;i<16;i++)slot(entity.outputs(),i,151+i%4*18,53+i/4*18,()->tab()==MIXER,true,false);
        slot(entity.recycleFilter(),0,109,91,()->tab()==MIXER,false,true);
        for(int i=0;i<OUTPUTS;i++){final int k=i;slot(entity.products(),i,37+(i%9)*18,54+(i%36/9)*18,()->tab()==OUTPUT&&page()==k/36,true,false);}
    }
    private static void split(DataSlot lo,DataSlot hi,int value){lo.set(value&65535);hi.set(value>>>16);}
    private static int join(DataSlot lo,DataSlot hi){return (hi.get()<<16)|(lo.get()&65535);}
    @Override public void broadcastChanges(){
        if(entity!=null&&!player.level().isClientSide()){
            grid.set(entity.gridSize());recycle.set(entity.recycling()?1:0);
            split(energyLo,energyHi,entity.energyAmount());split(energyCapLo,energyCapHi,entity.energyCapacity());
            split(fluidLo,fluidHi,entity.noeticAmount());split(fluidCapLo,fluidCapHi,entity.noeticCapacity());
            mixerProgress.set(entity.progressPercent());mixerIn.set(entity.inputFluid());mixerOut.set(entity.outputFluid());
            for(int i=0;i<25;i++){
                int k=(page()/3*5+i/5)*15+page()%3*5+i%5;
                int value=tab()==FARM||tab()==WOOD?(k<TEMPLATES?entity.templateProgress(tab()==WOOD,k):0):tab()==ALCHEMY&&i<8?entity.brewPercent(i):0;
                visibleProgress[i].set(value);
            }
        }
        super.broadcastChanges();
    }
    public int tab(){return tab==null?0:tab.get();}
    public int page(){return page==null?0:page.get();}
    public int grid(){return grid==null?3:Math.max(1,grid.get());}
    public int energy(){return join(energyLo,energyHi);}
    public int energyCapacity(){return join(energyCapLo,energyCapHi);}
    public int fluid(){return join(fluidLo,fluidHi);}
    public int fluidCapacity(){return join(fluidCapLo,fluidCapHi);}
    public boolean recycling(){return recycle.get()!=0;}
    public int progress(int i){return visibleProgress[i].get();}
    public int mixerProgress(){return mixerProgress.get();}
    public int mixerIn(){return mixerIn.get()&65535;}
    public int mixerOut(){return mixerOut.get()&65535;}
    public boolean templateCellVisible(int x,int y){return page()%3*5+x<grid()&&page()/3*5+y<grid();}
    @Override public boolean clickMenuButton(Player player,int id){
        if(player.level().isClientSide()||player.containerMenu!=this||!stillValid(player))return false;
        if(!getCarried().isEmpty())return false;
        if(id>=0&&id<=4){tab.set(id);page.set(0);}
        else if(id==10||id==11){
            int next=page()+(id==10?-1:1);
            if(tab()==FARM||tab()==WOOD){int width=(grid()+4)/5;int flat=page()/3*width+page()%3+(id==10?-1:1);if(flat<0||flat>=width*width)return false;next=flat/width*3+flat%width;}
            else if(tab()==OUTPUT){if(next<0||next>=3)return false;}else return false;
            page.set(next);
        }else if(id==12&&tab()==MIXER){entity.toggleRecycling();}
        else return false;
        broadcastChanges();return true;
    }
    @Override public void clicked(int index,int button,ContainerInput type,Player player){
        if(index>=0&&index<MACHINE_SLOTS&&!slots.get(index).isActive())return;
        super.clicked(index,button,type,player);
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return slot.isActive()&&super.canTakeItemForPickAll(stack,slot);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.isActive()||!slot.hasItem())return ItemStack.EMPTY;
        ItemStack original=slot.getItem(), copy=original.copy();
        if(index<MACHINE_SLOTS){if(!moveItemStackTo(original,MACHINE_SLOTS,slots.size(),true))return ItemStack.EMPTY;}
        else {
            boolean moved=false;
            for(int i=0;i<MACHINE_SLOTS&&!original.isEmpty();i++){Slot target=slots.get(i);if(target.isActive()&&target.mayPlace(original))moved|=moveItemStackTo(original,i,i+1,false);}
            if(!moved)return ItemStack.EMPTY;
        }
        if(original.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        return copy;
    }
    @Override protected int getContainerInputEnd(){return MACHINE_SLOTS;}
    @Override protected int getInventoryStart(){return MACHINE_SLOTS;}
    @Override public int getPlayerInvXOffset(){return 37;}
    @Override public int getPlayerInvYOffset(){return 154;}
    @Override public boolean stillValid(Player player){return player.level().isClientSide()||entity!=null&&!entity.isRemoved()&&player.level().getBlockEntity(entity.getBlockPos())==entity&&player.distanceToSqr(entity.getBlockPos().getX()+.5,entity.getBlockPos().getY()+.5,entity.getBlockPos().getZ()+.5)<=64;}
}
