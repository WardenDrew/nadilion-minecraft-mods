package com.nadilion.echoitems.mixin;

import com.nadilion.echoitems.NadilionEchoItems;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class EchoGlassesBlindnessMixin {
    @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
    private void ndln_echoitems$hasGlassesBlindness(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> callback) {
        if (effect == MobEffects.BLINDNESS && (Object) this instanceof Player player
                && NadilionEchoItems.isWearingEchoGlasses(player)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "getEffect", at = @At("HEAD"), cancellable = true)
    private void ndln_echoitems$getGlassesBlindness(
            Holder<MobEffect> effect, CallbackInfoReturnable<MobEffectInstance> callback) {
        if (effect == MobEffects.BLINDNESS && (Object) this instanceof Player player
                && NadilionEchoItems.isWearingEchoGlasses(player)) {
            // The glasses supply blindness independently of the player's saved status effects.
            callback.setReturnValue(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, false, false));
        }
    }
}
