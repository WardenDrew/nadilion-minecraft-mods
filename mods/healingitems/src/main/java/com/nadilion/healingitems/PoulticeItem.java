package com.nadilion.healingitems;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class PoulticeItem extends Item {
    private final float healing;

    public PoulticeItem(Properties properties, float healing) {
        super(properties);
        this.healing = healing;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return player.isHurt() ? super.use(level, player, hand) : InteractionResult.FAIL;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide()) {
            user.heal(healing);
        }
        return super.finishUsingItem(stack, level, user);
    }
}
