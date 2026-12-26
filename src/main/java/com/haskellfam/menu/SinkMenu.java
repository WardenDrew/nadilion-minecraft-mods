package com.haskellfam.menu;

import com.haskellfam.block.SinkBlockEntity;
import com.haskellfam.registry.Sinks;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SinkMenu extends AbstractContainerMenu {
    public static final int INPUT_X = 48;
    public static final int OUTPUT_X = 112;
    public static final int SLOT_Y = 38;
    private static final int SINK_SLOT_COUNT = 2;
    private static final int PLAYER_INVENTORY_END = SINK_SLOT_COUNT + 27;
    private static final int HOTBAR_END = PLAYER_INVENTORY_END + 9;

    private final Container sink;
    private final DataSlot progress;

    public SinkMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(SINK_SLOT_COUNT), DataSlot.standalone());
    }

    public SinkMenu(int containerId, Inventory inventory, Container sink, DataSlot progress) {
        super(Sinks.MENU, containerId);
        this.sink = sink;
        this.progress = addDataSlot(progress);
        addSlot(new Slot(sink, SinkBlockEntity.INPUT, INPUT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SinkBlockEntity.canFill(stack);
            }
        });
        addSlot(new Slot(sink, SinkBlockEntity.OUTPUT, OUTPUT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    public float getFillProgress() {
        return (float) progress.get() / SinkBlockEntity.FILL_TICKS;
    }

    @Override
    public boolean stillValid(Player player) {
        return sink.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SINK_SLOT_COUNT) {
            if (!moveItemStackTo(stack, SINK_SLOT_COUNT, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (SinkBlockEntity.canFill(stack)) {
            if (!moveItemStackTo(stack, SinkBlockEntity.INPUT, SinkBlockEntity.INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < PLAYER_INVENTORY_END) {
            if (!moveItemStackTo(stack, PLAYER_INVENTORY_END, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, SINK_SLOT_COUNT, PLAYER_INVENTORY_END, false)) {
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
