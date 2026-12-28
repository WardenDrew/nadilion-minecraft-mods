package com.nadilion.enchants.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.nadilion.enchants.NadilionEnchants;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemModelResolver.class)
abstract class SoulboundBookModelMixin {
    @Unique
    private static final Identifier ndln_enchants$enchantedBookModel = Identifier.withDefaultNamespace("enchanted_book");
    @Unique
    private static final Identifier ndln_enchants$soulboundBookModel =
            Identifier.fromNamespaceAndPath("ndln_enchants", "soulbound_book");

    @ModifyArg(method = "appendItemLayers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemModelResolver;getItemModel(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/item/ItemModel;"))
    private Identifier ndln_enchants$selectSoulboundBookModel(Identifier model, @Local(argsOnly = true) ItemStack stack) {
        if (!ndln_enchants$enchantedBookModel.equals(model) || !stack.is(Items.ENCHANTED_BOOK)) {
            return model;
        }
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        return enchantments.keySet().stream().anyMatch(enchantment -> enchantment.is(NadilionEnchants.SOULBOUND))
                ? ndln_enchants$soulboundBookModel : model;
    }
}
