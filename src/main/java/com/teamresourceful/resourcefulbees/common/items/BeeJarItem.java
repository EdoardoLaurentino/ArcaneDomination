package com.teamresourceful.resourcefulbees.common.items;

import com.teamresourceful.resourcefulbees.common.components.JarOccupant;
import com.teamresourceful.resourcefulbees.common.components.ApiaryOccupant;
import com.teamresourceful.resourcefulbees.api.compat.BeeCompat;
import com.teamresourceful.resourcefulbees.common.blockentities.ApiaryBlockEntity;
import com.teamresourceful.resourcefulbees.common.blockentities.TieredBeehiveBlockEntity;
import com.teamresourceful.resourcefulbees.common.entities.entity.ResourcefulBee;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.teamresourceful.resourcefulbees.common.lib.constants.translations.ItemTranslations;
import com.teamresourceful.resourcefulbees.common.lib.util.EntityUtils;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModDataComponents;
import com.teamresourceful.resourcefulbees.common.registries.minecraft.ModItems;
import com.teamresourceful.resourcefullib.common.color.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class BeeJarItem extends Item {
    public BeeJarItem(Properties properties) {
        super(properties.component(ModDataComponents.JAR_BEE, JarOccupant.EMPTY));
    }

    public static boolean isFilled(ItemStack stack) {
        return stack.has(ModDataComponents.JAR_BEE) && !occupantFrom(stack).equals(JarOccupant.EMPTY);
    }

    public static boolean hasEntityData(ItemStack stack) {
        return isFilled(stack) && occupantFrom(stack).entityData().isPresent();
    }

    public static JarOccupant occupantFrom(ItemStack stack) {
        return stack.get(ModDataComponents.JAR_BEE);
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null) {
            ItemStack stack = context.getItemInHand();
            Level level = context.getLevel();
            if (level.isClientSide() || !isFilled(stack)) return InteractionResult.FAIL;
            return spawnOccupant(context, stack, level, player);
        }
        return InteractionResult.PASS;
    }

    public static boolean isEmptyJar(ItemStack stack) {
        return stack.is(ModItems.BEE_JAR.get()) && !isFilled(stack);
    }

    // Server-side only. Validate before changing either the hive or the jar.
    public static boolean insertIntoHive(ItemStack stack, BlockEntity target, Player player) {
        if (target.getLevel() == null || target.getLevel().isClientSide() || !isFilled(stack)) return false;
        if (target instanceof ApiaryBlockEntity apiary) {
            if (!apiary.hasSpace()) return false;
        } else if (target instanceof TieredBeehiveBlockEntity nest) {
            if (nest.isFull()) return false;
        } else return false;

        Entity entity = getEntity(stack, target.getLevel(), target.getBlockPos());
        if (!(entity instanceof Bee bee) || !(entity instanceof BeeCompat compat)) return false;
        bee.setPersistenceRequired();
        bee.setNoGravity(false);
        bee.setHivePos(target.getBlockPos());
        if (target instanceof ApiaryBlockEntity apiary) {
            if (!(bee instanceof ResourcefulBee resourceful) || !apiary.isAllowedBee(resourceful)) return false;
            apiary.storeBee(ApiaryOccupant.of(bee, compat, apiary, false));
        } else if (target instanceof TieredBeehiveBlockEntity nest) {
            int before = nest.getOccupantCount();
            nest.addOccupant(bee);
            if (nest.getOccupantCount() <= before) return false;
        }
        if (!player.isCreative()) {
            stack.shrink(1);
            giveJar(player, new ItemStack(ModItems.BEE_JAR.get()));
        }
        target.setChanged();
        return true;
    }

    public static boolean extractFromHive(BlockEntity target, int index, Player player) {
        if (target.getLevel() == null || target.getLevel().isClientSide() || index < 0) return false;
        ItemStack empty = player.containerMenu.getCarried();
        if (!isEmptyJar(empty)) {
            empty = ItemStack.EMPTY;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack candidate = player.getInventory().getItem(i);
                if (isEmptyJar(candidate)) { empty = candidate; break; }
            }
        }
        if (empty.isEmpty()) return false;
        JarOccupant occupant;
        if (target instanceof ApiaryBlockEntity apiary) {
            if (index >= apiary.beeCount()) return false;
            var bee = apiary.getBees().get(index);
            occupant = new JarOccupant(java.util.Optional.of(bee.entityData()), bee.entityData().type(),
                    target.getLevel().getGameTime(), bee.displayName(), bee.color());
            if (!apiary.removeStoredBee(index)) return false;
        } else if (target instanceof TieredBeehiveBlockEntity nest) {
            if (index >= nest.getBees().size()) return false;
            var data = nest.getBees().get(index).toOccupant();
            Entity entity = data.createEntity(target.getLevel(), target.getBlockPos());
            if (!(entity instanceof Bee)) return false;
            occupant = new JarOccupant(java.util.Optional.of(data.entityData()), data.entityData().type(),
                    target.getLevel().getGameTime(), entity.getDisplayName(), EntityUtils.getBeeColorOrDefault(entity));
            nest.getBees().remove(index);
        } else return false;
        ItemStack filled = new ItemStack(ModItems.BEE_JAR.get());
        filled.set(ModDataComponents.JAR_BEE.get(), occupant);
        empty.shrink(1);
        giveJar(player, filled);
        target.setChanged();
        player.getInventory().setChanged();
        return true;
    }

    private static void giveJar(Player player, ItemStack stack) {
        if (!player.addItem(stack)) player.drop(stack, false, Prediction.SERVER_ONLY);
    }

    public static InteractionResult interactWithHive(ItemStack stack, BlockEntity target, Player player) {
        if (target.getLevel() != null && target.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if (insertIntoHive(stack, target, player)) return InteractionResult.SUCCESS;
        player.sendSystemMessage(Component.literal("Cannot insert bee: hive full or incompatible bee."));
        return InteractionResult.FAIL;
    }

    private static InteractionResult spawnOccupant(UseOnContext context, ItemStack stack, Level level, Player player) {
        var pos = context.getClickedPos();
        var relPos = pos.relative(context.getClickedFace());
        var entity = getEntity(stack, level, relPos);
        if (entity != null) {
            if (entity instanceof Mob mob) mob.setPersistenceRequired();
            EntityUtils.setEntityLocationAndAngle(relPos, context.getClickedFace(), entity);
            level.playSound(null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!level.addFreshEntity(entity)) return InteractionResult.FAIL;
        } else return InteractionResult.FAIL;

        if (!player.isCreative()) {
            stack.shrink(1);
            if (!player.addItem(new ItemStack(ModItems.BEE_JAR.get()))) {
                player.drop(new ItemStack(ModItems.BEE_JAR.get()), false, Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static @Nullable Entity getEntity(ItemStack stack, Level level, BlockPos relPos) {
        return BeeJarItem.hasEntityData(stack)
                ? occupantFrom(stack).createEntity(level, relPos)
                : occupantFrom(stack).createEntity(level, EntitySpawnReason.SPAWN_ITEM_USE);
    }


    @Override
    public @NonNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, LivingEntity entity, @NotNull InteractionHand hand) {
        if (entity.level().isClientSide() || !(entity instanceof Bee target) || !entity.isAlive() || isFilled(stack)) {
            return InteractionResult.FAIL;
        }

        createFilledJar(stack, player, target);
        player.setItemInHand(hand, stack);
        player.swing(hand, SwingAnimation.DEFAULT, true);
        entity.level().playSound(null, target, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0F, 1.0F);
        target.discard();
        return InteractionResult.SUCCESS;
    }

    private static void createFilledJar(@NonNull ItemStack stack, @NonNull Player player, Bee target) {
        if (stack.getCount() > 1) {
            ItemStack newJar = ModItems.BEE_JAR.get().getDefaultInstance();
            newJar.set(ModDataComponents.JAR_BEE.get(), JarOccupant.from(target));
            stack.shrink(1);
            if (!player.addItem(newJar)) {
                player.drop(newJar, false, Prediction.SERVER_ONLY);
            }
        } else {
            var jarOccupant = JarOccupant.from(target);
            stack.set(ModDataComponents.JAR_BEE.get(), jarOccupant);
        }
    }

    public static ItemStack createDisplayJar(EntityType<?> id, Color color) {
        ItemStack newJar = ModItems.BEE_JAR.get().getDefaultInstance();
        newJar.set(ModDataComponents.JAR_BEE, JarOccupant.from(id, color));
        return newJar;
    }

    @Override
    public @NonNull Component getName(@NonNull ItemStack stack) {
        MutableComponent name = isFilled(stack) ? ItemTranslations.BEE_JAR_FILLED.copy() : ItemTranslations.BEE_JAR_EMPTY.copy();
        JarOccupant occupant = stack.getOrDefault(ModDataComponents.JAR_BEE, JarOccupant.EMPTY);
        if (occupant == JarOccupant.EMPTY) return name;

        MutableComponent display = occupant.displayName().copy().withStyle(Style.EMPTY.withColor(occupant.color().getOpaqueValue()));

        return name.append(Component.translatable(ItemTranslations.BEE_BOX_ENTITY_NAME, display));
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NonNull ItemStack oldStack, @NonNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}