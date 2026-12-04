package com.arcanedomination.matter.common.blockentities;
import com.arcanedomination.core.common.magic.ArcaneInspectable;
import com.arcanedomination.matter.common.blocks.RitualPillarBlock;
import com.arcanedomination.matter.common.registries.minecraft.ModBlockEntityTypes;
import com.arcanedomination.matter.common.ritual.Sacrifice;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
public final class RitualPillarBlockEntity extends BlockEntity implements ArcaneInspectable {
    private ItemStack stored = ItemStack.EMPTY;
    public RitualPillarBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntityTypes.RITUAL_PILLAR.get(),pos,state); }
    public Sacrifice sacrifice() { return Sacrifice.match(stored); }
    public boolean ready(Sacrifice type) { return type != null && type.matches(stored) && stored.getCount() >= type.count(); }
    public InteractionResult deposit(Player player, ItemStack stack) {
        Sacrifice type = sacrifice();
        if (stored.isEmpty()) type = Sacrifice.match(stack);
        if (type == null || !type.matches(stack)) { player.sendOverlayMessage(Component.literal("Not a matching ritual sacrifice. Use empty hand to recover deposits.")); return InteractionResult.FAIL; }
        int count = Math.min(stack.getCount(), type.count() - stored.getCount());
        if (count <= 0) return InteractionResult.SUCCESS;
        if (stored.isEmpty()) stored = stack.copyWithCount(count); else stored.grow(count);
        if (!player.getAbilities().instabuild) stack.shrink(count);
        updateColor();
        return InteractionResult.SUCCESS;
    }
    public void withdraw(Player player) {
        if (stored.isEmpty()) return;
        ItemStack result = stored; stored = ItemStack.EMPTY;
        if (!player.getInventory().add(result) && !result.isEmpty()) net.minecraft.world.Containers.dropItemStack(player.level(),player.getX(),player.getY(),player.getZ(),result);
        updateColor();
    }
    public void consume(Sacrifice type) { stored.shrink(type.count()); updateColor(); }
    private void updateColor() {
        setChanged();
        Sacrifice type = sacrifice();
        int color = type == null ? 0 : type.ordinal()+1+(ready(type)?4:0);
        if (level != null && !level.isClientSide()) level.setBlockAndUpdate(worldPosition,getBlockState().setValue(RitualPillarBlock.COLOR,color));
    }
    @Override public Component arcaneInspection(BlockState state) {
        Sacrifice type = sacrifice();
        return Component.literal(type == null ? "Ritual Pillar | Empty" : type.name()+" | "+type.itemId()+" | "+stored.getCount()+"/"+type.count());
    }
    @Override protected void saveAdditional(ValueOutput out) { super.saveAdditional(out); out.store("sacrifice",ItemStack.OPTIONAL_CODEC,stored); }
    @Override protected void loadAdditional(ValueInput in) { super.loadAdditional(in); stored = in.read("sacrifice",ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY); }
    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide() && !stored.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,stored);
            stored = ItemStack.EMPTY;
        }
    }
}
