package com.nadilion.lib.mixin;

import com.nadilion.lib.registry.LegacyIds;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerAdvancementManager.class)
abstract class ServerAdvancementManagerMixin {
    @Shadow @Final private Map<Identifier, AdvancementHolder> advancements;

    @ModifyVariable(method = "get", at = @At("HEAD"), argsOnly = true)
    private Identifier ndln_lib$migrateAdvancement(Identifier id) {
        return LegacyIds.resolve(id, advancements::containsKey);
    }
}
