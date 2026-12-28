package com.nadilion.spawners.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nadilion.spawners.SpawnerItemData;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class SpawnerTooltipMixin {
    @WrapOperation(method = "addDetailsToTooltip", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Spawner;appendHoverText(Lnet/minecraft/world/item/component/TypedEntityData;Ljava/util/function/Consumer;Ljava/lang/String;)V"))
    private void ndln_spawners$showSpawnerContents(TypedEntityData<BlockEntityType<?>> blockData, Consumer<Component> tooltip,
            String spawnDataKey, Operation<Void> original) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.is(Items.SPAWNER)) {
            original.call(blockData, tooltip, spawnDataKey);
            return;
        }

        Component mobName = SpawnerItemData.getSilkTouchType(stack).map(EntityType::getDescription)
                .orElseGet(() -> Spawner.getSpawnEntityDisplayName(blockData, spawnDataKey));
        if (mobName == null) {
            mobName = EntityTypes.ZOMBIE.getDescription();
        }
        tooltip.accept(Component.translatable("block.ndln_spawners.spawner.contains", mobName)
                .withStyle(ChatFormatting.GRAY));
    }
}
