package com.nadilion.xpstorage;

import com.nadilion.lib.registry.ModRegistry;
import com.nadilion.xpstorage.registry.XpItems;
import com.nadilion.xpstorage.registry.XpObelisks;
import net.fabricmc.api.ModInitializer;

public final class NadilionXpStorage implements ModInitializer {
    public static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_xpstorage");

    @Override
    public void onInitialize() {
        XpItems.register();
        XpObelisks.register();
    }
}
