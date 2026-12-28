package com.nadilion.lib.mixin;

import com.nadilion.lib.registry.LegacyIds;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TranslatableContents.class)
abstract class TranslatableContentsMixin {
    // Serialized names can contain nested translations, e.g. a filled Soulball and its mob.
    @ModifyVariable(method = "create", at = @At("HEAD"), argsOnly = true)
    private static String ndln_lib$migrateTranslation(String key) {
        return LegacyIds.translation(key);
    }
}
