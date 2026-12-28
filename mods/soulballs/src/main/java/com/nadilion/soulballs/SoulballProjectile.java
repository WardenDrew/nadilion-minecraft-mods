package com.nadilion.soulballs;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public final class SoulballProjectile extends ThrowableItemProjectile {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CAPTURE_TICKS = 10;
    private UUID captureTarget;
    private int captureTicks;

    public SoulballProjectile(EntityType<? extends SoulballProjectile> type, Level level) {
        super(type, level);
    }

    public SoulballProjectile(Level level, LivingEntity owner, ItemStack stack) {
        super(NadilionSoulballs.PROJECTILE, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return NadilionSoulballs.EMPTY;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return captureTarget == null && !(entity instanceof Player)
                && !getItem().is(NadilionSoulballs.FILLED) && super.canHitEntity(entity);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel server) || isRemoved() || captureTarget != null) {
            return;
        }
        if (hit instanceof BlockHitResult blockHit) {
            boolean filled = getItem().is(NadilionSoulballs.FILLED);
            if (!filled || !release(server, blockHit)) {
                Vec3 outsideBlock = hit.getLocation().relative(blockHit.getDirection(), 0.2);
                playFailureEffects(server, outsideBlock);
                if (filled) {
                    dropBall(server, getItem().copy(), outsideBlock);
                    notifyOwner("item.ndln_soulballs.soulball.release_failed");
                }
            }
        } else if (hit instanceof EntityHitResult entityHit) {
            if (entityHit.getEntity() instanceof Mob mob && canCapture(mob)) {
                captureTarget = mob.getUUID();
                captureTicks = CAPTURE_TICKS;
                setPos(hit.getLocation());
                setDeltaMovement(Vec3.ZERO);
                setNoGravity(true);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_HIT,
                        SoundSource.PLAYERS, 0.9F, 1.1F);
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(),
                        7, 0.12, 0.12, 0.12, 0.02);
                return;
            }
            playFailureEffects(server, hit.getLocation());
            notifyOwner("item.ndln_soulballs.soulball.invalid_target");
        }
        discard();
    }

    @Override
    public void tick() {
        if (captureTarget == null || !(level() instanceof ServerLevel server)) {
            super.tick();
            return;
        }
        Mob mob = server.getEntity(captureTarget) instanceof Mob target && canCapture(target)
                && target.distanceToSqr(this) <= 16 ? target : null;
        if (--captureTicks > 0) {
            if (mob != null) {
                Vec3 center = mob.position().add(0, mob.getBbHeight() / 2, 0);
                Vec3 pull = position().subtract(center);
                mob.push(pull.x * 0.12, 0, pull.z * 0.12);
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y, center.z,
                        0, pull.x, pull.y, pull.z, 0.2);
            }
            return;
        }
        if (mob == null) {
            notifyOwner("item.ndln_soulballs.soulball.capture_failed");
        }
        if (mob != null && capture(server, mob)) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.0F, 1.25F);
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                    18, 0.18, 0.18, 0.18, 0.06);
        } else {
            playFailureEffects(server, position());
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (captureTarget != null) {
            output.store("capture_target", UUIDUtil.CODEC, captureTarget);
            output.putInt("capture_ticks", captureTicks);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        captureTarget = input.read("capture_target", UUIDUtil.CODEC).orElse(null);
        captureTicks = input.getIntOr("capture_ticks", CAPTURE_TICKS);
    }

    private static boolean canCapture(Mob mob) {
        return mob.isAlive() && mob.getType().canSerialize() && !mob.typeHolder().is(NadilionSoulballs.BLACKLIST);
    }

    private boolean capture(ServerLevel server, Mob mob) {
        double chance = captureChance(mob.getHealth() / mob.getMaxHealth(), mob.typeHolder().is(NadilionSoulballs.EASY_CAPTURE));
        if (getOwner() instanceof Player player) {
            // Direct player attribution lets Endermen and other mobs use their normal retaliation.
            mob.hurtServer(server, server.damageSources().playerAttack(player), 0);
        }
        if (!mob.isAlive() || random.nextDouble() >= chance) {
            notifyOwner("item.ndln_soulballs.soulball.capture_failed");
            return false;
        }

        CompoundTag data;
        try (var reporter = new ProblemReporter.ScopedCollector(mob.problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, server.registryAccess());
            mob.saveWithoutId(output);
            if (!reporter.isEmpty()) {
                notifyOwner("item.ndln_soulballs.soulball.invalid_target");
                return false;
            }
            data = output.buildResult();
        } catch (ReportedException error) {
            LOGGER.warn("Could not save a mob for Soulball capture", error);
            notifyOwner("item.ndln_soulballs.soulball.invalid_target");
            return false;
        }
        // A ball holds the target itself. Its riders stay in the world.
        data.remove("Passengers");
        data.putFloat(LivingEntity.TAG_HEALTH, mob.getMaxHealth());
        ItemStack filled = new ItemStack(NadilionSoulballs.FILLED);
        filled.set(DataComponents.ENTITY_DATA, TypedEntityData.of(mob.getType(), data));
        filled.set(DataComponents.ITEM_NAME, Component.translatable("item.ndln_soulballs.soulball.captured", mob.getName()));
        if (!dropBall(server, filled, mob.position())) {
            notifyOwner("item.ndln_soulballs.soulball.capture_failed");
            return false;
        }
        mob.discard();
        return true;
    }

    private static double captureChance(double healthFraction, boolean easy) {
        // The ratio comes from float health values, so use the same precision for the threshold.
        double threshold = 0.1F;
        double fraction = Mth.clamp(healthFraction, threshold, 1.0);
        return Mth.lerp((fraction - threshold) / (1.0 - threshold), 1.0, easy ? 0.5 : 0.1);
    }

    private boolean release(ServerLevel server, BlockHitResult hit) {
        TypedEntityData<EntityType<?>> captured = getItem().get(DataComponents.ENTITY_DATA);
        if (captured == null || !captured.type().canSpawn(server)
                || !(captured.type().create(server, EntitySpawnReason.LOAD) instanceof Mob mob)) {
            return false;
        }
        try (var reporter = new ProblemReporter.ScopedCollector(mob.problemPath(), LOGGER)) {
            mob.load(TagValueInput.create(reporter, server.registryAccess(), captured.copyTagWithoutId()));
            if (!reporter.isEmpty() || !mob.isAlive()) {
                return false;
            }
        } catch (ReportedException error) {
            LOGGER.warn("Could not load a captured mob from a Soulball", error);
            return false;
        }
        calmAndHeal(mob);
        Direction face = hit.getDirection();
        double clearance = switch (face) {
            case UP -> 0.01;
            case DOWN -> mob.getBbHeight() + 0.01;
            default -> mob.getBbWidth() / 2.0 + 0.01;
        };
        Vec3 position = hit.getLocation().relative(face, clearance);
        mob.snapTo(position, mob.getYRot(), mob.getXRot());
        mob.setDeltaMovement(Vec3.ZERO);
        mob.resetFallDistance();
        if (!server.isInWorldBounds(BlockPos.containing(position)) || !server.noCollision(mob)
                || !server.getWorldBorder().isWithinBounds(mob.getBoundingBox())) {
            return false;
        }
        for (ServerLevel level : server.getServer().getAllLevels()) {
            if (level.getEntity(mob.getUUID()) != null) {
                return false;
            }
        }
        if (!server.addFreshEntity(mob)) {
            return false;
        }
        Vec3 center = mob.position().add(0, mob.getBbHeight() / 2.0, 0);
        double spread = mob.getBbWidth() / 3.0;
        server.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_POWER_SELECT,
                SoundSource.PLAYERS, 0.85F, 1.15F);
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y, center.z,
                24, spread, mob.getBbHeight() / 4.0, spread, 0.09);
        server.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z,
                10, spread, mob.getBbHeight() / 4.0, spread, 0.05);
        return true;
    }

    private static void playFailureEffects(ServerLevel server, Vec3 position) {
        server.playSound(null, position.x, position.y, position.z, SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS, 0.65F, 0.85F);
        server.sendParticles(ParticleTypes.SMOKE, position.x, position.y, position.z,
                10, 0.16, 0.16, 0.16, 0.02);
    }

    private static void calmAndHeal(Mob mob) {
        mob.setHealth(mob.getMaxHealth());
        mob.hurtTime = 0;
        mob.setLastHurtByMob(null);
        mob.setLastHurtByPlayer((Player) null, 0);
        mob.setTarget(null);
        if (mob instanceof NeutralMob neutral) {
            neutral.stopBeingAngry();
        }
        var brain = mob.getBrain();
        brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        brain.eraseMemory(MemoryModuleType.UNIVERSAL_ANGER);
        brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        brain.eraseMemory(MemoryModuleType.AVOID_TARGET);
        brain.eraseMemory(MemoryModuleType.DANGER_DETECTED_RECENTLY);
        brain.eraseMemory(MemoryModuleType.HURT_BY);
        brain.eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
        if (mob instanceof Villager villager) {
            villager.getGossips().remove(GossipType.MINOR_NEGATIVE);
            villager.getGossips().remove(GossipType.MAJOR_NEGATIVE);
        }
    }

    private boolean dropBall(ServerLevel server, ItemStack stack, Vec3 position) {
        ItemEntity item = new ItemEntity(server, position.x, position.y, position.z, stack);
        item.setDefaultPickUpDelay();
        return server.addFreshEntity(item);
    }

    private void notifyOwner(String key) {
        if (getOwner() instanceof ServerPlayer player) {
            player.sendOverlayMessage(Component.translatable(key));
        }
    }
}
