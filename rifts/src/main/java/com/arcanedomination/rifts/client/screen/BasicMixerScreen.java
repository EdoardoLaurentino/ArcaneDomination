package com.arcanedomination.rifts.client.screen;
import com.arcanedomination.rifts.common.menus.BasicMixerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class BasicMixerScreen extends AbstractContainerScreen<BasicMixerMenu>{
    public BasicMixerScreen(BasicMixerMenu menu,Inventory inv,Component title){super(menu,inv,title,176,212);}
    private void rect(GuiGraphicsExtractor g,int x,int y,int w,int h,int color){g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,color);}
    private void slot(GuiGraphicsExtractor g,int x,int y){rect(g,x-1,y-1,18,18,0xff8a9b91);rect(g,x,y,16,16,0xff233a36);}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractBackground(g,mx,my,dt);rect(g,0,0,176,212,0xff627e72);rect(g,2,2,172,208,0xff304c43);
        for(int i=0;i<16;i++){slot(g,8+(i%4)*18,25+(i/4)*18);slot(g,98+(i%4)*18,25+(i/4)*18);}
        rect(g,8,113,160,6,0xff182923);rect(g,8,113,160*menu.progress()/100,6,0xff7dddc7);
        for(int i=0;i<3;i++)for(int j=0;j<9;j++)slot(g,8+j*18,130+i*18);
        for(int j=0;j<9;j++)slot(g,8+j*18,188);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my){
        g.text(font,"Basic Mixer",8,5,0xffe6f4e9,false);g.text(font,"Input",8,15,0xffe6f4e9,false);g.text(font,"Output",98,15,0xffe6f4e9,false);
        g.text(font,menu.inputFluid()+" mB",8,99,0xffa4edeb,false);g.text(font,menu.outputFluid()+" mB",98,99,0xffa4edeb,false);
        g.text(font,"Inventory",8,120,0xffe6f4e9,false);
    }
}
