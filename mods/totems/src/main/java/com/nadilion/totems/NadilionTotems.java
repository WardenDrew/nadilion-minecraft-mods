package com.nadilion.totems;

import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class NadilionTotems implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_totems");

    @Override
    public void onInitialize() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Items.TOTEM_OF_UNDYING,
                components -> components.set(DataComponents.MAX_STACK_SIZE, 16)));

        Item unchargedTotem = REGISTRY.item("uncharged_totem");
        REGISTRY.creativeTab("ingredients", unchargedTotem);
    }
}
