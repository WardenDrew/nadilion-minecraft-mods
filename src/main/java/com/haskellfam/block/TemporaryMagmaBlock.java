package com.haskellfam.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;

public final class TemporaryMagmaBlock extends MagmaBlock {
    private static final ResourceKey<Enchantment> LAVA_WALKER = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath("haskellfam", "lava_walker"));
    private static final int MAX_RADIUS = 16;

    private TemporaryMagmaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FrostedIceBlock.AGE, 0));
    }

    public static void register() {
        var key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("haskellfam", "temporary_magma"));
        Registry.register(BuiltInRegistries.BLOCK, key,
                new TemporaryMagmaBlock(Properties.ofFullCopy(Blocks.MAGMA_BLOCK)
                        .noLootTable().pushReaction(PushReaction.IMMOVEABLE).setId(key)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FrostedIceBlock.AGE);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), 60, 120));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Use Frosted Ice's age checks and neighbor aging in dark places such as the Nether, too.
        if ((random.nextInt(3) == 0 || hasFewerNeighbors(level, pos, 4)) && ageOrMelt(state, level, pos)) {
            for (Direction direction : Direction.values()) {
                BlockPos neighborPos = pos.relative(direction);
                BlockState neighbor = level.getBlockState(neighborPos);
                if (neighbor.is(this) && !ageOrMelt(neighbor, level, neighborPos)) {
                    level.scheduleTick(neighborPos, this, Mth.nextInt(random, 20, 40));
                }
            }
        } else {
            level.scheduleTick(pos, this, Mth.nextInt(random, 20, 40));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block source,
                                   Orientation orientation, boolean moved) {
        if (source == this && level instanceof ServerLevel serverLevel
                && hasFewerNeighbors(level, pos, 2) && !hasNearbyWalker(serverLevel, pos)) {
            melt(state, serverLevel, pos);
        }
        super.neighborChanged(state, level, pos, source, orientation, moved);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                              BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        level.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
    }

    private boolean ageOrMelt(BlockState state, ServerLevel level, BlockPos pos) {
        if (hasNearbyWalker(level, pos)) {
            return false;
        }
        int age = state.getValue(FrostedIceBlock.AGE);
        if (age < FrostedIceBlock.MAX_AGE) {
            level.setBlock(pos, state.setValue(FrostedIceBlock.AGE, age + 1), Block.UPDATE_CLIENTS);
            return false;
        }
        melt(state, level, pos);
        return true;
    }

    private static void melt(BlockState state, ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
        level.neighborChanged(pos, Blocks.LAVA, null);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
    }

    private boolean hasFewerNeighbors(BlockGetter level, BlockPos pos, int limit) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(this) && ++count >= limit) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasNearbyWalker(ServerLevel level, BlockPos pos) {
        var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(LAVA_WALKER).orElse(null);
        if (enchantment == null) {
            return false;
        }
        BlockPos surface = pos.above();
        AABB search = new AABB(surface).inflate(MAX_RADIUS, 0, MAX_RADIUS);
        return !level.getEntitiesOfClass(LivingEntity.class, search, entity -> {
            if (!entity.isAlive() || entity.isSpectator() || entity.isPassenger()
                    || entity.blockPosition().getY() != surface.getY()) {
                return false;
            }
            int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantment,
                    entity.getItemBySlot(EquipmentSlot.FEET));
            // Match the radius and horizontal distance check in Lava Walker's replace_disk effect.
            int radius = Math.min(MAX_RADIUS, 2 + enchantmentLevel);
            return enchantmentLevel > 0
                    && pos.distToCenterSqr(entity.getX(), pos.getY() + 0.5, entity.getZ()) < Mth.square(radius);
        }).isEmpty();
    }
}
