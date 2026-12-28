package com.nadilion.sculkplus.entity;

import com.nadilion.sculkplus.NadilionSculkPlus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class SculkWalker extends Spider {
    public SculkWalker(EntityType<? extends SculkWalker> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 36)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        if (firstTick && level() instanceof ServerLevel server && !isLoadedFromDisk()
                && spawnReason() != EntitySpawnReason.DIMENSION_TRAVEL) {
            playSpawnEffects(server);
        }
        super.tick();
    }

    private void playSpawnEffects(ServerLevel level) {
        playSound(NadilionSculkPlus.WALKER_SPAWN, 1.6F, 1.0F);
        level.sendParticles(ParticleTypes.SCULK_CHARGE_POP, getX(), getY() + 0.25, getZ(), 32, 0.5, 0.15, 0.5, 0.12);
        level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 0.6, getZ(), 20, 0.45, 0.35, 0.45, 0.06);
        for (int delay = 0; delay <= 10; delay += 5) {
            level.sendParticles(new ShriekParticleOption(delay), getX(), getY() + 0.8, getZ(), 1, 0, 0, 0, 0);
        }
    }

    @Override
    public void playAmbientSound() {
        // Spawn eggs request an immediate growl. Give the spawn roar time to finish.
        if (tickCount >= 64) {
            super.playAmbientSound();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return NadilionSculkPlus.WALKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damage) {
        return NadilionSculkPlus.WALKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return NadilionSculkPlus.WALKER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(NadilionSculkPlus.WALKER_STEP, 0.35F, getVoicePitch());
    }

    @Override
    protected void playAttackSound() {
        playSound(NadilionSculkPlus.WALKER_ATTACK, 1.0F, getVoicePitch());
    }
}
