package com.nadilion.enchants;

import com.nadilion.lib.compatibility.CompatPacks;
import com.nadilion.lib.registry.ModRegistry;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class NadilionEnchants implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_enchants");
    static final ResourceKey<Enchantment> LAVA_WALKER =
            ResourceKey.create(Registries.ENCHANTMENT, REGISTRY.id("lava_walker"));
    public static final ResourceKey<Enchantment> SOULBOUND =
            ResourceKey.create(Registries.ENCHANTMENT, REGISTRY.id("soulbound"));
    public static final TagKey<Item> TRAVELERS_BACKPACKS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("travelersbackpack", "custom_travelers_backpack"));
    public static final DataComponentType<Unit> KEEP_ON_DEATH = DataComponentType.<Unit>builder()
            .persistent(Unit.CODEC).build();

    static final Item MAGIC_INK = REGISTRY.item("magic_ink", Item::new,
            new Item.Properties().component(DataComponents.LORE, new ItemLore(List.of(
                    Component.translatable("item.ndln_enchants.magic_ink.use").withStyle(ChatFormatting.GRAY),
                    Component.translatable("item.ndln_enchants.magic_ink.copy").withStyle(ChatFormatting.GRAY)))));

    @Override
    public void onInitialize() {
        REGISTRY.migrateDynamicRegistry(Registries.ENCHANTMENT);
        REGISTRY.block("temporary_magma", TemporaryMagmaBlock::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.MAGMA_BLOCK)
                        .noLootTable().pushReaction(PushReaction.IMMOVEABLE));
        REGISTRY.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, SOULBOUND.identifier(), KEEP_ON_DEATH);
        REGISTRY.register(BuiltInRegistries.RECIPE_SERIALIZER, REGISTRY.id("copy_enchanted_book"),
                EnchantedBookCopyRecipe.SERIALIZER);
        REGISTRY.creativeTab("ingredients", MAGIC_INK);
        CompatPacks.register("betterend", Identifier.fromNamespaceAndPath("ndln_enchants", "better_end_infusion"),
                Component.literal("Nadilion Soulbound BetterEnd Infusion"));
    }

    public static boolean keeps(ItemStack stack) {
        return EnchantmentHelper.has(stack, KEEP_ON_DEATH);
    }
}
