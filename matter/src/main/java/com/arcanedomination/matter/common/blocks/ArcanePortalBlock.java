package com.arcanedomination.matter.common.blocks;

import com.arcanedomination.matter.common.registries.minecraft.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class ArcanePortalBlock extends Block implements com.arcanedomination.core.common.magic.ArcaneInspectable {
    public static final int MAX_STABILITY = 8;
    public static final IntegerProperty STABILITY = IntegerProperty.create("stability", 1, MAX_STABILITY);
    public ArcanePortalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STABILITY, MAX_STABILITY));
    }
    @Override public Component arcaneInspection(BlockState state) {
        return Component.translatable("message.arcane_matter.inspect_portal", state.getValue(STABILITY), MAX_STABILITY);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STABILITY);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        int remaining = state.getValue(STABILITY);
        if (player.isShiftKeyDown()) {
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.stability", remaining, MAX_STABILITY));
            return InteractionResult.SUCCESS;
        }
        // Server only; one unit per deliberate interaction, no automated tick.
        if (remaining == 1) level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        else level.setBlockAndUpdate(pos, state.setValue(STABILITY, remaining - 1));
        give(player, new ItemStack(ModItems.ARCANE_ESSENCE.get()));
        player.sendOverlayMessage(Component.translatable("message.arcane_matter.stability", remaining - 1, MAX_STABILITY));
        return InteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.EMPTY_VESSEL.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!player.isShiftKeyDown()) {
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.confine_hint"));
            return InteractionResult.SUCCESS;
        }
        if (!level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) stack.shrink(1);
        give(player, new ItemStack(ModItems.CONFINED_PORTAL.get()));
        return InteractionResult.SUCCESS;
    }
    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack) && !stack.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), stack);
        }
    }
}
