package com.arcanedomination.core.common.magic;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
public interface ArcaneInspectable {
    Component arcaneInspection(BlockState state);
}
