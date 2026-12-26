package com.haskellfam.mixin;

import com.haskellfam.client.EchoCompassOutlines;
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
    private boolean haskellfam$outlineCompassCarriers(boolean glowing, Entity entity) {
        return glowing || EchoCompassOutlines.outlines(player, entity);
    }
}
