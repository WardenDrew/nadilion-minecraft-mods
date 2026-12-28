package com.nadilion.decoration.client;

import com.nadilion.decoration.NadilionDecoration;
import com.nadilion.lib.client.gui.ContainerScreens;
import net.fabricmc.api.ClientModInitializer;

public final class NadilionDecorationClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ContainerScreens.register(NadilionDecoration.SINK_MENU, SinkScreen::new);
    }
}
