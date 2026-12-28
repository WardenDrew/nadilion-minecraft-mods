package com.nadilion.spawners.mixin;

import com.nadilion.spawners.SpawnerItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SpawnerBlock.class)
abstract class SpawnerPlacementMixin extends BaseEntityBlock {
    protected SpawnerPlacementMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !stack.is(Items.SPAWNER)
                || !(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) {
            return;
        }

        // Restore only the mob ID so survival placement does not require operator-only block entity data.
        EntityType<?> mob = SpawnerItemData.getSilkTouchType(stack).orElse(null);
        if (mob == null && !stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
            mob = EntityTypes.ZOMBIE;
        }
        if (mob != null) {
            spawner.setEntityId(mob, level.getRandom());
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }
}
