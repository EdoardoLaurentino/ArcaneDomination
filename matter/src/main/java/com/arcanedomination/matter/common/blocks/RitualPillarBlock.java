package com.arcanedomination.matter.common.blocks;
import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import com.arcanedomination.matter.common.blockentities.RitualPillarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
public final class RitualPillarBlock extends RenderingBaseEntityBlock {
    // 0 empty, 1..4 partial, 5..8 complete.
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, 8);
    public RitualPillarBlock(Properties props) { super(props); registerDefaultState(stateDefinition.any().setValue(COLOR, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(COLOR); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new RitualPillarBlockEntity(pos,state); }
    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof RitualPillarBlockEntity pillar) return pillar.deposit(player,stack);
        return InteractionResult.FAIL;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RitualPillarBlockEntity pillar) pillar.withdraw(player);
        return InteractionResult.SUCCESS;
    }
}
