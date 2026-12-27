package com.haskellfam.registry;

import com.haskellfam.entity.SculkMite;
import com.haskellfam.entity.SculkWalker;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class SculkCreatures {
    private static final ResourceKey<EntityType<?>> MITE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("sculk_mite"));
    private static final ResourceKey<EntityType<?>> WALKER_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("sculk_walker"));
    public static final EntityType<SculkMite> MITE = Registry.register(BuiltInRegistries.ENTITY_TYPE, MITE_KEY,
            EntityType.Builder.of(SculkMite::new, MobCategory.MONSTER)
                    .sized(0.45F, 0.32F).eyeHeight(0.18F).noLootTable().build(MITE_KEY));
    public static final EntityType<SculkWalker> WALKER = Registry.register(BuiltInRegistries.ENTITY_TYPE, WALKER_KEY,
            EntityType.Builder.of(SculkWalker::new, MobCategory.MONSTER)
                    .sized(1.4F, 1.15F).eyeHeight(0.8F).build(WALKER_KEY));

    public static final SoundEvent WALKER_AMBIENT = walkerSound("ambient");
    public static final SoundEvent WALKER_STEP = walkerSound("step");
    public static final SoundEvent WALKER_ATTACK = walkerSound("attack");
    public static final SoundEvent WALKER_HURT = walkerSound("hurt");
    public static final SoundEvent WALKER_DEATH = walkerSound("death");
    public static final SoundEvent WALKER_SPAWN = walkerSound("spawn");

    private SculkCreatures() {
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(MITE, SculkMite.createAttributes());
        FabricDefaultAttributeRegistry.register(WALKER, SculkWalker.createAttributes());
        Item miteEgg = registerSpawnEgg(MITE);
        Item walkerEgg = registerSpawnEgg(WALKER);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("spawn_eggs"))).register(output -> {
            output.accept(miteEgg);
            output.accept(walkerEgg);
        });

        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id("sculk_chitin"));
        Item chitin = Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> output.accept(chitin));
    }

    private static Item registerSpawnEgg(EntityType<?> type) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, EntityType.getKey(type).withSuffix("_spawn_egg"));
        return Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(type)));
    }

    private static SoundEvent walkerSound(String action) {
        Identifier id = id("entity.sculk_walker." + action);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("haskellfam", path);
    }
}
