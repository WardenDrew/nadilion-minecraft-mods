package com.haskellfam.compatibility;

import java.util.List;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.integration.jei.resource.DoughRecipeMaker", remap = false)
abstract class FarmersDelightDoughJeiMixin {
    @Inject(method = "createRecipe", at = @At("HEAD"), cancellable = true)
    private static void haskellfam$hideWaterDoughRecipe(CallbackInfoReturnable<List<RecipeHolder<CraftingRecipe>>> callback) {
        callback.setReturnValue(List.of());
    }
}
