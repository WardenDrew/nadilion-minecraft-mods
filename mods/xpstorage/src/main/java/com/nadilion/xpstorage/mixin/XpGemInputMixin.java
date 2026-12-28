package com.nadilion.xpstorage.mixin;

import com.nadilion.xpstorage.item.XpGemHold;
import com.nadilion.xpstorage.item.XpGemItem;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class XpGemInputMixin {
    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void ndln_xpstorage$blockGemRetries(Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (player.getItemInHand(hand).getItem() instanceof XpGemItem
                && !((XpGemHold.Access) player).ndln_xpstorage$getXpGemHold().checkMode(player.isShiftKeyDown())) {
            callback.setReturnValue(InteractionResult.CONSUME);
        }
    }
}
