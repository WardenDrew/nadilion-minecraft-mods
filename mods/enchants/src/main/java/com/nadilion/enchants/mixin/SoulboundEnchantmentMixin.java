package com.nadilion.enchants.mixin;

import com.nadilion.enchants.NadilionEnchants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
abstract class SoulboundEnchantmentMixin {
    @Unique
    private static final TagKey<Item> ndln_enchants$TOOLS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("c", "tools"));
    @Unique
    private static final TagKey<Item> ndln_enchants$ARMORS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("c", "armors"));

    @Inject(method = {"canEnchant", "isSupportedItem"}, at = @At("RETURN"), cancellable = true)
    private void ndln_enchants$allowSoulboundGear(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        Enchantment enchantment = (Enchantment) (Object) this;
        if (!result.getReturnValue() && enchantment.effects().has(NadilionEnchants.KEEP_ON_DEATH)
                && (stack.is(ItemTags.MINING_ENCHANTABLE) || stack.is(ItemTags.WEAPON_ENCHANTABLE)
                || stack.is(ItemTags.EQUIPPABLE_ENCHANTABLE) || stack.has(DataComponents.EQUIPPABLE)
                || stack.is(ndln_enchants$TOOLS) || stack.is(ndln_enchants$ARMORS)
                || stack.is(NadilionEnchants.TRAVELERS_BACKPACKS))) {
            result.setReturnValue(true);
        }
    }
}
