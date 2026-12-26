package com.haskellfam.registry;

import com.haskellfam.item.GrassSeedItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class GrassSeeds {
    private GrassSeeds() {
    }

    public static void register() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("haskellfam", "grass_seed"));
        Item seed = Registry.register(BuiltInRegistries.ITEM, key, new GrassSeedItem(new Item.Properties().setId(key)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("natural_blocks"))).register(output -> output.accept(seed));
    }
}
