package com.teamresourceful.resourcefulbees.common.networking.packets.client;

import com.teamresourceful.bytecodecs.base.ByteCodec;
import com.teamresourceful.bytecodecs.base.object.ObjectByteCodec;
import com.teamresourceful.resourcefulbees.common.items.BeeJarItem;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModIdentifier;
import com.teamresourceful.resourcefulbees.common.menus.ApiaryMenu;
import com.teamresourceful.resourcefulbees.common.menus.NestMenu;
import com.teamresourceful.resourcefullib.common.network.Packet;
import com.teamresourceful.resourcefullib.common.network.base.PacketType;
import com.teamresourceful.resourcefullib.common.network.base.ServerboundPacketType;
import com.teamresourceful.resourcefullib.common.network.defaults.CodecPacketType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.Consumer;

public record JarHivePacket(int menuId, int index) implements Packet<JarHivePacket> {
    public static final ServerboundPacketType<JarHivePacket> PACKET_TYPE = new Type();
    @Override public PacketType<JarHivePacket> type() { return PACKET_TYPE; }

    private static final class Type extends CodecPacketType<JarHivePacket> implements ServerboundPacketType<JarHivePacket> {
        private Type() {
            super(ModIdentifier.of("jar_hive"), ObjectByteCodec.create(
                    ByteCodec.VAR_INT.fieldOf(JarHivePacket::menuId),
                    ByteCodec.VAR_INT.fieldOf(JarHivePacket::index), JarHivePacket::new));
        }

        @Override public Consumer<Player> handle(JarHivePacket message) {
            return player -> {
                var menu = player.containerMenu;
                if (menu.containerId != message.menuId || !menu.stillValid(player)) return;
                BlockEntity target;
                if (menu instanceof ApiaryMenu apiary) target = apiary.getEntity();
                else if (menu instanceof NestMenu nest) target = nest.hive();
                else return;
                if (target == null) return;
                boolean success = message.index == -1
                        ? BeeJarItem.insertIntoHive(menu.getCarried(), target, player)
                        : BeeJarItem.extractFromHive(target, message.index, player);
                if (!success) player.sendSystemMessage(Component.literal(
                        message.index == -1 ? "Cannot insert bee: hive full or incompatible bee." : "Cannot extract bee: empty jar required."));
                menu.broadcastChanges();
            };
        }
    }
}
