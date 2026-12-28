package com.nadilion.farming.mixin;

import net.minecraft.world.level.block.SugarCaneBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SugarCaneBlock.class)
abstract class SugarCaneBlockMixin {
    @ModifyConstant(method = "randomTick", constant = @Constant(intValue = 3))
    private int ndln_farming$raiseGrowthLimit(int vanillaLimit) {
        return 5;
    }
}
