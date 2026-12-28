package com.nadilion.echoitems.mixin;

import com.nadilion.echoitems.NadilionEchoItems;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlindnessFogEnvironment.class)
abstract class EchoGlassesFogMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private void ndln_echoitems$shortenBlindnessFog(
            FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker delta,
            CallbackInfo callback) {
        if (camera.entity() instanceof Player player && NadilionEchoItems.isWearingEchoGlasses(player)) {
            fog.environmentalStart = 0.375F;
            fog.environmentalEnd = 1.5F;
            fog.skyEnd = 1.2F;
            fog.cloudEnd = 1.2F;
        }
    }
}
