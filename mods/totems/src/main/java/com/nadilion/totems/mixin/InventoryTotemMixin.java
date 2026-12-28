package com.nadilion.totems.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class InventoryTotemMixin {
    @WrapOperation(method = "checkTotemDeathProtection", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack ndln_totems$findInventoryTotem(LivingEntity entity, InteractionHand hand,
            Operation<ItemStack> original) {
        ItemStack held = original.call(entity, hand);
        // Vanilla checks the offhand last and consumes one from the returned stack.
        if (hand == InteractionHand.OFF_HAND && entity instanceof Player player
                && !held.has(DataComponents.DEATH_PROTECTION)) {
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                if (stack.is(Items.TOTEM_OF_UNDYING) && stack.has(DataComponents.DEATH_PROTECTION)) {
                    return stack;
                }
            }
        }
        return held;
    }
}
