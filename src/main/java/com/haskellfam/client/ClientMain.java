package com.haskellfam.client;

import com.haskellfam.item.XpGemHold;
import com.haskellfam.item.XpGemItem;
import com.haskellfam.registry.SculkCreatures;
import com.haskellfam.registry.Sinks;
import com.haskellfam.registry.Soulballs;
import com.haskellfam.registry.XpObelisks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.EntityHitResult;

public final class ClientMain implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EchoCompassOutlines.register();
        OrePulse.register();
        BlockEntityRendererRegistry.register(XpObelisks.BLOCK_ENTITY, XpObeliskRenderer::new);
        EntityRendererRegistry.register(Soulballs.PROJECTILE, ThrownItemRenderer::new);
        EntityRendererRegistry.register(SculkCreatures.MITE, SculkRenderer::mite);
        EntityRendererRegistry.register(SculkCreatures.WALKER, SculkRenderer::walker);
        MenuScreens.register(Sinks.MENU, SinkScreen::new);
        MenuScreens.register(XpObelisks.MENU, XpObeliskScreen::new);
        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> minecraft.getSoundManager()
                .addListener((sound, event, range) -> EchoGlassesPulses.onSound(sound)));
        ClientTickEvents.START_CLIENT_TICK.register(ClientMain::updateXpGemHold);
        ClientPreAttackCallback.EVENT.register((minecraft, player, clicks) -> {
            if (player.isSpectator() || !(player.getMainHandItem().getItem() instanceof XpGemItem)
                    || (minecraft.hitResult instanceof EntityHitResult hit && XpGemItem.canGiftTo(player, hit.getEntity()))) {
                return false;
            }
            if (clicks > 0) {
                player.sendOverlayMessage(XpGemItem.withBalance(
                        player.getMainHandItem(), Component.translatable(XpGemItem.NO_TARGET)));
            }
            return true;
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("haskellfam", "echo_glasses_pulses"),
                (graphics, delta) -> EchoGlassesPulses.draw(Minecraft.getInstance(), graphics));
    }

    private static void updateXpGemHold(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        XpGemHold hold = ((XpGemHold.Access) player).haskellfam$getXpGemHold();
        if (!minecraft.options.keyUse.isDown()) {
            hold.reset();
        } else if (!hold.checkMode(player.isShiftKeyDown())
                && player.isUsingItem() && player.getUseItem().getItem() instanceof XpGemItem
                && minecraft.gameMode != null) {
            minecraft.gameMode.releaseUsingItem(player);
        }
    }
}
