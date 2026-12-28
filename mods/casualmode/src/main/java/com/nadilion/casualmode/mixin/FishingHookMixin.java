package com.nadilion.casualmode.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
abstract class FishingHookMixin {
    @Unique
    private static final int MAX_APPROACH_TICKS = 80;
    @Unique
    private static final int BITE_DEADLINE_TICKS = 15 * 20;

    @Shadow
    private int timeUntilLured;
    @Shadow
    private int timeUntilHooked;
    @Unique
    private int ndln_casualmode$elapsedFishingTicks;

    @ModifyConstant(method = "catchingFish", constant = @Constant(intValue = 100))
    private int ndln_casualmode$reduceMinimumBaseWait(int vanillaMin) {
        // Allow one setup tick and at least 20 ticks for the fish to approach.
        return 3 * 20 - 1 - 20;
    }

    @ModifyConstant(method = "catchingFish", constant = @Constant(intValue = 600))
    private int ndln_casualmode$reduceMaximumBaseWait(int vanillaMax) {
        return 12 * 20 - 1 - MAX_APPROACH_TICKS;
    }

    @ModifyConstant(method = "catchingFish", constant = @Constant(floatValue = 0.5F))
    private float ndln_casualmode$reduceCoverPenaltyChance(float vanillaChance) {
        return 0.25F;
    }

    @Inject(method = "catchingFish", at = @At("HEAD"))
    private void ndln_casualmode$trackFishingTime(BlockPos bobberPos, CallbackInfo ci) {
        if (timeUntilLured > 0 || timeUntilHooked > 0) {
            ndln_casualmode$elapsedFishingTicks++;
        } else {
            ndln_casualmode$elapsedFishingTicks = 0;
        }
    }

    @ModifyExpressionValue(method = "catchingFish", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;canSeeSky(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean ndln_casualmode$ensureBiteByDeadline(boolean canSeeSky) {
        // Reserve the longest possible approach while the lure timer is active.
        int ticksNeeded = timeUntilHooked > 0 ? timeUntilHooked : timeUntilLured + MAX_APPROACH_TICKS;
        return canSeeSky || BITE_DEADLINE_TICKS - ndln_casualmode$elapsedFishingTicks <= ticksNeeded;
    }

    @ModifyExpressionValue(method = "catchingFish", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/projectile/FishingHook;lureSpeed:I"))
    private int ndln_casualmode$limitLureReduction(int lureSpeed) {
        // A nonpositive timer makes vanilla roll another wait instead of starting the approach.
        return Math.min(lureSpeed, timeUntilLured - 1);
    }

    @ModifyConstant(method = "retrieve", constant = @Constant(intValue = 6))
    private int ndln_casualmode$increaseExperienceRollSize(int vanillaRollSize) {
        return 9;
    }

    @WrapOperation(method = "retrieve",
            slice = @Slice(from = @At(value = "NEW", target = "net/minecraft/world/entity/ExperienceOrb")),
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean ndln_casualmode$spawnCatchExperience(Level level, Entity entity, Operation<Boolean> addEntity) {
        int orbCount = ((ExperienceOrb) entity).getValue() + 7;
        boolean spawned = false;
        for (int i = 0; i < orbCount; i++) {
            spawned |= addEntity.call(level, new ExperienceOrb(level, entity.getX(), entity.getY(), entity.getZ(), 1));
        }
        return spawned;
    }
}
