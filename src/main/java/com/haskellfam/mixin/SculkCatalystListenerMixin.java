package com.haskellfam.mixin;

import com.haskellfam.registry.SculkCreatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SculkCatalystBlockEntity.CatalystListener.class)
abstract class SculkCatalystListenerMixin {
    @Inject(method = "bloom", at = @At("TAIL"))
    private void haskellfam$spawnMites(ServerLevel level, BlockPos center, BlockState state,
            RandomSource random, CallbackInfo ci) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.isSpawningMonsters()) {
            return;
        }
        int remaining = random.nextIntBetweenInclusive(1, 3);
        for (BlockPos pos : BlockPos.withinManhattan(center, 3)) {
            BlockPos floor = pos.below();
            if (!level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                continue;
            }
            var bounds = SculkCreatures.MITE.getSpawnAABB(Vec3.atBottomCenterOf(pos));
            if (!level.noCollision(bounds) || level.containsAnyLiquid(bounds)) {
                continue;
            }
            if (SculkCreatures.MITE.spawn(level, pos, EntitySpawnReason.TRIGGERED) != null) {
                remaining--;
            }
            if (remaining == 0) {
                return;
            }
        }
    }
}
