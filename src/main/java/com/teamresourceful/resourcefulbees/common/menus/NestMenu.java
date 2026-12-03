package com.teamresourceful.resourcefulbees.common.menus;

import com.teamresourceful.resourcefulbees.common.blockentities.TieredBeehiveBlockEntity;
import com.teamresourceful.resourcefulbees.common.blocks.TieredBeehiveBlock;
import com.teamresourceful.resourcefulbees.common.menus.content.PositionContent;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModMenuTypes;
import com.teamresourceful.resourcefulbees.mixin.common.BeehiveBeeDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;

public final class NestMenu extends AbstractContainerMenu {
    public static final int MAX_BEES = 8;
    private final TieredBeehiveBlockEntity hive;
    private final DataSlot capacity = DataSlot.standalone();
    private final DataSlot combs = DataSlot.standalone();
    private final DataSlot maxCombs = DataSlot.standalone();
    private final DataSlot smoked = DataSlot.standalone();
    private final DataSlot[] species = new DataSlot[MAX_BEES];
    private final DataSlot[] progress = new DataSlot[MAX_BEES];
    private final DataSlot[] nectar = new DataSlot[MAX_BEES];

    public NestMenu(int id, Inventory inventory, Optional<PositionContent> content) {
        this(id, inventory, PositionContent.getOrNull(content, inventory.player.level(), TieredBeehiveBlockEntity.class));
    }

    public NestMenu(int id, Inventory inventory, TieredBeehiveBlockEntity hive) {
        super(ModMenuTypes.NEST.get(), id);
        this.hive = hive;
        addDataSlot(capacity);
        addDataSlot(combs);
        addDataSlot(maxCombs);
        addDataSlot(smoked);
        for (int i = 0; i < MAX_BEES; i++) {
            addDataSlot(species[i] = DataSlot.standalone());
            addDataSlot(progress[i] = DataSlot.standalone());
            addDataSlot(nectar[i] = DataSlot.standalone());
        }
        refresh();
    }

    private void refresh() {
        if (hive == null || hive.getLevel() == null || hive.getLevel().isClientSide()
                || !(hive.getBlockState().getBlock() instanceof TieredBeehiveBlock block)) return;
        capacity.set(block.getTier().maxBees());
        combs.set(hive.numberOfCombs());
        maxCombs.set(block.getTier().maxCombs());
        smoked.set(hive.isSedated() ? 1 : 0);
        var bees = hive.getBees();
        for (int i = 0; i < MAX_BEES; i++) {
            if (i >= bees.size()) {
                species[i].set(0);
                progress[i].set(0);
                nectar[i].set(0);
                continue;
            }
            var bee = bees.get(i);
            var occupant = bee.toOccupant();
            species[i].set(BuiltInRegistries.ENTITY_TYPE.getId(occupant.entityData().type()) + 1);
            int elapsed = ((BeehiveBeeDataAccessor) bee).getTicksInHive();
            int duration = Math.max(1, occupant.minTicksInHive());
            progress[i].set((int) Math.min(100L, Math.max(0L, 100L * elapsed / duration)));
            nectar[i].set(bee.hasNectar() ? 1 : 0);
        }
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public TieredBeehiveBlockEntity hive() { return hive; }

    public int capacity() { return capacity.get(); }
    public int combs() { return combs.get(); }
    public int maxCombs() { return maxCombs.get(); }
    public boolean smoked() { return smoked.get() != 0; }
    public boolean occupied(int i) { return species[i].get() > 0; }
    public int progress(int i) { return progress[i].get(); }
    public boolean nectar(int i) { return nectar[i].get() != 0; }
    public EntityType<?> species(int i) {
        return occupied(i) ? BuiltInRegistries.ENTITY_TYPE.byId(species[i].get() - 1) : null;
    }
    public int count() {
        int count = 0;
        for (int i = 0; i < MAX_BEES; i++) if (occupied(i)) count++;
        return count;
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level().isClientSide()) return true;
        return hive != null && !hive.isRemoved()
                && player.level() == hive.getLevel()
                && player.level().getBlockEntity(hive.getBlockPos()) == hive
                && player.distanceToSqr(hive.getBlockPos().getX() + 0.5,
                        hive.getBlockPos().getY() + 0.5, hive.getBlockPos().getZ() + 0.5) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
