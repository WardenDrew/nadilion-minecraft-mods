package com.nadilion.lib.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.nadilion.lib.registry.LegacyIds;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerRecipeBook.class)
abstract class ServerRecipeBookMixin {
    // Vanilla validates both known recipes and highlights here, discarding unknown keys.
    @ModifyVariable(method = "loadRecipes", at = @At("STORE"))
    private ResourceKey<Recipe<?>> ndln_lib$migrateRecipe(ResourceKey<Recipe<?>> key,
            @Local(argsOnly = true) Predicate<ResourceKey<Recipe<?>>> exists) {
        var id = LegacyIds.resolve(key.identifier(), candidate -> exists.test(ResourceKey.create(Registries.RECIPE, candidate)));
        return id.equals(key.identifier()) ? key : ResourceKey.create(Registries.RECIPE, id);
    }
}
