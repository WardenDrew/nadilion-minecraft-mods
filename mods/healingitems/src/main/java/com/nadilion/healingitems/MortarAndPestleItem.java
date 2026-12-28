package com.nadilion.healingitems;

import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public final class MortarAndPestleItem extends Item implements FabricItem {
    public MortarAndPestleItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemStack stack) {
        ItemStack remainder = stack.copyWithCount(1);
        if (remainder.isDamageableItem()) {
            if (remainder.nextDamageWillBreak()) {
                return null;
            }
            remainder.setDamageValue(remainder.getDamageValue() + 1);
        }
        return ItemStackTemplate.fromNonEmptyStack(remainder);
    }
}
