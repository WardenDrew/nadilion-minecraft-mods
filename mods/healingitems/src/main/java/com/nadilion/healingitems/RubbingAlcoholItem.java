package com.nadilion.healingitems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class RubbingAlcoholItem extends Item {
    public RubbingAlcoholItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        ItemStack result = super.finishUsingItem(stack, level, user);
        if (level instanceof ServerLevel server) {
            user.hurtServer(server, server.damageSources().magic(), 2.0F);
        }
        return result;
    }
}
