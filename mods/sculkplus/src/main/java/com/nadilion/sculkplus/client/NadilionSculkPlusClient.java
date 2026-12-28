package com.nadilion.sculkplus.client;

import com.nadilion.sculkplus.NadilionSculkPlus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class NadilionSculkPlusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(NadilionSculkPlus.MITE, SculkRenderer::mite);
        EntityRendererRegistry.register(NadilionSculkPlus.WALKER, SculkRenderer::walker);
    }
}
