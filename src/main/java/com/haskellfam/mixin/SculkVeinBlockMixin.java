package com.haskellfam.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.SculkVeinBlock;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SculkVeinBlock.class)
abstract class SculkVeinBlockMixin {
    // One charge can convert many blocks. Let the spreader release finished cursors.
    @Unique
    private final Set<SculkSpreader.ChargeCursor> haskellfam$spawnedCharges =
            Collections.newSetFromMap(new WeakHashMap<>());

    @ModifyExpressionValue(method = "attemptUseCharge", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/SculkVeinBlock;attemptPlaceSculk(Lnet/minecraft/world/level/block/SculkSpreader;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z"))
    private boolean haskellfam$spawnEndermites(boolean placed, SculkSpreader.ChargeCursor cursor,
            LevelAccessor level, BlockPos origin, RandomSource random, SculkSpreader spreader, boolean spreading) {
        if (placed && !spreader.isWorldGeneration() && level instanceof ServerLevel server
                && server.getDifficulty() != Difficulty.PEACEFUL && server.isSpawningMonsters()
                && haskellfam$spawnedCharges.add(cursor)) {
            haskellfam$spawnGroup(server, cursor.getPos(), random.nextIntBetweenInclusive(1, 3));
        }
        return placed;
    }

    @Unique
    private static void haskellfam$spawnGroup(ServerLevel level, BlockPos center, int remaining) {
        // Triggered Endermites can emerge in daylight, even where they would avoid walking.
        for (BlockPos pos : BlockPos.withinManhattan(center, 3)) {
            BlockPos floor = pos.below();
            if (!level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                continue;
            }
            var bounds = EntityTypes.ENDERMITE.getSpawnAABB(Vec3.atBottomCenterOf(pos));
            if (!level.noCollision(bounds) || level.containsAnyLiquid(bounds)) {
                continue;
            }
            if (EntityTypes.ENDERMITE.spawn(level, pos, EntitySpawnReason.TRIGGERED) != null) {
                remaining--;
            }
            if (remaining == 0) {
                return;
            }
        }
    }
}
