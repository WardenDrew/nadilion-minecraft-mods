package com.nadilion.enchants.mixin;

import com.nadilion.enchants.NadilionEnchants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class SoulboundRespawnMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void ndln_enchants$restoreSoulboundItems(ServerPlayer previous, boolean alive, CallbackInfo callback) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (alive || previous.isSpectator() || player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
            return;
        }

        Inventory oldInventory = previous.getInventory();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < oldInventory.getContainerSize(); slot++) {
            ItemStack stack = oldInventory.getItem(slot);
            if (NadilionEnchants.keeps(stack)) {
                oldInventory.removeItemNoUpdate(slot);
                if (inventory.getItem(slot).isEmpty()) {
                    inventory.setItem(slot, stack);
                } else {
                    inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
                }
            }
        }
    }
}
