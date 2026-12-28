package com.nadilion.xpstorage.client;

import com.nadilion.xpstorage.item.XpGemHold;
import com.nadilion.xpstorage.item.XpGemItem;
import com.nadilion.xpstorage.registry.XpObelisks;
import com.nadilion.lib.client.gui.ContainerScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.EntityHitResult;

public final class NadilionXpStorageClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(XpObelisks.BLOCK_ENTITY, XpObeliskRenderer::new);
        ContainerScreens.register(XpObelisks.MENU, XpObeliskScreen::new);
        ClientTickEvents.START_CLIENT_TICK.register(NadilionXpStorageClient::updateXpGemHold);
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
    }

    private static void updateXpGemHold(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        XpGemHold hold = ((XpGemHold.Access) player).ndln_xpstorage$getXpGemHold();
        if (!minecraft.options.keyUse.isDown()) {
            hold.reset();
        } else if (!hold.checkMode(player.isShiftKeyDown())
                && player.isUsingItem() && player.getUseItem().getItem() instanceof XpGemItem
                && minecraft.gameMode != null) {
            minecraft.gameMode.releaseUsingItem(player);
        }
    }
}
