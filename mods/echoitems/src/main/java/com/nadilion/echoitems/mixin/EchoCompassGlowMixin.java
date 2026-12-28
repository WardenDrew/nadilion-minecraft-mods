package com.nadilion.echoitems.mixin;

import com.nadilion.echoitems.client.NadilionEchoItemsClient;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class EchoCompassGlowMixin {
    @Shadow public LocalPlayer player;

    @ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"))
    private boolean ndln_echoitems$outlineCompassCarriers(boolean glowing, Entity entity) {
        return glowing || NadilionEchoItemsClient.outlines(player, entity);
    }
}
