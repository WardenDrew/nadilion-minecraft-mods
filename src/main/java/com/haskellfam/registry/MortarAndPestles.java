package com.haskellfam.registry;

import com.haskellfam.item.MortarAndPestleItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class MortarAndPestles {
    private MortarAndPestles() {
    }

    public static void register() {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath("haskellfam", "mortar_and_pestle"));
        Item mortar = Registry.register(BuiltInRegistries.ITEM, key,
                new MortarAndPestleItem(new Item.Properties().setId(key).durability(256)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(mortar));
    }
}
