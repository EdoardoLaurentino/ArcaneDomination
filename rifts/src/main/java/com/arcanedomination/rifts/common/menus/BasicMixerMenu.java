package com.arcanedomination.rifts.common.menus;
import com.arcanedomination.core.common.menus.base.AbstractModContainerMenu;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.rifts.common.blockentities.BasicMixerBlockEntity;
import com.arcanedomination.rifts.common.registries.minecraft.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import java.util.Optional;
public final class BasicMixerMenu extends AbstractModContainerMenu<BasicMixerBlockEntity>{
    private final DataSlot progress=DataSlot.standalone(), inFluid=DataSlot.standalone(),outFluid=DataSlot.standalone();
    public BasicMixerMenu(int id,Inventory inv,Optional<PositionContent> content){this(id,inv,PositionContent.getOrNull(content,inv.player.level(),BasicMixerBlockEntity.class));}
    public BasicMixerMenu(int id,Inventory inv,BasicMixerBlockEntity entity){super(ModMenuTypes.BASIC_MIXER.get(),id,inv,entity);addDataSlot(progress);addDataSlot(inFluid);addDataSlot(outFluid);}
    @Override protected void addMenuSlots(){
        var in=entity.inputs();var out=entity.outputs();
        for(int i=0;i<16;i++)addSlot(new ResourceHandlerSlot(in,in::set,i,8+(i%4)*18,25+(i/4)*18));
        for(int i=0;i<16;i++)addSlot(new ResourceHandlerSlot(out,out::set,i,98+(i%4)*18,25+(i/4)*18){@Override public boolean mayPlace(ItemStack stack){return false;}});
    }
    @Override public void broadcastChanges(){if(entity!=null&&!player.level().isClientSide()){progress.set(entity.progressPercent());inFluid.set(entity.inputFluid());outFluid.set(entity.outputFluid());}super.broadcastChanges();}
    public int progress(){return progress.get();}public int inputFluid(){return inFluid.get()&65535;}public int outputFluid(){return outFluid.get()&65535;}
    @Override protected int getContainerInputEnd(){return 16;}
    @Override protected int getInventoryStart(){return 32;}
    @Override public int getPlayerInvXOffset(){return 8;}
    @Override public int getPlayerInvYOffset(){return 130;}
    @Override public boolean stillValid(Player player){return player.level().isClientSide()||entity!=null&&!entity.isRemoved()&&player.level().getBlockEntity(entity.getBlockPos())==entity&&player.distanceToSqr(entity.getBlockPos().getX()+.5,entity.getBlockPos().getY()+.5,entity.getBlockPos().getZ()+.5)<=64;}
}
