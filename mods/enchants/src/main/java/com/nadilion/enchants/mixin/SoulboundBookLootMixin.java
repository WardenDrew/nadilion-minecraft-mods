package com.nadilion.enchants.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.nadilion.enchants.NadilionEnchants;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnchantRandomlyFunction.class)
abstract class SoulboundBookLootMixin {
    @Shadow
    @Final
    private Optional<HolderSet<Enchantment>> options;

    @ModifyArg(method = "run", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Util;getRandomSafe(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/Optional;"),
            index = 0)
    private List<Holder<Enchantment>> ndln_enchants$includeSoulboundWithMending(List<Holder<Enchantment>> candidates,
            @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) LootContext context) {
        // Some book pools list Mending directly, including the rare trial chamber reward.
        if (!stack.is(Items.BOOK) || options.isEmpty() || options.get().unwrapKey().isPresent()
                || candidates.stream().noneMatch(holder -> holder.is(Enchantments.MENDING))
                || candidates.stream().anyMatch(holder -> holder.is(NadilionEnchants.SOULBOUND))) {
            return candidates;
        }

        var soulbound = context.getResolver().lookupOrThrow(Registries.ENCHANTMENT).get(NadilionEnchants.SOULBOUND);
        if (soulbound.isEmpty()) {
            return candidates;
        }
        List<Holder<Enchantment>> expanded = new ArrayList<>(candidates);
        expanded.add(soulbound.get());
        return expanded;
    }
}
