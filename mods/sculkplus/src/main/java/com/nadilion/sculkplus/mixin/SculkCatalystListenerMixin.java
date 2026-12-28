package com.nadilion.sculkplus.mixin;

import com.nadilion.sculkplus.NadilionSculkPlus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SculkCatalystBlockEntity.CatalystListener.class)
abstract class SculkCatalystListenerMixin {
    @Shadow
    public abstract PositionSource getListenerSource();

    // Vanilla only queues spread when this catalyst claims a positive XP reward.
    @Inject(method = "handleGameEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/SculkSpreader;addCursors(Lnet/minecraft/core/BlockPos;I)V",
            shift = At.Shift.AFTER))
    private void ndln_sculkplus$spawnMites(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context,
            Vec3 deathPos, CallbackInfoReturnable<Boolean> cir) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.isSpawningMonsters()) {
            return;
        }
        var source = getListenerSource().getPosition(level);
        if (source.isEmpty()) {
            return;
        }
        BlockPos center = BlockPos.containing(source.get());
        int remaining = level.getRandom().nextIntBetweenInclusive(1, 3);
        for (BlockPos pos : BlockPos.withinManhattan(center, 3)) {
            BlockPos floor = pos.below();
            if (!level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                continue;
            }
            var bounds = NadilionSculkPlus.MITE.getSpawnAABB(Vec3.atBottomCenterOf(pos));
            if (!level.noCollision(bounds) || level.containsAnyLiquid(bounds)) {
                continue;
            }
            if (NadilionSculkPlus.MITE.spawn(level, pos, EntitySpawnReason.TRIGGERED) != null) {
                remaining--;
            }
            if (remaining == 0) {
                return;
            }
        }
    }
}
