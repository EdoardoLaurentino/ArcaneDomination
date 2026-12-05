package com.arcanedomination.core.common.blockentities;

import com.arcanedomination.core.common.registries.CreativeGeneratorRegistry;
import com.arcanedomination.core.common.magic.ArcaneInspectable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class InfiniteFluidTankBlockEntity extends BlockEntity implements ArcaneInspectable {
    private FluidResource fluid = FluidResource.EMPTY;
    private long amount;
    private record State(FluidResource fluid, long amount) {}
    private final SnapshotJournal<State> journal = new SnapshotJournal<>() {
        @Override protected State createSnapshot() { return new State(fluid,amount); }
        @Override protected void revertToSnapshot(State snapshot) { fluid=snapshot.fluid(); amount=snapshot.amount(); }
        @Override protected void onRootCommit(State original) { if (!isRemoved()) { setChanged(); if (level != null && !level.isClientSide() && !original.fluid().equals(fluid)) level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3); } }
    };
    private final ResourceHandler<FluidResource> storage = new ResourceHandler<>() {
        private void check(int index) { if(index!=0) throw new IndexOutOfBoundsException(index); }
        @Override public int size() { return 1; }
        @Override public FluidResource getResource(int index) { check(index); return fluid; }
        @Override public long getAmountAsLong(int index) { check(index); return amount; }
        @Override public long getCapacityAsLong(int index, FluidResource resource) { check(index); return Long.MAX_VALUE; }
        @Override public boolean isValid(int index, FluidResource resource) { check(index); return !resource.isEmpty(); }
        @Override public int insert(int index, FluidResource resource, int requested, TransactionContext tx) {
            check(index);
            TransferPreconditions.checkNonEmptyNonNegative(resource,requested);
            if(amount>0 && !fluid.equals(resource)) return 0;
            int accepted=(int)Math.min((long)requested,Long.MAX_VALUE-amount);
            if(accepted==0) return 0;
            journal.updateSnapshots(tx);
            fluid=resource;
            amount+=accepted;
            return accepted;
        }
        @Override public int extract(int index, FluidResource resource, int requested, TransactionContext tx) {
            check(index);
            TransferPreconditions.checkNonEmptyNonNegative(resource,requested);
            if(!fluid.equals(resource)) return 0;
            int extracted=(int)Math.min(amount,(long)requested);
            if(extracted==0) return 0;
            journal.updateSnapshots(tx);
            amount-=extracted;
            if(amount==0) fluid=FluidResource.EMPTY;
            return extracted;
        }
    };
    public InfiniteFluidTankBlockEntity(BlockPos pos,BlockState state) {
        super(CreativeGeneratorRegistry.TANK_ENTITY.get(),pos,state);
    }
    public ResourceHandler<FluidResource> storage() { return storage; }
    @Override public Component arcaneInspection(BlockState state) {
        return Component.translatable("message.arcane_core.infinite_fluid_tank",fluid.isEmpty()?Component.translatable("message.arcane_core.tank_empty"):fluid.getHoverName(),Long.toString(amount));
    }
    @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("amount",amount);
        output.store("fluid",FluidResource.OPTIONAL_CODEC,fluid);
    }
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fluid=input.read("fluid",FluidResource.OPTIONAL_CODEC).orElse(FluidResource.EMPTY);
        amount=fluid.isEmpty()?0:Math.max(0,input.getLongOr("amount",0));
        if(amount==0) fluid=FluidResource.EMPTY;
    }
}
