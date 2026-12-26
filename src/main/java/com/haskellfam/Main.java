package com.haskellfam;

import com.haskellfam.block.TemporaryMagmaBlock;
import com.haskellfam.registry.BrewingFuels;
import com.haskellfam.registry.EchoItems;
import com.haskellfam.registry.GlowstoneBlocks;
import com.haskellfam.registry.GrassSeeds;
import com.haskellfam.registry.HerbalItems;
import com.haskellfam.registry.MagicInks;
import com.haskellfam.registry.MortarAndPestles;
import com.haskellfam.registry.SculkCreatures;
import com.haskellfam.registry.Sinks;
import com.haskellfam.registry.Soulballs;
import com.haskellfam.registry.Soulbound;
import com.haskellfam.registry.Totems;
import com.haskellfam.registry.Wildflowers;
import com.haskellfam.registry.XpItems;
import com.haskellfam.registry.XpObelisks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class Main implements ModInitializer {
    @Override
    public void onInitialize() {
        EchoItems.register();
        BrewingFuels.register();
        GlowstoneBlocks.register();
        TemporaryMagmaBlock.register();
        XpItems.register();
        XpObelisks.register();
        Soulbound.register();
        Soulballs.register();
        MortarAndPestles.register();
        HerbalItems.register();
        SculkCreatures.register();
        Sinks.register();
        Wildflowers.register();
        GrassSeeds.register();
        MagicInks.register();
        Totems.register();

        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("farmersdelight")) {
            ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("haskellfam", "farmers_delight_dough"),
                    "resourcepacks/farmers_delight_dough", loader.getModContainer("haskellfam").orElseThrow(),
                    Component.literal("HaskellFam Farmer's Delight Recipes"), PackActivationType.ALWAYS_ENABLED);
        }
        if (loader.isModLoaded("betterend")) {
            ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("haskellfam", "better_end_infusion"),
                    "resourcepacks/better_end_infusion", loader.getModContainer("haskellfam").orElseThrow(),
                    Component.literal("HaskellFam BetterEnd Infusion Recipes"), PackActivationType.ALWAYS_ENABLED);
        }
    }
}
