package com.arcanedomination.rifts.client.screen;

import com.arcanedomination.rifts.common.menus.FacilityMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class FacilityScreen extends AbstractContainerScreen<FacilityMenu> {
    private static final String[] TABS={"Farm","Wood","Alchemy","Mixer","Output"};
    public FacilityScreen(FacilityMenu menu,Inventory inv,Component title){super(menu,inv,title,234,236);}
    private void send(int id){var mode=Minecraft.getInstance().gameMode;if(mode!=null)mode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        for(int i=0;i<5;i++){final int id=i;addRenderableWidget(Button.builder(Component.literal(TABS[i]),b->send(id)).bounds(leftPos+5+i*45,topPos+5,44,16).build());}
        addRenderableWidget(Button.builder(Component.literal("<"),b->send(10)).bounds(leftPos+8,topPos+130,18,14).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->send(11)).bounds(leftPos+28,topPos+130,18,14).build());
        addRenderableWidget(Button.builder(Component.literal("Recycle"),b->send(12)).bounds(leftPos+177,topPos+130,49,14).build());
    }
    private void rect(GuiGraphicsExtractor g,int x,int y,int w,int h,int color){if(w>0&&h>0)g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,color);}
    private void slot(GuiGraphicsExtractor g,int x,int y){rect(g,x-1,y-1,18,18,0xff8a9b91);rect(g,x,y,16,16,0xff233a36);}
    private int bar(int amount,int max,int width){return max<=0?0:(int)Math.min(width,(long)width*amount/max);}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractBackground(g,mx,my,dt);rect(g,0,0,234,236,0xff627e72);rect(g,2,2,230,232,0xff304c43);
        rect(g,8,35,104,5,0xff182923);rect(g,8,35,bar(menu.energy(),menu.energyCapacity(),104),5,0xffe6b347);
        rect(g,121,35,104,5,0xff182923);rect(g,121,35,bar(menu.fluid(),menu.fluidCapacity(),104),5,0xff67d5cf);
        for(var s:menu.slots)if(s.isActive())slot(g,s.x,s.y);
        if(menu.tab()==FacilityMenu.FARM||menu.tab()==FacilityMenu.WOOD){
            for(int i=0;i<25;i++)if(menu.templateCellVisible(i%5,i/5))rect(g,73+i%5*18,70+i/5*18,16*menu.progress(i)/100,1,0xff9aff9e);
        }else if(menu.tab()==FacilityMenu.ALCHEMY){
            for(int i=0;i<8;i++){rect(g,10+i*27,85,16,3,0xff182923);rect(g,10+i*27,85,16*menu.progress(i)/100,3,0xffb49aff);}
        }else if(menu.tab()==FacilityMenu.MIXER){
            rect(g,91,66,50,5,0xff182923);rect(g,91,66,50*menu.mixerProgress()/100,5,0xff7dddc7);
        }
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my){
        g.text(font,menu.energy()+"/"+menu.energyCapacity()+" FE",8,25,0xffeadca6,false);
        g.text(font,menu.fluid()+"/"+menu.fluidCapacity()+" mB",121,25,0xffb7f4e9,false);
        if(menu.tab()==FacilityMenu.FARM||menu.tab()==FacilityMenu.WOOD)g.text(font,TABS[menu.tab()]+" "+menu.grid()+" x "+menu.grid()+" | Page "+(menu.page()/3+1)+":"+(menu.page()%3+1),8,44,0xffe6f4e9,false);
        else if(menu.tab()==FacilityMenu.ALCHEMY){g.text(font,"Potion input",10,53,0xffe6f4e9,false);g.text(font,"Reagent",10,90,0xffe6f4e9,false);}
        else if(menu.tab()==FacilityMenu.MIXER){
            g.text(font,"Input",10,43,0xffe6f4e9,false);g.text(font,"Output",151,43,0xffe6f4e9,false);
            g.text(font,menu.mixerIn()+" mB",10,125,0xffa4edeb,false);g.text(font,menu.mixerOut()+" mB",151,125,0xffa4edeb,false);
            g.text(font,menu.recycling()?"Recycle ON":"Recycle OFF",91,112,0xffe6f4e9,false);
        }else g.text(font,"Production output "+(menu.page()+1)+"/3",8,44,0xffe6f4e9,false);
        g.text(font,"Inventory",37,145,0xffe6f4e9,false);
    }
}
