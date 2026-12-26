package com.haskellfam.registry;

import com.haskellfam.entity.SoulballProjectile;
import com.haskellfam.item.SoulballItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

public final class Soulballs {
    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, id("soulball_blacklist"));
    public static final TagKey<EntityType<?>> EASY_CAPTURE = TagKey.create(Registries.ENTITY_TYPE, id("soulball_easy_capture"));
    public static final EntityType<SoulballProjectile> PROJECTILE = registerProjectile();
    public static final Item EMPTY = registerBall("soulball", 64);
    public static final Item FILLED = registerBall("filled_soulball", 1);
    private static final Item COLD_CORE = registerCore("cold_soulball_core");
    private static final Item FUSED_CORE = registerCore("fused_soulball_core");

    private Soulballs() {
    }

    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(EMPTY));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> {
                    output.accept(COLD_CORE);
                    output.accept(FUSED_CORE);
                });
    }

    private static EntityType<SoulballProjectile> registerProjectile() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id("soulball"));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder
                .<SoulballProjectile>of(SoulballProjectile::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(2).build(key));
    }

    private static Item registerBall(String name, int stackSize) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new SoulballItem(new Item.Properties().setId(key).stacksTo(stackSize)));
    }

    private static Item registerCore(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("haskellfam", path);
    }
}
