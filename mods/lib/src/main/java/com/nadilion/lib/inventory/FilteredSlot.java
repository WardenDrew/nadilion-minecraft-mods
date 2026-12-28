package com.nadilion.lib.inventory;

import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class FilteredSlot extends Slot {
    private final Predicate<ItemStack> accepts;

    public FilteredSlot(Container inventory, int index, int x, int y, Predicate<ItemStack> accepts) {
        super(inventory, index, x, y);
        this.accepts = accepts;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return accepts.test(stack);
    }
}
