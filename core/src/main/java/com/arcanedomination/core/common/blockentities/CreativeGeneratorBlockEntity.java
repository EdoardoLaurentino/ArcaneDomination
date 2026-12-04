package com.arcanedomination.core.common.blockentities;

import com.arcanedomination.core.config.CommonsConfig;
import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import java.util.ArrayList;
import java.util.List;

public final class CreativeGeneratorBlockEntity extends BlockEntity {
    private final int capacity = CommonsConfig.SPEC.isLoaded() ? CommonsConfig.GENERATOR_CAPACITY.get() : 1_000_000;
    private final SimpleEnergyHandler battery = new SimpleEnergyHandler(capacity);
    private final List<BlockCapabilityCache<EnergyHandler, Direction>> neighbors = new ArrayList<>(6);

    public CreativeGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(CreativeGeneratorRegistry.GENERATOR_ENTITY.get(), pos, state);
    }
    public EnergyHandler energy() { return CommonsConfig.SPEC.isLoaded() && CommonsConfig.GENERATOR_ENABLED.get() ? battery : null; }

    @Override public void onLoad() {
        super.onLoad();
        neighbors.clear();
        if (level instanceof ServerLevel server) {
            for (Direction side : Direction.values()) {
                neighbors.add(BlockCapabilityCache.create(Capabilities.Energy.BLOCK, server,
                    worldPosition.relative(side), side.getOpposite(), () -> !isRemoved(), () -> {}));
            }
        }
    }

    public void tick() {
        if (!(level instanceof ServerLevel) || !CommonsConfig.GENERATOR_ENABLED.get()) return;
        int missing = capacity - battery.getAmountAsInt();
        if (missing > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                battery.insert(missing, tx);
                tx.commit();
            }
        }
        for (var cache : neighbors) {
            var target = cache.getCapability();
            if (target == null || target == battery) continue;
            try (Transaction tx = Transaction.openRoot()) {
                int offered = Math.min(CommonsConfig.GENERATOR_OUTPUT.get(), battery.getAmountAsInt());
                if (offered <= 0) continue;
                int accepted = target.insert(offered, tx);
                if (accepted > 0 && battery.extract(accepted, tx) == accepted) tx.commit();
            }
        }
    }
}
