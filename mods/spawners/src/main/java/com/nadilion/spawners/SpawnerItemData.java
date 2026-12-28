package com.nadilion.spawners;

import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class SpawnerItemData {
    private static final String ENTITY = "ndln_spawners_spawner_entity";
    private static final String OLD_ENTITY = "haskellfam_spawner_entity";

    private SpawnerItemData() {
    }

    public static void migrateLegacyData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        var tag = data.copyTag();
        if (tag.contains(OLD_ENTITY)) {
            // A spawner can itself contain a renamed mob. Preserve unknown IDs verbatim.
            tag.getString(ENTITY).or(() -> tag.getString(OLD_ENTITY)).ifPresent(saved -> {
                String id = resolve(saved).map(EntityType::getKey).map(Identifier::toString).orElse(saved);
                tag.putString(ENTITY, id);
                tag.remove(OLD_ENTITY);
                CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
            });
        }
    }

    private static Optional<EntityType<?>> resolve(String id) {
        return Optional.ofNullable(Identifier.tryParse(id)).flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }

    public static Optional<EntityType<?>> getSilkTouchType(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = data.copyTag();
        return tag.getString(ENTITY).or(() -> tag.getString(OLD_ENTITY)).flatMap(SpawnerItemData::resolve);
    }
}
