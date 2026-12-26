package com.haskellfam.registry;

import com.haskellfam.recipe.EnchantedBookCopyRecipe;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;

public final class MagicInks {
    private static final ResourceKey<Item> INK_KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("haskellfam", "magic_ink"));
    public static final Item INK = Registry.register(BuiltInRegistries.ITEM, INK_KEY,
            new Item(new Item.Properties().setId(INK_KEY).component(DataComponents.LORE, new ItemLore(List.of(
                    Component.translatable("item.haskellfam.magic_ink.use").withStyle(ChatFormatting.GRAY),
                    Component.translatable("item.haskellfam.magic_ink.copy").withStyle(ChatFormatting.GRAY))))));

    private MagicInks() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath("haskellfam", "copy_enchanted_book"),
                EnchantedBookCopyRecipe.SERIALIZER);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> output.accept(INK));
    }
}
