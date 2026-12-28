package com.nadilion.sculkplus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SculkShriekerBlockEntity.class)
abstract class SculkShriekerBlockEntityMixin {
    @ModifyExpressionValue(method = "canRespond", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
    private Comparable<?> ndln_sculkplus$ignoreCanSummonFlag(Comparable<?> canSummon) {
        return Boolean.TRUE;
    }
}
