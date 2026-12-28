package com.nadilion.decoration.block;

import com.nadilion.decoration.NadilionDecoration;
import com.nadilion.decoration.menu.SinkMenu;
import com.nadilion.lib.inventory.InventoryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.state.BlockState;

public final class SinkBlockEntity extends InventoryBlockEntity implements WorldlyContainer {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int FILL_TICKS = 20;
    private static final int[] INPUT_SLOTS = {INPUT};
    private static final int[] OUTPUT_SLOTS = {OUTPUT};
    private static final int[] NO_SLOTS = {};

    private final int[] progress = {0};

    public SinkBlockEntity(BlockPos pos, BlockState state) {
        super(NadilionDecoration.SINK_BLOCK_ENTITY, pos, state, 2);
    }

    public static boolean canFill(ItemStack stack) {
        return stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE);
    }

    static ItemStack filledContainer(ItemStack stack) {
        if (stack.is(Items.BUCKET)) {
            return new ItemStack(Items.WATER_BUCKET);
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            return PotionContents.createItemStack(Items.POTION, Potions.WATER);
        }
        return ItemStack.EMPTY;
    }

    void fillTick() {
        ItemStack input = getItem(INPUT);
        ItemStack output = getItem(OUTPUT);
        ItemStack filled = filledContainer(input);
        if (filled.isEmpty() || (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(filled, output)
                || output.getCount() >= output.getMaxStackSize()))) {
            progress[0] = 0;
            return;
        }
        if (++progress[0] < FILL_TICKS) {
            return;
        }
        progress[0] = 0;
        input.shrink(1);
        if (output.isEmpty()) {
            setItem(OUTPUT, filled);
        } else {
            output.grow(1);
            setChanged();
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == INPUT && !ItemStack.isSameItemSameComponents(getItem(INPUT), stack)) {
            progress[0] = 0;
        }
        super.setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == INPUT && canFill(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction face) {
        if (face == Direction.DOWN) {
            return OUTPUT_SLOTS;
        }
        return canInsertFrom(face) ? INPUT_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction face) {
        return canInsertFrom(face) && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
        return face == Direction.DOWN && slot == OUTPUT;
    }

    private boolean canInsertFrom(Direction face) {
        return face == Direction.UP || face == getBlockState().getValue(SinkBlock.FACING).getOpposite();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.ndln_decoration.sink");
    }

    @Override
    protected SinkMenu createMenu(int containerId, Inventory inventory) {
        return new SinkMenu(containerId, inventory, this, DataSlot.shared(progress, 0));
    }
}
