package com.haskellfam.entity;

import com.haskellfam.mixin.ExperienceOrbAccessor;
import com.haskellfam.registry.SculkCreatures;
import java.util.HashSet;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class SculkMite extends Monster implements VibrationSystem, VibrationSystem.User {
    public static final int MATURITY_XP = 20;
    private static final int FEED_RADIUS = 5;
    private static final int IDLE_TICKS = 100;
    private static final EntityDataAccessor<Integer> XP =
            SynchedEntityData.defineId(SculkMite.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURROWED =
            SynchedEntityData.defineId(SculkMite.class, EntityDataSerializers.BOOLEAN);

    private final Data vibrations = new Data();
    private final PositionSource ears = new EntityPositionSource(this, 0.15F);
    private final DynamicGameEventListener<Listener> listener = new DynamicGameEventListener<>(new MiteListener());
    private int idleTicks;
    private int fleeTicks;
    private float burrowDepth;

    public SculkMite(EntityType<? extends SculkMite> type, Level level) {
        super(type, level);
        // Killing the brood must not start an endless cycle of catalyst blooms.
        skipDropExperience();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(XP, 0);
        builder.define(BURROWED, false);
    }

    public int storedXp() {
        return entityData.get(XP);
    }

    public float burrowDepth() {
        return burrowDepth;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions size = super.getDefaultDimensions(pose);
        return entityData.get(BURROWED) ? size.scale(1, 0.25F) : size;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (BURROWED.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    public boolean isPushable() {
        return !entityData.get(BURROWED) && super.isPushable();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            burrowDepth = Math.clamp(burrowDepth + (entityData.get(BURROWED) ? 0.05F : -0.2F), 0F, 1F);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        Ticker.tick(level, vibrations, this);
        if (fleeTicks > 0) {
            fleeTicks--;
        }
        if ((tickCount + getId()) % 5 == 0) {
            if (storedXp() < MATURITY_XP) {
                collectOrbs(level);
            } else if (level.noCollision(this, SculkCreatures.WALKER.getSpawnAABB(position()))) {
                convertTo(SculkCreatures.WALKER, ConversionParams.single(this, true, true),
                        walker -> walker.playSound(SoundEvents.SCULK_CATALYST_BLOOM));
                return;
            }
        }
        if (hurtTime > 0 || !onGround() || !navigation.isDone()) {
            wake();
        } else if (++idleTicks >= IDLE_TICKS) {
            if (level.getBlockState(blockPosition().below()).is(Blocks.SCULK)) {
                if (!entityData.get(BURROWED)) {
                    entityData.set(BURROWED, true);
                    playSound(SoundEvents.SCULK_BLOCK_BREAK, 0.5F, 1.4F);
                }
            } else {
                wake();
                seekSculk(level);
            }
        }
    }

    private void seekSculk(ServerLevel level) {
        var sites = new HashSet<BlockPos>();
        for (BlockPos floor : BlockPos.withinManhattan(blockPosition().below(), 5)) {
            if (level.getBlockState(floor).is(Blocks.SCULK) && level.isEmptyBlock(floor.above())) {
                sites.add(floor.above());
            }
        }
        var path = navigation.createPath(sites, 0);
        if (path != null && path.canReach()) {
            navigation.moveTo(path, 0.85);
        }
    }

    private void wake() {
        idleTicks = 0;
        entityData.set(BURROWED, false);
    }

    private void collectOrbs(ServerLevel level) {
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, getBoundingBox().inflate(FEED_RADIUS))) {
            if (orb.isAlive() && distanceToSqr(orb) <= FEED_RADIUS * FEED_RADIUS) {
                int count = ((ExperienceOrbAccessor) orb).haskellfam$count();
                consume(level, (long) orb.getValue() * count);
                orb.discard();
                if (storedXp() >= MATURITY_XP) {
                    break;
                }
            }
        }
    }

    private void consume(ServerLevel level, long amount) {
        wake();
        entityData.set(XP, (int) Math.min(MATURITY_XP, storedXp() + amount));
        level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 0.48, getZ(), 2, 0.2, 0, 0.2, 0);
        playSound(SoundEvents.SCULK_CATALYST_BLOOM, 0.5F, 1.3F);
    }

    // Death XP must be claimed synchronously, before vanilla drops orbs. Use the same
    // distance ordering and consumed flag as catalysts so only the nearest listener feeds.
    private final class MiteListener extends Listener {
        MiteListener() {
            super(SculkMite.this);
        }

        @Override
        public DeliveryMode getDeliveryMode() {
            return DeliveryMode.BY_DISTANCE;
        }

        @Override
        public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 pos) {
            if (!event.is(GameEvent.ENTITY_DIE)) {
                return super.handleGameEvent(level, event, context, pos);
            }
            if (isAlive() && !isNoAi() && storedXp() < MATURITY_XP && distanceToSqr(pos) <= FEED_RADIUS * FEED_RADIUS
                    && context.sourceEntity() instanceof Mob mob && mob != SculkMite.this
                    && !mob.wasExperienceConsumed() && mob.shouldDropExperience()) {
                DamageSource damage = mob.getLastDamageSource();
                int reward = mob.getExperienceReward(level, damage == null ? null : damage.getEntity());
                if (reward > 0) {
                    mob.skipDropExperience();
                    consume(level, reward);
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> update) {
        if (level() instanceof ServerLevel server) {
            update.accept(listener, server);
        }
    }

    @Override
    public Data getVibrationData() {
        return vibrations;
    }

    @Override
    public User getVibrationUser() {
        return this;
    }

    @Override
    public PositionSource getPositionSource() {
        return ears;
    }

    @Override
    public int getListenerRadius() {
        return 12;
    }

    @Override
    public boolean canReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> event, GameEvent.Context context) {
        Entity source = context.sourceEntity();
        return isAlive() && !isNoAi() && (source instanceof Player player && !player.isSteppingCarefully()
                || source instanceof Mob && !(source instanceof SculkMite));
    }

    @Override
    public void onReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> event,
            Entity source, Entity projectileOwner, float distance) {
        wake();
        Vec3 destination = Vec3.atBottomCenterOf(pos);
        if (source instanceof Player && distance <= 5) {
            fleeTicks = 40;
            navigation.stop();
            destination = LandRandomPos.getPosAway(this, 4, 8, 3, destination);
            if (destination == null) {
                return;
            }
        } else if (fleeTicks > 0) {
            return;
        }
        navigation.moveTo(destination.x, destination.y, destination.z, fleeTicks > 0 ? 1.35 : 1.0);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damage) {
        return SoundEvents.ENDERMITE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMITE_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("SculkXp", storedXp());
        output.putBoolean("Burrowed", entityData.get(BURROWED));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(XP, Math.clamp(input.getIntOr("SculkXp", 0), 0, MATURITY_XP));
        entityData.set(BURROWED, input.getBooleanOr("Burrowed", false));
    }
}
