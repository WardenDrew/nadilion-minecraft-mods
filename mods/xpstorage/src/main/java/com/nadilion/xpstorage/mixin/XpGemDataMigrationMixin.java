package com.nadilion.xpstorage.mixin;

import com.nadilion.xpstorage.item.XpGemItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class XpGemDataMigrationMixin {
    @Inject(method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V",
            at = @At("RETURN"))
    private void ndln_xpstorage$migrateXpGem(CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof XpGemItem) {
            XpGemItem.migrateLegacyData(stack);
        }
    }
}
