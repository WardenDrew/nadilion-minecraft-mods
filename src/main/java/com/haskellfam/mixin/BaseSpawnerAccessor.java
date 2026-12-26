package com.haskellfam.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BaseSpawner.class)
public interface BaseSpawnerAccessor {
    @Accessor("spawnPotentials")
    void haskellfam$setSpawnPotentials(WeightedList<SpawnData> potentials);

    @Invoker("setNextSpawnData")
    void haskellfam$setNextSpawnData(Level level, BlockPos pos, SpawnData data);
}
