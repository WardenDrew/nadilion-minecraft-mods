package com.nadilion.spawners.mixin;

import com.nadilion.spawners.SpawnerItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class SpawnerDataMigrationMixin {
    @Inject(method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V",
            at = @At("RETURN"))
    private void ndln_spawners$migrateSpawner(CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.is(Items.SPAWNER)) {
            SpawnerItemData.migrateLegacyData(stack);
        }
    }
}
