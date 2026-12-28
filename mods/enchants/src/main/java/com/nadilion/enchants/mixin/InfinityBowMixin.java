package com.nadilion.enchants.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BowItem.class)
abstract class InfinityBowMixin {
    @WrapOperation(method = {"use", "releaseUsing"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getProjectile(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack ndln_enchants$selectInfinityArrow(Player player, ItemStack bow, Operation<ItemStack> selectAmmo) {
        if (bow.getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(Enchantments.INFINITY))) {
            return new ItemStack(Items.ARROW);
        }
        return selectAmmo.call(player, bow);
    }
}
