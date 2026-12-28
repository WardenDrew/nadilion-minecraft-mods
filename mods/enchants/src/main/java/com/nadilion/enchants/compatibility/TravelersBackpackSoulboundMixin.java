package com.nadilion.enchants.compatibility;

import com.llamalad7.mixinextras.sugar.Local;
import com.nadilion.enchants.NadilionEnchants;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tiviacz.travelersbackpack.handlers.DeathHandler", remap = false)
abstract class TravelersBackpackSoulboundMixin {
    @Inject(method = "lambda$registerListeners$1", at = @At(value = "INVOKE",
            target = "Lcom/tiviacz/travelersbackpack/util/BackpackDeathHelper;onPlayerDrops(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Z"),
            cancellable = true)
    private static void ndln_enchants$keepWornBackpack(LivingEntity entity, DamageSource source, CallbackInfo callback,
            @Local ItemStack backpack) {
        if (NadilionEnchants.keeps(backpack)) {
            // Traveler's Backpack already transfers the worn stack on respawn.
            callback.cancel();
        }
    }
}
