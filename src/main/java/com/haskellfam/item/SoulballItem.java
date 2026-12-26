package com.haskellfam.item;

import com.haskellfam.entity.SoulballProjectile;
import com.haskellfam.mixin.BaseSpawnerAccessor;
import com.haskellfam.registry.Soulballs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;

public final class SoulballItem extends Item {
    public SoulballItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!stack.is(Soulballs.FILLED) || !(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        TypedEntityData<EntityType<?>> captured = stack.get(DataComponents.ENTITY_DATA);
        if (captured == null || !captured.type().isEnabled(level.enabledFeatures())
                || player == null || !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.CONSUME;
        }
        if (!server.isSpawnerBlockEnabled()) {
            return InteractionResult.FAIL;
        }

        SpawnData spawnData = new SpawnData();
        spawnData.getEntityToSpawn().store("id", EntityType.CODEC, captured.type());
        BaseSpawnerAccessor spawnerData = (BaseSpawnerAccessor) spawner.getSpawner();
        spawnerData.haskellfam$setSpawnPotentials(WeightedList.of());
        spawnerData.haskellfam$setNextSpawnData(level, pos, spawnData);
        spawner.setChanged();
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

        // Creative restores the original stack's count after useOn.
        player.setItemInHand(context.getHand(), stack.copyWithCount(stack.getCount() - 1));
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Soulballs.FILLED) && !stack.has(DataComponents.ENTITY_DATA)) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            SoulballProjectile ball = new SoulballProjectile(server, player, stack.copyWithCount(1));
            ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.5F, 0.5F);
            if (!server.addFreshEntity(ball)) {
                return InteractionResult.FAIL;
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
                    SoundSource.PLAYERS, 0.5F, 1);
            // Filled balls transfer their mob into the projectile even in Creative mode.
            if (stack.is(Soulballs.FILLED)) {
                stack.shrink(1);
            } else {
                stack.consume(1, player);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
