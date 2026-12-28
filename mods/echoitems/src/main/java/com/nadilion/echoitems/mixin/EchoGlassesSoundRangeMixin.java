package com.nadilion.echoitems.mixin;

import com.nadilion.echoitems.NadilionEchoItems;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class EchoGlassesSoundRangeMixin {
    @Shadow
    public abstract List<ServerPlayer> getPlayers();

    @Inject(method = "broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;"
            + "Lnet/minecraft/network/protocol/Packet;)V", at = @At("RETURN"))
    private void ndln_echoitems$extendSoundBroadcast(Player excluded, double x, double y, double z, double range,
            ResourceKey<Level> dimension, Packet<?> packet, CallbackInfo callback) {
        if (!(packet instanceof ClientboundSoundPacket || packet instanceof ClientboundSoundEntityPacket)
                || range >= NadilionEchoItems.HEARING_RADIUS) {
            return;
        }
        Vec3 source = new Vec3(x, y, z);
        for (ServerPlayer player : getPlayers()) {
            if (player != excluded && player.level().dimension() == dimension
                    && NadilionEchoItems.isWearingEchoGlasses(player)
                    && player.distanceToSqr(source) >= range * range
                    && player.getEyePosition().distanceToSqr(source) <= NadilionEchoItems.HEARING_RADIUS * NadilionEchoItems.HEARING_RADIUS) {
                player.connection.send(packet);
            }
        }
    }
}
