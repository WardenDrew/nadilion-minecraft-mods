package com.nadilion.reforge;

import com.nadilion.lib.compatibility.CompatPacks;
import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public final class NadilionReforge implements ModInitializer {
    private static final ModRegistry REGISTRY = new ModRegistry("ndln_reforge");

    @Override
    public void onInitialize() {
        REGISTRY.register(BuiltInRegistries.RECIPE_SERIALIZER, REGISTRY.id("cut_leather"),
                CutLeatherRecipe.SERIALIZER);
        registerPack("betterend", "BetterEnd");
        registerPack("betternether", "BetterNether");
        registerPack("farmersdelight", "Farmer's Delight");
    }

    private static void registerPack(String mod, String name) {
        CompatPacks.register(mod, REGISTRY.id(mod), Component.literal("Nadilion Reforge - " + name));
    }
}
