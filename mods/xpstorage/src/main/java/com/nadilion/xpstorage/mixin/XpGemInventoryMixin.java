package com.nadilion.xpstorage.mixin;

import com.nadilion.xpstorage.item.XpGemItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
abstract class XpGemInventoryMixin {
    @Shadow @Final public Player player;
    @Shadow public abstract ItemStack getItem(int slot);

    @Inject(method = "setItem", at = @At("HEAD"), cancellable = true)
    private void ndln_xpstorage$keepChargingGem(int slot, ItemStack update, CallbackInfo callback) {
        if (!(player instanceof LocalPlayer local) || !local.isUsingItem()) {
            return;
        }
        ItemStack current = getItem(slot);
        if (current != local.getUseItem() || !XpGemItem.matchesIgnoringStoredXp(current, update)) {
            return;
        }

        // The charge model uses the identity of the active stack.
        CustomData data = update.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            current.remove(DataComponents.CUSTOM_DATA);
        } else {
            current.set(DataComponents.CUSTOM_DATA, data);
        }
        callback.cancel();
    }
}
