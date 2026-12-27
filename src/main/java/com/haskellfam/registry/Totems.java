package com.haskellfam.registry;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class Totems {
    private Totems() {
    }

    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.TOTEM_OF_UNDYING,
                components -> components.set(DataComponents.MAX_STACK_SIZE, 16)));

        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("haskellfam", "uncharged_totem"));
        Item unchargedTotem = Registry.register(BuiltInRegistries.ITEM, key,
                new Item(new Item.Properties().setId(key)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> output.accept(unchargedTotem));
    }
}
