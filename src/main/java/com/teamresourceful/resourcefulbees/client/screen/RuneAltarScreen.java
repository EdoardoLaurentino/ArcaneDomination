package com.teamresourceful.resourcefulbees.client.screen;

import com.teamresourceful.resourcefulbees.common.blockentities.RuneAltarBlockEntity;
import com.teamresourceful.resourcefulbees.common.menus.RuneAltarMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public final class RuneAltarScreen extends AbstractContainerScreen<RuneAltarMenu> {
    public RuneAltarScreen(RuneAltarMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 176);
    }

    private void slot(GuiGraphicsExtractor g, int x, int y) {
        g.fill(leftPos+x-1, topPos+y-1, leftPos+x+17, topPos+y+17, 0xff827395);
        g.fill(leftPos+x, topPos+y, leftPos+x+16, topPos+y+16, 0xff211b30);
    }

    @Override public void extractBackground(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        g.fill(leftPos, topPos, leftPos+176, topPos+176, 0xff78658f);
        g.fill(leftPos+2, topPos+2, leftPos+174, topPos+174, 0xff352943);
        slot(g,35,40); slot(g,125,40);
        g.fill(leftPos+59,topPos+45,leftPos+117,topPos+51,0xff211b30);
        g.fill(leftPos+59,topPos+45,leftPos+59+58*menu.progress()/RuneAltarBlockEntity.CYCLE_TICKS,topPos+51,0xffb49aff);
        for(int i=0;i<3;i++) for(int j=0;j<9;j++) slot(g,8+j*18,94+i*18);
        for(int j=0;j<9;j++) slot(g,8+j*18,152);
    }

    @Override protected void extractLabels(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font,"Rune Altar",8,8,0xffe6d3ff,false);
        g.text(font,"Rune",35,28,0xffe6d3ff,false);
        g.text(font,"Essence",114,28,0xffe6d3ff,false);
        g.text(font,"Progress: "+100*menu.progress()/RuneAltarBlockEntity.CYCLE_TICKS+"%",35,66,0xffe6d3ff,false);
        g.text(font,"Inventory",8,82,0xffe6d3ff,false);
    }
}
