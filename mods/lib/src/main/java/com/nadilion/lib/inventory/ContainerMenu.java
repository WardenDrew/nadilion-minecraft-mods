package com.nadilion.lib.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Container slots first, followed by the standard player inventory and hotbar. */
public abstract class ContainerMenu extends AbstractContainerMenu {
    protected final Container container;

    protected ContainerMenu(MenuType<?> type, int id, Container container) {
        super(type, id);
        this.container = container;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    protected boolean moveFromPlayer(ItemStack stack, int index) {
        return moveItemStackTo(stack, 0, container.getContainerSize(), false);
    }

    protected boolean swapInventoryAndHotbar(ItemStack stack, int index) {
        int start = container.getContainerSize();
        int hotbar = start + 27;
        return index < hotbar ? moveItemStackTo(stack, hotbar, slots.size(), false)
                : moveItemStackTo(stack, start, hotbar, false);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int size = container.getContainerSize();
        boolean moved = index < size ? moveItemStackTo(stack, size, slots.size(), true)
                : moveFromPlayer(stack, index);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }
}
