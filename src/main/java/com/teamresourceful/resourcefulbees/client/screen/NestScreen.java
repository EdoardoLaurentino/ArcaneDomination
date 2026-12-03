package com.teamresourceful.resourcefulbees.client.screen;

import com.teamresourceful.resourcefulbees.common.entities.CustomBeeEntityType;
import com.teamresourceful.resourcefulbees.common.menus.NestMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import com.teamresourceful.resourcefulbees.common.networking.NetworkHandler;
import com.teamresourceful.resourcefulbees.common.networking.packets.client.JarHivePacket;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public final class NestScreen extends AbstractContainerScreen<NestMenu> {
    private static final int GOLD = 0xffe6bd67;
    private static final int TEXT = 0xfff1e8d7;
    private static final int MUTED = 0xffb5aa98;

    public NestScreen(NestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 250, 212);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1 && event.x() >= leftPos + 8 && event.x() < leftPos + 242
                && event.y() >= topPos + 48) {
            int index = (int) ((event.y() - topPos - 48) / 18);
            if (index < Math.min(menu.capacity(), NestMenu.MAX_BEES) && menu.occupied(index)) {
                NetworkHandler.NETWORK.sendToServer(new JarHivePacket(menu.containerId, index));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff57452e);
        g.fill(leftPos + 2, topPos + 2, leftPos + imageWidth - 2, topPos + imageHeight - 2, 0xff27231d);
        for (int i = 0; i < NestMenu.MAX_BEES; i++) {
            int y = topPos + 48 + i * 18;
            if (i >= menu.capacity()) break;
            g.fill(leftPos + 8, y, leftPos + 242, y + 16, 0xff393229);
            if (menu.occupied(i)) {
                g.fill(leftPos + 168, y + 5, leftPos + 234, y + 11, 0xff171510);
                g.fill(leftPos + 168, y + 5, leftPos + 168 + 66 * menu.progress(i) / 100, y + 11,
                        menu.nectar(i) ? 0xffdba843 : 0xff858585);
            }
        }
    }

    @Override
    protected void extractLabels(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, "Nest inspector", 9, 8, GOLD, false);
        g.text(font, "Inside: " + menu.count() + "/" + menu.capacity()
                + "   Combs: " + menu.combs() + "/" + menu.maxCombs(), 9, 22, TEXT, false);
        String status = menu.maxCombs() > 0 && menu.combs() >= menu.maxCombs() ? "Full - harvest combs"
                : menu.count() == 0 ? "Empty now - bees may be outside" : "Occupied";
        g.text(font, status + (menu.smoked() ? " | Smoked" : ""), 9, 34, MUTED, false);
        for (int i = 0; i < Math.min(menu.capacity(), NestMenu.MAX_BEES); i++) {
            int y = 52 + i * 18;
            var type = menu.species(i);
            if (type == null) {
                g.text(font, "Empty", 13, y, MUTED, false);
                continue;
            }
            g.drawScrollingString(g.textRenderer(), font, type.getDescription(), 13, 119, y);
            g.text(font, menu.nectar(i) ? "Nectar" : "Rest", 122, y, TEXT, false);
            if (mouseX >= leftPos + 8 && mouseX < leftPos + 242
                    && mouseY >= topPos + y - 4 && mouseY < topPos + y + 12) {
                String details = "Hive timer: " + menu.progress(i) + "% | Right-click: extract with empty jar";
                if (type instanceof CustomBeeEntityType<?> bee) {
                    var core = bee.getData().getCoreData();
                    String flowers = core.blockFlowers().unwrap().map(
                            tag -> tag.toString(),
                            set -> set.stream().map(h -> h.toString()).collect(java.util.stream.Collectors.joining(", ")));
                    if (core.hasBlockFlowers()) details += " | Flower: " + flowers;
                    if (core.hasEntityFlower()) details += " | Entity pollination";
                }
                g.setTooltipForNextFrame(Component.literal(details), mouseX, mouseY);
            }
        }
        g.text(font, "Timer = time inside, not guaranteed output.", 9, 198, MUTED, false);
    }
}
