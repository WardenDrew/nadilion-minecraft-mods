package com.nadilion.decoration.menu;

import com.nadilion.decoration.NadilionDecoration;
import com.nadilion.decoration.block.SinkBlockEntity;
import com.nadilion.lib.inventory.ContainerMenu;
import com.nadilion.lib.inventory.FilteredSlot;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public final class SinkMenu extends ContainerMenu {
    public static final int INPUT_X = 48;
    public static final int OUTPUT_X = 112;
    public static final int SLOT_Y = 38;
    private static final int SINK_SLOT_COUNT = 2;
    private final DataSlot progress;

    public SinkMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(SINK_SLOT_COUNT), DataSlot.standalone());
    }

    public SinkMenu(int containerId, Inventory inventory, Container sink, DataSlot progress) {
        super(NadilionDecoration.SINK_MENU, containerId, sink);
        this.progress = addDataSlot(progress);
        addSlot(new FilteredSlot(sink, SinkBlockEntity.INPUT, INPUT_X, SLOT_Y, SinkBlockEntity::canFill));
        addSlot(new FilteredSlot(sink, SinkBlockEntity.OUTPUT, OUTPUT_X, SLOT_Y, stack -> false));
        addStandardInventorySlots(inventory, 8, 84);
    }

    public float getFillProgress() {
        return (float) progress.get() / SinkBlockEntity.FILL_TICKS;
    }

    @Override
    protected boolean moveFromPlayer(ItemStack stack, int index) {
        return SinkBlockEntity.canFill(stack)
                ? moveItemStackTo(stack, SinkBlockEntity.INPUT, SinkBlockEntity.INPUT + 1, false)
                : swapInventoryAndHotbar(stack, index);
    }
}
