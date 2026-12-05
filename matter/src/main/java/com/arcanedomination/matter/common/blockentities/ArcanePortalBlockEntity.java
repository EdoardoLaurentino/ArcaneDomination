package com.arcanedomination.matter.common.blockentities;
import com.arcanedomination.matter.common.registries.minecraft.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Render anchor only. No ticking or additional persistent state. */
public final class ArcanePortalBlockEntity extends BlockEntity {
    public ArcanePortalBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntityTypes.ARCANE_PORTAL.get(),pos,state); }
}
