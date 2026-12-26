package com.haskellfam.registry;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BrewingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

public final class BrewingFuels {
    private BrewingFuels() {
    }

    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.SULFUR,
                components -> components.set(DataComponents.BREWING_FUEL,
                        new BrewingFuel(new ResolvableInt.Constant(5), new ResolvableFloat.Constant(1.0F)))));
    }
}
