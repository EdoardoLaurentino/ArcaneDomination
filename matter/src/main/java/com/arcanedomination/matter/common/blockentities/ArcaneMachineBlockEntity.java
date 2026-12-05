package com.arcanedomination.matter.common.blockentities;

import com.arcanedomination.core.common.blockentities.base.ContentContainerBlock;
import com.arcanedomination.matter.config.MatterConfig;
import com.arcanedomination.matter.config.MaterialRules;
import com.arcanedomination.core.common.blockentities.base.IOResourceHandler;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.matter.common.blocks.ArcaneMachineBlock;
import com.arcanedomination.matter.common.menus.ArcaneMachineMenu;
import com.arcanedomination.matter.common.registries.minecraft.ModBlockEntityTypes;
import com.arcanedomination.matter.common.registries.minecraft.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import com.arcanedomination.matter.common.blocks.ArcanePortalBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import com.arcanedomination.core.common.blockentities.base.SidedItemPort;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;

public final class ArcaneMachineBlockEntity extends BlockEntity implements ContentContainerBlock<PositionContent>, com.arcanedomination.core.common.magic.ArcaneInspectable {
    public static final TagKey<Item> DUPLICABLE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("arcane_matter", "duplicable_ores"));
    public static final TagKey<Item> RARE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("arcane_matter", "rare_ores"));
    public static final TagKey<Item> MEDIUM = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("arcane_matter", "medium_ores"));
    private final FluidOutputTank fluidOutput = new FluidOutputTank();
    private final class FluidOutputTank extends net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler {
        FluidOutputTank() { super(1,16000); }
        @Override public int insert(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext tx) { return 0; }
        @Override protected void onContentsChanged(int index, net.neoforged.neoforge.fluids.FluidStack previous) { setChanged(); }
        public int produce(net.neoforged.neoforge.transfer.fluid.FluidResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext tx) { return super.insert(0,resource,amount,tx); }
    }
    public net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> fluidPort() { return fluid() ? fluidOutput : null; }
    public int fluidAmount() { return fluidOutput.getAmountAsInt(0); }
    public boolean voidFluidOutput() {
        if (!fluid() || level == null || level.isClientSide() || fluidAmount() == 0) return false;
        int amount = fluidAmount();
        try (Transaction tx = Transaction.openRoot()) {
            if (fluidOutput.extract(0, fluidOutput.getResource(0), amount, tx) != amount) return false;
            tx.commit();
        }
        setChanged();
        return true;
    }
    private int progress;
    private long lastCycleTick = Long.MIN_VALUE;
    private final SimpleEnergyHandler battery = new SimpleEnergyHandler(capacityForState()) {
        @Override protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            ArcaneMachineBlockEntity.this.setChanged();
        }
    };
    private final IOResourceHandler items = new IOResourceHandler(3, 2) {
        @Override protected void onContentsChanged(int index, @NonNull ItemStack previous) {
            if (index == 0 || (index == 1 && extractor())) progress = 0;
            ArcaneMachineBlockEntity.this.setChanged();
        }
        @Override public long getCapacityAsLong(int index, ItemResource resource) {
            return index == 0 ? Math.min(1L, super.getCapacityAsLong(index, resource)) : index == 1 && extractor() ? Math.min(upgradeLimit(), super.getCapacityAsLong(index, resource)) : super.getCapacityAsLong(index, resource);
        }
        @Override public int insert(int index, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext tx) {
            if (index == 0) amount = Math.min(amount, Math.max(0, 1 - getAmountAsInt(0)));
            if (index == 1 && extractor()) amount = Math.min(amount, Math.max(0, upgradeLimit() - getAmountAsInt(1)));
            return amount == 0 ? 0 : super.insert(index, resource, amount, tx);
        }
        @Override public boolean isValid(int index, ItemResource resource) {
            if (resource.isEmpty()) return false;
            // Internal insertOutput uses this validator too; public insertion and GUI still reject output slots.
            if (index == 2) return extractor() ? resource.toStack(1).is(ModItems.ARCANE_ESSENCE.get()) : !fluid() && validPrimary(resource.toStack(1));
            return index == 0 ? validPrimary(resource.toStack(1)) :
                index == 1 && (extractor() ? upgradeLimit() > 0 && resource.toStack(1).is(ModItems.SPEED_UPGRADE.get()) : resource.toStack(1).is(ModItems.ARCANE_ESSENCE.get()));
        }
    };
    public ArcaneMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.ARCANE_MACHINE.get(), pos, state);
    }
    private int capacityForState() {
        // Client instances may be created before server config synchronization.
        if (!MatterConfig.SPEC.isLoaded()) return 20000;
        return extractor() ? MatterConfig.EXTRACTOR_CAPACITY.get() : gem() ? MatterConfig.GEM_CAPACITY.get() : fluid() ? MatterConfig.FLUID_CAPACITY.get() : MatterConfig.DUPLICATOR_CAPACITY.get();
    }
    private final int configuredCapacity = capacityForState();
    public int capacity() { return configuredCapacity; }
    public boolean extractor() { return getBlockState().getBlock() instanceof ArcaneMachineBlock machine && machine.extractor(); }
    public static boolean allowedOre(ItemStack stack) {
        return MaterialRules.allowed(stack);
    }
    public ArcaneMachineBlock.Kind kind() { return getBlockState().getBlock() instanceof ArcaneMachineBlock machine ? machine.kind() : ArcaneMachineBlock.Kind.INGOT; }
    public boolean gem() { return kind()==ArcaneMachineBlock.Kind.GEM; }
    public boolean fluid() { return kind()==ArcaneMachineBlock.Kind.FLUID; }
    private boolean validBucket(ItemStack stack) {
        if (!(stack.getItem() instanceof net.minecraft.world.item.BucketItem bucket) || stack.getItem() instanceof net.minecraft.world.item.MobBucketItem || bucket.getContent() == net.minecraft.world.level.material.Fluids.EMPTY) return false;
        String id=net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(bucket.getContent()).toString();
        return MatterConfig.SPEC.isLoaded() ? MatterConfig.FLUID_ALLOWED.get().contains(id) : id.equals("minecraft:water") || id.equals("minecraft:lava");
    }
    public boolean validPrimary(ItemStack stack) {
        if(extractor()) return stack.is(ModItems.CONFINED_PORTAL.get());
        if(fluid()) return validBucket(stack);
        if(gem()) return MaterialRules.allowedGem(stack);
        return allowedOre(stack);
    }
    public int essenceCost() {
        if (extractor() || items.getResource(0).isEmpty()) return 0;
        if(gem()) return MatterConfig.GEM_ESSENCE.get();
        if(fluid()) return MatterConfig.FLUID_ESSENCE.get();
        ItemStack stack = items.getResource(0).toStack(1);
        return MaterialRules.essenceCost(stack, stack.is(RARE) ? MatterConfig.RARE_COST.get() : stack.is(MEDIUM) ? MatterConfig.MEDIUM_COST.get() : MatterConfig.COMMON_COST.get());
    }
    public int energyCost() { return extractor() ? MatterConfig.EXTRACTOR_FE.get() : gem() ? MatterConfig.GEM_FE.get() : fluid() ? MatterConfig.FLUID_FE.get() : MatterConfig.DUPLICATOR_FE.get() * essenceCost(); }
    public int upgradeLimit() { return MatterConfig.SPEC.isLoaded() ? MatterConfig.SPEED_UPGRADE_LIMIT.get() : 8; }
    public int speedUpgrades() {
        return extractor() && !items.getResource(1).isEmpty() && items.getResource(1).toStack(1).is(ModItems.SPEED_UPGRADE.get())
            ? Math.min(upgradeLimit(), items.getAmountAsInt(1)) : 0;
    }
    public int cycleTicks() {
        if (extractor()) return Math.max(1, (int)Math.ceil(MatterConfig.EXTRACTOR_TICKS.get() / Math.pow(MatterConfig.SPEED_UPGRADE_FACTOR.get(), speedUpgrades())));
        return gem() ? MatterConfig.GEM_TICKS.get() : fluid() ? MatterConfig.FLUID_TICKS.get() : MatterConfig.DUPLICATOR_TICKS.get();
    }
    @Override public Component arcaneInspection(BlockState state) {
        return Component.translatable("message.arcane_matter.inspect_machine", getDisplayName(), energy(), capacity(), Math.min(100, progress()*100/cycleTicks()));
    }
    public int progress() { return progress; }
    public int energy() { return battery.getAmountAsInt(); }
    public SimpleEnergyHandler battery() { return battery; }
    private int receiveLimit() {
        if (!MatterConfig.SPEC.isLoaded()) return 100;
        return extractor() ? MatterConfig.EXTRACTOR_RECEIVE.get() : gem() ? MatterConfig.GEM_RECEIVE.get() : fluid() ? MatterConfig.FLUID_RECEIVE.get() : MatterConfig.DUPLICATOR_RECEIVE.get();
    }
    private final net.neoforged.neoforge.transfer.energy.EnergyHandler energyInput =
        new net.neoforged.neoforge.transfer.energy.LimitingEnergyHandler(battery, receiveLimit(), 0);
    public net.neoforged.neoforge.transfer.energy.EnergyHandler energyInput() { return energyInput; }
    public IOResourceHandler items() { return items; }
    private final ResourceHandler<ItemResource> extractorPort = new SidedItemPort(items, 2, 0);
    private final ResourceHandler<ItemResource> duplicatorPort = new SidedItemPort(items, 2, 0, 1);
    private final ResourceHandler<ItemResource> outputPort = new SidedItemPort(items, 2);
    public ResourceHandler<ItemResource> automationItems(Direction side) {
        if (side == null || side == Direction.DOWN) return outputPort;
        return extractor() ? extractorPort : duplicatorPort;
    }
    private BlockPos adjacentPortal() {
        if (level == null) return null;
        for (Direction side : Direction.values()) {
            BlockPos pos = worldPosition.relative(side);
            if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof ArcanePortalBlock) return pos;
        }
        return null;
    }
    public void tick() {
        if (level == null || level.isClientSide()) return;
        if (!(extractor() ? MatterConfig.EXTRACTOR_ENABLED.get() : gem() ? MatterConfig.GEM_ENABLED.get() : fluid() ? MatterConfig.FLUID_ENABLED.get() : MatterConfig.DUPLICATOR_ENABLED.get())) return;
        var source = items.getResource(0);
        boolean contained = !source.isEmpty() && validPrimary(source.toStack(1)) && (!extractor() || MatterConfig.CONFINED_ENABLED.get());
        BlockPos naturalPortal = extractor() && !contained && MatterConfig.ADJACENT_ENABLED.get() ? adjacentPortal() : null;
        if (!contained && naturalPortal == null) {
            if (progress != 0) { progress = 0; setChanged(); }
            return;
        }
        int essence = essenceCost(), fe = energyCost();
        if (!extractor() && (items.getResource(1).isEmpty() ||
                !items.getResource(1).toStack(1).is(ModItems.ARCANE_ESSENCE.get()) || items.getAmountAsInt(1) < essence)) return;
        long now = level.getGameTime();
        if (lastCycleTick == now) return;
        lastCycleTick = now;
        int duration = cycleTicks();
        // Difference of cumulative costs: exact total, including non-divisible FE/t.
        int next = Math.min(duration, progress + 1);
        int tickFe = (int)(((long)fe * next) / duration - ((long)fe * Math.min(progress,duration)) / duration);
        if (battery.getAmountAsInt() < tickFe) return;
        if (next < duration) {
            try (Transaction tx = Transaction.openRoot()) {
                if (tickFe > 0 && battery.extract(tickFe, tx) != tickFe) return;
                tx.commit();
            }
            progress = next;
            setChanged();
            return;
        }
        var result = extractor() ? ItemResource.of(new ItemStack(ModItems.ARCANE_ESSENCE.get())) : source;
        try (Transaction tx = Transaction.openRoot()) {
            if (!extractor()) {
                if (items.extract(1, items.getResource(1), essence, tx) != essence) return;
            }
            if (tickFe > 0 && battery.extract(tickFe, tx) != tickFe) return;
            if(fluid()) {
                var bucket=(net.minecraft.world.item.BucketItem)source.toStack(1).getItem();
                var resource=net.neoforged.neoforge.transfer.fluid.FluidResource.of(new net.neoforged.neoforge.fluids.FluidStack(bucket.getContent(),1000));
                int output=MatterConfig.FLUID_OUTPUT.get();
                if(fluidOutput.produce(resource,output,tx)!=output) return;
            } else {
                int output = extractor() ? MatterConfig.EXTRACTOR_OUTPUT.get() : gem() ? MatterConfig.GEM_OUTPUT.get() : MatterConfig.DUPLICATOR_OUTPUT.get();
                if (items.insertOutput(result, output, tx) != output) return;
            }
            if (naturalPortal != null) {
                BlockState portal = level.getBlockState(naturalPortal);
                if (!(portal.getBlock() instanceof ArcanePortalBlock)) return;
                int stability = ArcanePortalBlock.usableStability(portal);
                BlockState nextPortalState = stability == 1 ? Blocks.AIR.defaultBlockState() : portal.setValue(ArcanePortalBlock.STABILITY, stability - 1);
                if (!level.setBlockAndUpdate(naturalPortal, nextPortalState)) return;
            }
            tx.commit();
        }
        progress = 0;
        setChanged();
    }
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("progress_energy_version", 1);
        output.putInt("progress_duration", cycleTicks());
        output.putInt("progress_energy_cost", energyCost());
        output.putChild("inventory", items);
        output.putChild("battery", battery);
        if(fluid()) output.putChild("fluid_output",fluidOutput);
    }
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild("inventory", items);
        input.readChild("battery", battery);
        if(fluid()) input.readChild("fluid_output",fluidOutput);
        progress = input.getIntOr("progress_energy_version", 0) == 1
            && input.getIntOr("progress_duration", -1) == cycleTicks()
            && input.getIntOr("progress_energy_cost", -1) == energyCost()
            ? Math.max(0, Math.min(cycleTicks()-1, input.getIntOr("progress", 0))) : 0;
    }
    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide()) Containers.dropContents(level, pos, items.copyToList());
    }
    @Override public Component getDisplayName() {
        return Component.translatable(extractor() ? "block.arcane_matter.arcane_extractor" : gem() ? "block.arcane_matter.gem_duplicator" : fluid() ? "block.arcane_matter.fluid_duplicator" : "block.arcane_matter.arcane_duplicator");
    }
    @Override public PositionContent createContent(ServerPlayer player) { return new PositionContent(getBlockPos()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new ArcaneMachineMenu(id, inv, this); }
}
