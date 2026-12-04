package com.arcanedomination.matter.common.blocks;

import com.arcanedomination.matter.config.MatterConfig;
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
    public static final int MAX_STABILITY = 128;
    public static final IntegerProperty STABILITY = IntegerProperty.create("stability", 1, MAX_STABILITY);
    public ArcanePortalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STABILITY, MAX_STABILITY));
    }
    public static int usableStability(BlockState state) { return Math.min(state.getValue(STABILITY), MatterConfig.STABILITY.get()); }
    @Override public Component arcaneInspection(BlockState state) {
        return Component.translatable("message.arcane_matter.inspect_portal", usableStability(state), MatterConfig.STABILITY.get());
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STABILITY);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        int remaining = usableStability(state);
        if (player.isShiftKeyDown()) {
            player.sendOverlayMessage(Component.translatable("message.arcane_matter.stability", remaining, MatterConfig.STABILITY.get()));
            return InteractionResult.SUCCESS;
        }
        // Server only; one unit per deliberate interaction, no automated tick.
        if (!MatterConfig.MANUAL_ENABLED.get()) return InteractionResult.FAIL;
        if (!level.setBlockAndUpdate(pos, remaining == 1 ? Blocks.AIR.defaultBlockState() : state.setValue(STABILITY, remaining - 1))) return InteractionResult.FAIL;
        give(player, new ItemStack(ModItems.ARCANE_ESSENCE.get(), MatterConfig.MANUAL_OUTPUT.get()));
        player.sendOverlayMessage(Component.translatable("message.arcane_matter.stability", remaining - 1, MatterConfig.STABILITY.get()));
        return InteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.EMPTY_VESSEL.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!MatterConfig.CONFINEMENT_ENABLED.get()) return InteractionResult.FAIL;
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
