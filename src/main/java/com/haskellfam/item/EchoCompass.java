package com.haskellfam.item;

import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public final class EchoCompass {
    // Keep the vanilla registry ID so existing stacks, recipes and advancements still work.
    private static final Map<ServerGamePacketListenerImpl, Set<Integer>> sent = new HashMap<>();

    private EchoCompass() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(Carriers.TYPE, Carriers.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(EchoCompass::sync);
        ServerPlayConnectionEvents.DISCONNECT.register((connection, server) -> sent.remove(connection));
    }

    private static boolean holding(Player player) {
        return player.isAlive() && !player.isSpectator() && player.isHolding(Items.RECOVERY_COMPASS);
    }

    private static void sync(MinecraftServer server) {
        var players = server.getPlayerList().getPlayers();
        Map<ServerPlayer, Set<Integer>> visible = new HashMap<>();
        for (ServerPlayer player : players) {
            if (holding(player)) {
                visible.put(player, new HashSet<>());
            }
        }
        if (!visible.isEmpty()) {
            for (ServerPlayer carrier : players) {
                if (!carrier.isAlive() || carrier.isSpectator()
                        || !carrier.getInventory().contains(stack -> stack.is(Items.RECOVERY_COMPASS))) {
                    continue;
                }
                for (ServerPlayer viewer : PlayerLookup.tracking(carrier)) {
                    Set<Integer> ids = visible.get(viewer);
                    if (ids != null && viewer != carrier) {
                        ids.add(carrier.getId());
                    }
                }
            }
        }
        for (ServerPlayer player : players) {
            Set<Integer> ids = visible.getOrDefault(player, Set.of());
            if (!ids.equals(sent.getOrDefault(player.connection, Set.of()))) {
                ServerPlayNetworking.send(player, new Carriers(ids));
                if (ids.isEmpty()) {
                    sent.remove(player.connection);
                } else {
                    sent.put(player.connection, ids);
                }
            }
        }
    }

    public record Carriers(Set<Integer> ids) implements CustomPacketPayload {
        public static final Type<Carriers> TYPE = new Type<>(Identifier.fromNamespaceAndPath("haskellfam", "echo_compass"));
        public static final StreamCodec<ByteBuf, Carriers> CODEC = StreamCodec.composite(
                ByteBufCodecs.collection(HashSet::new, ByteBufCodecs.VAR_INT), Carriers::ids, Carriers::new);

        @Override
        public Type<Carriers> type() {
            return TYPE;
        }

        public boolean outlines(Player viewer, Entity target) {
            return target instanceof Player && viewer != null && target != viewer && holding(viewer)
                    && ids.contains(target.getId());
        }
    }
}
