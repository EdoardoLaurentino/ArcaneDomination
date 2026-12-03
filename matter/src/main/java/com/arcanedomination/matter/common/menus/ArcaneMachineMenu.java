package com.arcanedomination.matter.common.menus;
import com.arcanedomination.matter.common.blockentities.ArcaneMachineBlockEntity;
import com.arcanedomination.matter.common.registries.minecraft.ModMenuTypes;
import com.arcanedomination.matter.common.registries.minecraft.ModItems;
import com.arcanedomination.core.common.menus.base.AbstractModContainerMenu;
import com.arcanedomination.core.common.menus.content.PositionContent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import java.util.Optional;

public final class ArcaneMachineMenu extends AbstractModContainerMenu<ArcaneMachineBlockEntity> {
    private final DataSlot progress = DataSlot.standalone(), energy = DataSlot.standalone(), cost = DataSlot.standalone(), essence = DataSlot.standalone();
    public ArcaneMachineMenu(int id, Inventory inv, Optional<PositionContent> content) { this(id, inv, PositionContent.getOrNull(content, inv.player.level(), ArcaneMachineBlockEntity.class)); }
    public ArcaneMachineMenu(int id, Inventory inv, ArcaneMachineBlockEntity machine) {
        super(ModMenuTypes.ARCANE_MACHINE.get(), id, inv, machine);
        addDataSlot(progress); addDataSlot(energy); addDataSlot(cost); addDataSlot(essence);
    }
    @Override protected void addMenuSlots() {
        var items = entity.items();
        addSlot(new ResourceHandlerSlot(items, items::set, 0, 28, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return entity.validPrimary(stack); }
        });
        addSlot(new ResourceHandlerSlot(items, items::set, 1, 28, 58) {
            @Override public boolean mayPlace(ItemStack stack) { return !entity.extractor() && stack.is(ModItems.ARCANE_ESSENCE.get()); }
            @Override public boolean isActive() { return !entity.extractor(); }
        });
        addSlot(new ResourceHandlerSlot(items, items::set, 2, 130, 45) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
    }
    @Override public void broadcastChanges() {
        if (entity != null && !player.level().isClientSide()) {
            progress.set(entity.progress()*100/entity.cycleTicks()); energy.set(entity.energy()); cost.set(entity.energyCost()); essence.set(entity.essenceCost());
        }
        super.broadcastChanges();
    }
    public int progress() { return progress.get(); }
    public int energy() { return energy.get(); }
    public int cost() { return cost.get(); }
    public int essence() { return essence.get(); }
    public boolean extractor() { return entity != null && entity.extractor(); }
    @Override protected int getContainerInputEnd() { return 2; }
    @Override protected int getInventoryStart() { return 3; }
    @Override public int getPlayerInvXOffset() { return 8; }
    @Override public int getPlayerInvYOffset() { return 94; }
    @Override public boolean stillValid(Player player) {
        if (player.level().isClientSide()) return true;
        return entity != null && !entity.isRemoved() && entity.getLevel() == player.level() &&
            player.level().getBlockEntity(entity.getBlockPos()) == entity &&
            player.distanceToSqr(entity.getBlockPos().getX()+.5, entity.getBlockPos().getY()+.5, entity.getBlockPos().getZ()+.5) <= 64;
    }
}
