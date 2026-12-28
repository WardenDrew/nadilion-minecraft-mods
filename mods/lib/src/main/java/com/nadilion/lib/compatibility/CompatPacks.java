package com.nadilion.lib.compatibility;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class CompatPacks {
    private CompatPacks() {}

    /** Load the owning mod's resourcepacks/<path> only alongside the target mod. */
    public static void register(String targetMod, Identifier id, Component title) {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded(targetMod)) {
            ResourceLoader.registerBuiltinPack(id, "resourcepacks/" + id.getPath(),
                    loader.getModContainer(id.getNamespace()).orElseThrow(), title, PackActivationType.ALWAYS_ENABLED);
        }
    }
}
