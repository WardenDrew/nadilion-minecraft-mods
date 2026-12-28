package com.nadilion.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class GrassSeedItem extends Item {
    public GrassSeedItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(Blocks.DIRT)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        ItemStack seeds = context.getItemInHand();
        if (player != null && (!level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos.relative(context.getClickedFace()), context.getClickedFace(), seeds))) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
            if (!level.setBlockAndUpdate(pos, grass)) {
                return InteractionResult.FAIL;
            }
            seeds.consume(1, player);
            level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, grass));
        }
        return InteractionResult.SUCCESS;
    }
}
