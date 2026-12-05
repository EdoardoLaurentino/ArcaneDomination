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
    private final DataSlot duration = DataSlot.standalone();
    private final DataSlot fluidAmount = DataSlot.standalone();
    private final DataSlot progress = DataSlot.standalone(), energy = DataSlot.standalone(), cost = DataSlot.standalone(), essence = DataSlot.standalone(), capacityLow = DataSlot.standalone(), capacityHigh = DataSlot.standalone(), energyHigh = DataSlot.standalone(), costHigh = DataSlot.standalone();
    public ArcaneMachineMenu(int id, Inventory inv, Optional<PositionContent> content) { this(id, inv, PositionContent.getOrNull(content, inv.player.level(), ArcaneMachineBlockEntity.class)); }
    public ArcaneMachineMenu(int id, Inventory inv, ArcaneMachineBlockEntity machine) {
        super(ModMenuTypes.ARCANE_MACHINE.get(), id, inv, machine);
        addDataSlot(duration); addDataSlot(fluidAmount); addDataSlot(progress); addDataSlot(energy); addDataSlot(cost); addDataSlot(essence); addDataSlot(capacityLow); addDataSlot(capacityHigh); addDataSlot(energyHigh); addDataSlot(costHigh);
    }
    @Override protected void addMenuSlots() {
        var items = entity.items();
        addSlot(new ResourceHandlerSlot(items, items::set, 0, 28, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return entity.validPrimary(stack); }
            @Override public int getMaxStackSize() { return 1; }
            @Override public int getMaxStackSize(ItemStack stack) { return 1; }
        });
        addSlot(new ResourceHandlerSlot(items, items::set, 1, 28, 58) {
            @Override public boolean mayPlace(ItemStack stack) { return entity.extractor() ? entity.upgradeLimit() > 0 && stack.is(ModItems.SPEED_UPGRADE.get()) : stack.is(ModItems.ARCANE_ESSENCE.get()); }
            @Override public int getMaxStackSize() { return entity.extractor() ? entity.upgradeLimit() : super.getMaxStackSize(); }
            @Override public int getMaxStackSize(ItemStack stack) { return entity.extractor() ? Math.min(entity.upgradeLimit(), stack.getMaxStackSize()) : super.getMaxStackSize(stack); }
        });
        addSlot(new ResourceHandlerSlot(items, items::set, 2, 130, 45) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean isActive() { return !entity.fluid(); }
        });
    }
    @Override public void broadcastChanges() {
        if (entity != null && !player.level().isClientSide()) {
            fluidAmount.set(entity.fluidAmount());
            duration.set(Math.min(32767, entity.cycleTicks()));
            progress.set(Math.min(100, entity.progress()*100/entity.cycleTicks())); energy.set(entity.energy() & 65535); energyHigh.set(entity.energy() >>> 16); cost.set(entity.energyCost() & 65535); costHigh.set(entity.energyCost() >>> 16); essence.set(entity.essenceCost()); capacityLow.set(entity.capacity() & 65535); capacityHigh.set(entity.capacity() >>> 16);
        }
        super.broadcastChanges();
    }
    public static final int VOID_FLUID_BUTTON = 0;
    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != VOID_FLUID_BUTTON || player.level().isClientSide() || !fluid() || !stillValid(player) || player.containerMenu != this) return false;
        boolean changed = entity.voidFluidOutput();
        if (changed) broadcastChanges();
        return changed;
    }
    public int progress() { return progress.get(); }
    public int energy() { return (energyHigh.get() << 16) | (energy.get() & 65535); }
    public int cost() { return (costHigh.get() << 16) | (cost.get() & 65535); }
    public int capacity() { return Math.max(1, (capacityHigh.get() << 16) | (capacityLow.get() & 65535)); }
    public int essence() { return essence.get(); }
    public boolean gem() { return entity != null && entity.gem(); }
    public boolean fluid() { return entity != null && entity.fluid(); }
    public int duration() { return duration.get(); }
    public int fluidAmount() { return fluidAmount.get(); }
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
