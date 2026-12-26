package com.haskellfam.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class Soulbound {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("haskellfam", "soulbound");
    public static final ResourceKey<Enchantment> KEY = ResourceKey.create(Registries.ENCHANTMENT, ID);
    public static final TagKey<Item> TRAVELERS_BACKPACKS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("travelersbackpack", "custom_travelers_backpack"));
    public static final DataComponentType<Unit> KEEP_ON_DEATH = DataComponentType.<Unit>builder()
            .persistent(Unit.CODEC).build();

    private Soulbound() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, ID, KEEP_ON_DEATH);
    }

    public static boolean keeps(ItemStack stack) {
        return EnchantmentHelper.has(stack, KEEP_ON_DEATH);
    }
}
