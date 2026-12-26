package com.haskellfam.compatibility;

import com.haskellfam.item.XpGemItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "derp.immersivehotbar.animation.hotbar.HotbarAnimationController", remap = false)
abstract class ImmersiveHotbarGemMixin {
    @Redirect(method = "updateOffhand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isSameItemSameComponents(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"),
            require = 0)
    private boolean haskellfam$ignoreGemChargeChanges(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second) || XpGemItem.matchesIgnoringStoredXp(first, second);
    }
}
