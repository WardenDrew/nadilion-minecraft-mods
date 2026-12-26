package com.haskellfam.mixin;

import com.haskellfam.registry.Soulbound;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class SoulboundPlayerDropsMixin {
    @WrapOperation(method = "dropEquipment", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V"))
    private void haskellfam$keepSoulboundItems(Inventory inventory, Operation<Void> dropAll) {
        if (!((Object) this instanceof ServerPlayer)) {
            dropAll.call(inventory);
            return;
        }

        Map<Integer, ItemStack> retained = new HashMap<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (Soulbound.keeps(stack)) {
                retained.put(slot, inventory.removeItemNoUpdate(slot));
            }
        }

        try {
            dropAll.call(inventory);
        } finally {
            // Keep the items in the saved inventory while the player is waiting to respawn.
            retained.forEach(inventory::setItem);
        }
    }
}
