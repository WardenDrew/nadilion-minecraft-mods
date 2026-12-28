package com.nadilion.echoitems.client;

import com.nadilion.echoitems.EchoCompass.Carriers;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public final class NadilionEchoItemsClient implements ClientModInitializer {
    private static final Carriers EMPTY = new Carriers(Set.of());
    private static Carriers carriers = EMPTY;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Carriers.TYPE, (payload, context) -> carriers = payload);
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> carriers = EMPTY);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (stack.is(Items.RECOVERY_COMPASS)) {
                lines.add(Component.translatable("item.ndln_echoitems.echo_compass.hint").withStyle(ChatFormatting.GRAY));
            }
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> minecraft.getSoundManager()
                .addListener((sound, event, range) -> EchoGlassesPulses.onSound(sound)));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("ndln_echoitems", "echo_glasses_pulses"),
                (graphics, delta) -> EchoGlassesPulses.draw(Minecraft.getInstance(), graphics));
        OrePulse.register();
    }

    public static boolean outlines(Player viewer, Entity entity) {
        return carriers.outlines(viewer, entity);
    }
}
