package com.haskellfam.client;

import com.haskellfam.item.EchoCompass.Carriers;
import java.util.Set;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public final class EchoCompassOutlines {
    private static final Carriers EMPTY = new Carriers(Set.of());
    private static Carriers carriers = EMPTY;

    private EchoCompassOutlines() {
    }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Carriers.TYPE, (payload, context) -> carriers = payload);
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> carriers = EMPTY);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (stack.is(Items.RECOVERY_COMPASS)) {
                lines.add(Component.translatable("item.haskellfam.echo_compass.hint").withStyle(ChatFormatting.GRAY));
            }
        });
    }

    public static boolean outlines(Player viewer, Entity entity) {
        return carriers.outlines(viewer, entity);
    }
}
