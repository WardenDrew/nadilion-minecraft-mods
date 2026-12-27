package com.haskellfam.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
abstract class EndPhantomSpawningMixin {
    @Unique
    private static final int HASKELLFAM_FLIGHT_HEIGHT = 16;

    @Unique
    private static final Weighted<SpawnerData> HASKELLFAM_PHANTOMS =
            new Weighted<>(new SpawnerData(EntityTypes.PHANTOM, UniformInt.of(1, 2)), 1);

    @ModifyReturnValue(method = "mobsAt", at = @At("RETURN"))
    private static WeightedList<SpawnerData> haskellfam$endMonsters(WeightedList<SpawnerData> mobs,
            ServerLevel level, StructureManager structures, ChunkGenerator generator, MobCategory category, BlockPos pos) {
        if (category != MobCategory.MONSTER || level.dimension() != Level.END || mobs.isEmpty()
                || level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().get(GameRules.SPAWN_PHANTOMS)) {
            return mobs;
        }

        // Vanilla validates a solid surface for phantoms. Reserve clear air above that surface for flight.
        if (pos.getY() + HASKELLFAM_FLIGHT_HEIGHT > level.getMaxY()
                || pos.getY() != level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ())) {
            return mobs;
        }

        var entries = new ArrayList<>(mobs.unwrap());
        entries.add(HASKELLFAM_PHANTOMS);
        return WeightedList.of(entries);
    }

    @Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
    private static void haskellfam$startInFlight(ServerLevel level, Mob mob, double distanceSquared,
            CallbackInfoReturnable<Boolean> cir) {
        if (mob.getType() == EntityTypes.PHANTOM && level.dimension() == Level.END) {
            mob.setPos(mob.getX(), mob.getY() + HASKELLFAM_FLIGHT_HEIGHT, mob.getZ());
            // The original distance check was at ground level. Check the actual spawn point too.
            var nearest = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(),
                    MobCategory.MONSTER.getDespawnDistance(), false);
            if (nearest == null || nearest.distanceToSqr(mob) <= 24 * 24) {
                cir.setReturnValue(false);
            }
        }
    }
}
