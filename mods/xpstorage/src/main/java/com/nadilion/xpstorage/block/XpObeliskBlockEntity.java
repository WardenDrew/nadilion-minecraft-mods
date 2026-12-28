package com.nadilion.xpstorage.block;

import com.nadilion.xpstorage.item.XpGemItem;
import com.nadilion.xpstorage.menu.XpObeliskMenu;
import com.nadilion.xpstorage.registry.XpObelisks;
import com.nadilion.lib.inventory.InventoryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;

public final class XpObeliskBlockEntity extends InventoryBlockEntity {

    public XpObeliskBlockEntity(BlockPos pos, BlockState state) {
        super(XpObelisks.BLOCK_ENTITY, pos, state, 1);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && stack.getItem() instanceof XpGemItem;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        ContainerHelper.saveAllItems(output, getItems());
        return output.buildResult();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.ndln_xpstorage.xp_obelisk");
    }

    @Override
    protected XpObeliskMenu createMenu(int id, Inventory inventory) {
        return new XpObeliskMenu(id, inventory, this);
    }
}
