package com.arcanedomination.matter.client.screen;
import com.arcanedomination.matter.common.menus.ArcaneMachineMenu;
import com.arcanedomination.matter.common.blockentities.ArcaneMachineBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ArcaneMachineScreen extends AbstractContainerScreen<ArcaneMachineMenu> {
    public ArcaneMachineScreen(ArcaneMachineMenu menu, Inventory inv, Component title) { super(menu, inv, title, 176, 176); }
    @Override protected void init() {
        super.init();
        if (menu.fluid()) {
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.translatable("gui.arcane_matter.void_fluid"), button -> {
                    var gameMode = net.minecraft.client.Minecraft.getInstance().gameMode;
                    if (gameMode != null && menu.fluidAmount() > 0) gameMode.handleInventoryButtonClick(menu.containerId, ArcaneMachineMenu.VOID_FLUID_BUTTON);
                }).bounds(leftPos+126,topPos+77,42,12).build());
        }
    }
    private void rect(GuiGraphicsExtractor g,int x,int y,int w,int h,int color) { g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,color); }
    private void slot(GuiGraphicsExtractor g,int x,int y) { rect(g,x-1,y-1,18,18,0xff827395); rect(g,x,y,16,16,0xff211b30); }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float dt) {
        super.extractBackground(g,mx,my,dt);
        rect(g,0,0,176,176,0xff78658f); rect(g,2,2,172,172,0xff352943);
        slot(g,28,35); slot(g,28,58); if(!menu.fluid()) slot(g,130,45); else { rect(g,130,38,34,27,0xff211b30); rect(g,130,65-27*menu.fluidAmount()/16000,34,27*menu.fluidAmount()/16000,0xff72becb); }
        rect(g,55,47,63,8,0xff211b30); rect(g,55,47,63*menu.progress()/100,8,0xffb49aff);
        rect(g,8,22,160,6,0xff211b30); rect(g,8,22,(int)Math.min(160,160L*menu.energy()/menu.capacity()),6,0xffedb448);
        for(int i=0;i<3;i++) for(int k=0;k<9;k++) slot(g,8+k*18,94+i*18);
        for(int k=0;k<9;k++) slot(g,8+k*18,152);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.text(font,menu.extractor()?"Arcane Extractor":menu.gem()?"Gem Duplicator":menu.fluid()?"Fluid Duplicator":"Arcane Duplicator",8,5,0xffe6d3ff,false);
        g.text(font,menu.energy()+"/"+menu.capacity()+" FE",8,13,0xffe6d3ff,false);
        g.text(font,menu.extractor()?"Portal":menu.gem()?"Gem":menu.fluid()?"Bucket":"Ingot",8,30,0xffe6d3ff,false);
        g.text(font,menu.extractor()?"Speed":"Fuel",8,53,0xffe6d3ff,false);
        if(menu.extractor()) g.text(font,(menu.duration()/20.0)+" s",60,59,0xffe6d3ff,false);
        g.text(font,menu.progress()+"%",73,35,0xffe6d3ff,false);
        g.text(font,menu.fluid()?menu.cost()+" FE / "+menu.essence()+" ess.":"Cost: "+menu.cost()+" FE / "+menu.essence()+" essence",8,78,0xffe6d3ff,false);
        g.text(font,"Output",124,33,0xffe6d3ff,false);
        if(menu.fluid()) g.text(font,menu.fluidAmount()+" mB",117,67,0xffe6d3ff,false);
    }
}
