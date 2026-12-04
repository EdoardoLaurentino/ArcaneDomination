package com.arcanedomination.core.common.codex;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

public final class CodexItem extends Item {
    public CodexItem(Properties properties) { super(properties); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) com.arcanedomination.core.client.codex.CodexScreen.open();
        return InteractionResult.SUCCESS;
    }
}
