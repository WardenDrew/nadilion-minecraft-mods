package com.nadilion.soulballs.client;

import com.nadilion.soulballs.NadilionSoulballs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class NadilionSoulballsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(NadilionSoulballs.PROJECTILE, ThrownItemRenderer::new);
    }
}
