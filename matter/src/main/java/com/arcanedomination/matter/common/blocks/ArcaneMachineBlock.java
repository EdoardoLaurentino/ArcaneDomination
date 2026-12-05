package com.arcanedomination.matter.common.blocks;

import com.arcanedomination.matter.common.blockentities.ArcaneMachineBlockEntity;
import com.arcanedomination.matter.common.registries.minecraft.ModBlockEntityTypes;
import com.arcanedomination.core.common.blocks.base.MenuBlock;
import com.arcanedomination.core.common.blocks.base.RenderingBaseEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ArcaneMachineBlock extends RenderingBaseEntityBlock implements MenuBlock {
    public enum Kind { EXTRACTOR, INGOT, GEM, FLUID }
    private final Kind kind;
    public ArcaneMachineBlock(Properties properties, boolean extractor) {
        this(properties, extractor ? Kind.EXTRACTOR : Kind.INGOT);
    }
    public ArcaneMachineBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcaneMachineBlockEntity(pos, state);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntityTypes.ARCANE_MACHINE.get(), ArcaneMachineBlockEntity::tick);
    }
    @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return MenuBlock.super.useWithoutItem(state, level, pos, player, hit);
    }
    public Kind kind() { return kind; }
    public boolean extractor() { return kind == Kind.EXTRACTOR; }
}
