package com.teamresourceful.resourcefulbees.common.menus;

import com.teamresourceful.resourcefulbees.common.blockentities.RuneAltarBlockEntity;
import com.teamresourceful.resourcefulbees.common.menus.base.AbstractModContainerMenu;
import com.teamresourceful.resourcefulbees.common.menus.content.PositionContent;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.NonNull;
import java.util.Optional;

public final class RuneAltarMenu extends AbstractModContainerMenu<RuneAltarBlockEntity> {
    private final DataSlot progress = DataSlot.standalone();

    public RuneAltarMenu(int id, Inventory inv, Optional<PositionContent> content) {
        this(id, inv, PositionContent.getOrNull(content, inv.player.level(), RuneAltarBlockEntity.class));
    }

    public RuneAltarMenu(int id, Inventory inv, RuneAltarBlockEntity altar) {
        super(ModMenuTypes.RUNE_ALTAR.get(), id, inv, altar);
        addDataSlot(progress);
    }

    @Override protected void addMenuSlots() {
        var items = entity.items();
        addSlot(new ResourceHandlerSlot(items, items::set, 0, 35, 40) {
            @Override public boolean mayPlace(@NonNull ItemStack stack) { return RuneAltarBlockEntity.isRune(stack); }
            @Override public int getMaxStackSize(@NonNull ItemStack stack) { return 1; }
        });
        addSlot(new ResourceHandlerSlot(items, items::set, 1, 125, 40) {
            @Override public boolean mayPlace(@NonNull ItemStack stack) { return false; }
        });
    }

    @Override public void broadcastChanges() {
        if (entity != null && !player.level().isClientSide()) progress.set(entity.progress());
        super.broadcastChanges();
    }

    public int progress() { return progress.get(); }
    @Override protected int getContainerInputEnd() { return 1; }
    @Override protected int getInventoryStart() { return 2; }
    @Override public int getPlayerInvXOffset() { return 8; }
    @Override public int getPlayerInvYOffset() { return 94; }
    @Override public boolean stillValid(Player player) {
        if (player.level().isClientSide()) return true;
        return entity != null && !entity.isRemoved() && entity.getLevel() == player.level()
                && player.level().getBlockEntity(entity.getBlockPos()) == entity
                && player.distanceToSqr(entity.getBlockPos().getX() + .5, entity.getBlockPos().getY() + .5,
                        entity.getBlockPos().getZ() + .5) <= 64;
    }
}
