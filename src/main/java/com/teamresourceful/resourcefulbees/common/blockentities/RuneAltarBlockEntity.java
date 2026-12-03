package com.teamresourceful.resourcefulbees.common.blockentities;

import com.teamresourceful.resourcefulbees.common.blockentities.base.ContentContainerBlock;
import com.teamresourceful.resourcefulbees.common.blockentities.base.IOResourceHandler;
import com.teamresourceful.resourcefulbees.common.menus.RuneAltarMenu;
import com.teamresourceful.resourcefulbees.common.menus.content.PositionContent;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModBlockEntityTypes;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;

public final class RuneAltarBlockEntity extends BlockEntity implements ContentContainerBlock<PositionContent> {
    public static final int CYCLE_TICKS = 200; // Temporary prototype balance.
    private int progress;
    private final IOResourceHandler items = new IOResourceHandler(2, 1) {
        @Override protected void onContentsChanged(int index, @NonNull ItemStack previous) {
            if (index == 0) progress = 0;
            RuneAltarBlockEntity.this.setChanged();
        }
    };

    public RuneAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.RUNE_ALTAR.get(), pos, state);
    }

    public static boolean isRune(ItemStack stack) {
        return stack.is(ModItems.IRON_RUNE.get()) || stack.is(ModItems.GOLD_RUNE.get());
    }

    public IOResourceHandler items() { return items; }
    public int progress() { return progress; }

    public void tick() {
        if (progress >= CYCLE_TICKS && level != null && level.getGameTime() % 20 != 0) return;
        var input = items.getResource(0);
        if (input.isEmpty()) return;
        var stack = input.toStack();
        ItemStack essence;
        if (stack.is(ModItems.IRON_RUNE.get())) essence = new ItemStack(ModItems.IRON_ESSENCE.get());
        else if (stack.is(ModItems.GOLD_RUNE.get())) essence = new ItemStack(ModItems.GOLD_ESSENCE.get());
        else return;

        if (progress < CYCLE_TICKS) {
            progress++;
            if (progress % 20 == 0) setChanged();
            if (progress < CYCLE_TICKS) return;
        }
        // Retry blocked output only once per second; preserve progress.
        if (level == null) return;
        try (Transaction tx = Transaction.openRoot()) {
            if (items.insertOutput(ItemResource.of(essence), 1, tx) != 1) return;
            tx.commit();
        }
        progress = 0;
        setChanged();
    }

    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putChild("inventory", items);
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild("inventory", items);
        progress = Math.max(0, Math.min(CYCLE_TICKS, input.getIntOr("progress", 0)));
    }

    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide()) Containers.dropContents(level, pos, items.copyToList());
    }

    @Override public Component getDisplayName() { return Component.literal("Rune Altar"); }
    @Override public PositionContent createContent(ServerPlayer player) { return new PositionContent(getBlockPos()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new RuneAltarMenu(id, inv, this); }
}
