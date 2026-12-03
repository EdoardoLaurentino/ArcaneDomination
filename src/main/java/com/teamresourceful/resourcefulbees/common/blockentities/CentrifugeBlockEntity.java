package com.teamresourceful.resourcefulbees.common.blockentities;


import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import com.teamresourceful.resourcefulbees.common.blockentities.base.ContentContainerBlock;
import com.teamresourceful.resourcefulbees.common.blockentities.base.GUISyncedBlockEntity;
import com.teamresourceful.resourcefulbees.common.blockentities.base.IOResourceHandler;
import com.teamresourceful.resourcefulbees.common.blocks.CentrifugeBlock;
import com.teamresourceful.resourcefulbees.common.components.TankData;
import com.teamresourceful.resourcefulbees.common.menus.CentrifugeMenu;
import com.teamresourceful.resourcefulbees.common.menus.content.PositionContent;
import com.teamresourceful.resourcefulbees.common.recipes.centrifuge.CentrifugeRecipe;
import com.teamresourceful.resourcefulbees.common.recipes.centrifuge.outputs.FluidOutput;
import com.teamresourceful.resourcefulbees.common.recipes.centrifuge.outputs.ItemOutput;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModBlockEntityTypes;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.*;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class CentrifugeBlockEntity extends GUISyncedBlockEntity implements GeoBlockEntity, ContentContainerBlock<PositionContent> {

    private static final RawAnimation ROT_360 = RawAnimation.begin().thenPlay("animation.centrifuge.360");
    private static final RawAnimation ROT_45 = RawAnimation.begin().thenPlay("animation.centrifuge.45");
    private static final RawAnimation ROT_90 = RawAnimation.begin().thenPlay("animation.centrifuge.90");
    private static final RawAnimation ROT_135 = RawAnimation.begin().thenPlay("animation.centrifuge.135");
    private static final RawAnimation ROT_180 = RawAnimation.begin().thenPlay("animation.centrifuge.180");
    private static final RawAnimation ROT_225 = RawAnimation.begin().thenPlay("animation.centrifuge.225");
    private static final RawAnimation ROT_270 = RawAnimation.begin().thenPlay("animation.centrifuge.270");
    private static final RawAnimation ROT_315 = RawAnimation.begin().thenPlay("animation.centrifuge.315");

    private static final int SLOTS = 13;
    private static final int TANKS = 6;
    private static final int TANK_CAPACITY = 32000;

    private final CentrifugeItemResourceHandler inventory = new CentrifugeItemResourceHandler();
    private final CentrifugeFluidResourceHandler tank = new CentrifugeFluidResourceHandler();

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    private boolean firstCheck = true;
    private List<ItemStackTemplate> pendingItems;
    private List<FluidStackTemplate> pendingFluids;

    private CentrifugeRecipe cachedRecipe;
    private int rotations = 0;
    private List<TankData> tankData = Collections.nCopies(TANKS, TankData.EMPTY);

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.BASIC_CENTRIFUGE_ENTITY.get(), pos, state);
    }

    public List<TankData> tankData() {
        return tankData;
    }

    public List<TankData> createTankDataPatch() {
        var list = new ArrayList<TankData>();
        for (int i = 0; i < tank.size(); i++) {
            list.add(new TankData(tank.fluidStack(i), tank.getCapacity()));
        }
        return list;
    }

    @Override
    public DataComponentPatch getSyncData() {
        return DataComponentPatch.builder()
                .set(ModDataComponents.MULTI_TANK_DATA.get(), createTankDataPatch())
                .build();
    }

    @Override
    public <Data> void setSyncData(DataComponentType<Data> type, Optional<Data> data) {
        if (type == ModDataComponents.MULTI_TANK_DATA.get()) {
            data.ifPresent(data1 -> tankData = (List<TankData>) data1);
        }
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        tankData = components.getOrDefault(ModDataComponents.MULTI_TANK_DATA.get(), TankData.EMPTY_LIST);
        inventory.fromContainerContents(components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NonNull Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.MULTI_TANK_DATA.get(), createTankDataPatch());
        components.set(DataComponents.CONTAINER, inventory.toContainerContents());
    }

    @Override
    public void removeComponentsFromTag(@NonNull ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("multi_tank_data");
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("rotations", rotations);
        output.putChild("items", inventory);
        output.putChild("fluids", tank);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        rotations = input.getIntOr("rotations", 0);
        input.readChild("items", inventory);
        input.readChild("fluids", tank);
    }

    private void updateCachedRecipe() {
        if (!(level instanceof ServerLevel serverLevel)) {
            cachedRecipe = null;
            return;
        }
        firstCheck = false;
        var tempRecipe = CentrifugeRecipe.getRecipe(serverLevel, inventory.getResource(0).toStack(inventory.getAmountAsInt(0)));
        CentrifugeRecipe next = tempRecipe.map(holder -> holder.value()).orElse(null);
        if (next != cachedRecipe) {
            rotations = 0;
            pendingItems = null;
            pendingFluids = null;
        }
        cachedRecipe = next;
        BlockState state = getBlockState();
        BlockState updated = state.setValue(CentrifugeBlock.USABLE, next != null);
        if (rotations == 0 && pendingItems == null && next == null) {
            updated = updated.setValue(CentrifugeBlock.ROTATION, 1);
        }
        if (updated != state) level.setBlockAndUpdate(getBlockPos(), updated);
    }

    /**
     * This method is the method used by other blocks to activate this block, this block does not start to initiate any of the processing itself.
     */
    public int use() {
        if (!(level instanceof ServerLevel)) return getBlockState().getValue(CentrifugeBlock.ROTATION);
        if (!canProcess()) return getBlockState().getValue(CentrifugeBlock.ROTATION);
        BlockState state = getBlockState();
        if (pendingItems != null || rotations >= cachedRecipe.getRotations()) {
            if (finishRecipe()) updateRotation(1);
            return getBlockState().getValue(CentrifugeBlock.ROTATION);
        }
        if (state.getValue(CentrifugeBlock.ROTATION) == 8) rotations++;
        setChanged();
        if (rotations >= cachedRecipe.getRotations()) {
            if (finishRecipe()) updateRotation(1);
        } else {
            updateRotation(state.cycle(CentrifugeBlock.ROTATION).getValue(CentrifugeBlock.ROTATION));
        }
        return getBlockState().getValue(CentrifugeBlock.ROTATION);
    }

    private void updateRotation(int rotation) {
        BlockState state = getBlockState();
        if (level != null && state.getValue(CentrifugeBlock.ROTATION) != rotation) {
            level.setBlockAndUpdate(getBlockPos(), state.setValue(CentrifugeBlock.ROTATION, rotation));
        }
    }

    private boolean canProcess() {
        if (firstCheck) updateCachedRecipe();
        return cachedRecipe != null && inventory.getAmountAsInt(0) >= cachedRecipe.inputAmount();
    }

    private boolean finishRecipe() {
        if (cachedRecipe == null || !(level instanceof ServerLevel serverLevel)) return false;
        CentrifugeRecipe recipe = cachedRecipe;
        if (pendingItems == null) {
            pendingItems = recipe.itemOutputs().stream().limit(3)
                    .filter(output -> serverLevel.getRandom().nextDouble() < output.chance())
                    .map(CentrifugeRecipe.Output::getRandomResult).map(ItemOutput::template).toList();
            pendingFluids = recipe.fluidOutputs().stream().limit(3)
                    .filter(output -> serverLevel.getRandom().nextDouble() < output.chance())
                    .map(CentrifugeRecipe.Output::getRandomResult).map(FluidOutput::fluid).toList();
        }
        // One atomic transaction: never consume input if any output cannot fit.
        try (Transaction transaction = Transaction.openRoot()) {
            if (inventory.extract(0, inventory.getResource(0), recipe.inputAmount(), transaction) != recipe.inputAmount()) return false;
            for (ItemStackTemplate output : pendingItems) {
                if (inventory.insertOutput(ItemResource.of(output), output.count(), transaction) != output.count()) return false;
            }
            for (FluidStackTemplate output : pendingFluids) {
                if (tank.internalInsert(FluidResource.of(output), output.amount(), transaction) != output.amount()) return false;
            }
            transaction.commit();
        }
        rotations = 0;
        pendingItems = null;
        pendingFluids = null;
        updateCachedRecipe();
        setChanged();
        serverLevel.playSound(null, this.worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS);
        return true;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return CommonComponents.EMPTY;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncID, @NotNull Inventory inventory, @NotNull Player player) {
        return new CentrifugeMenu(syncID, inventory, this);
    }

    //region Animation
    protected PlayState animationPredicate(AnimationTest<GeoAnimatable> animatable) {
        if (getLevel() != null) {
            RawAnimation animation = switch (getBlockState().getValue(CentrifugeBlock.ROTATION)) {
                case 2 -> ROT_45;
                case 3 -> ROT_90;
                case 4 -> ROT_135;
                case 5 -> ROT_180;
                case 6 -> ROT_225;
                case 7 -> ROT_270;
                case 8 -> ROT_315;
                default -> ROT_360;
            };
            animatable.controller().setAnimation(animation);
        }
        return PlayState.PAUSE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this::animationPredicate));
    }

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }
    //endregion

    @Override
    public PositionContent createContent(ServerPlayer player) {
        return new PositionContent(getBlockPos());
    }

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
        if (this.level != null) {
            Containers.dropContents(this.level, pos, this.inventory.copyToList());
            //todo can/should we drop fluid contents too?
        }
    }

    public CentrifugeItemResourceHandler itemResourceHandler() {
        return this.inventory;
    }

    public CentrifugeFluidResourceHandler tank() {
        return this.tank;
    }

    public class CentrifugeItemResourceHandler extends IOResourceHandler {

        public CentrifugeItemResourceHandler() {
            super(SLOTS, 1);
        }

        @Override
        protected void onContentsChanged(int index, @NonNull ItemStack previousContents) {
            CentrifugeBlockEntity.this.setChanged();
            if (index == 0) firstCheck = true;
        }

        public boolean isFull() {
            return stacks.stream().noneMatch(ItemStack::isEmpty);
        }
    }

    public class CentrifugeFluidResourceHandler extends FluidStacksResourceHandler {

        public CentrifugeFluidResourceHandler() {
            super(TANKS, TANK_CAPACITY);
        }

        @Override
        public int insert(@NonNull FluidResource resource, int amount, @NonNull TransactionContext transaction) {
            return 0;
        }

        public int internalInsert(FluidResource resource, int amount, TransactionContext context) {
            return super.insert(resource, amount, context);
        }

        @Override
        protected void onContentsChanged(int index, @NonNull FluidStack previousContents) {
            CentrifugeBlockEntity.this.setChanged();
            sendToListeningPlayers();
        }

        public boolean isFull() {
            return stacks.stream().noneMatch(FluidStack::isEmpty);
        }

        public FluidStack fluidStack(int index) {
            return stacks.get(index);
        }

        public int getCapacity() {
            return capacity;
        }
    }
}
