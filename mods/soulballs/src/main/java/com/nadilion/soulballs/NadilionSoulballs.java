package com.nadilion.soulballs;

import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

public final class NadilionSoulballs implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_soulballs");

    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, REGISTRY.id("soulball_blacklist"));
    public static final TagKey<EntityType<?>> EASY_CAPTURE = TagKey.create(Registries.ENTITY_TYPE, REGISTRY.id("soulball_easy_capture"));
    public static final EntityType<SoulballProjectile> PROJECTILE = REGISTRY.entity("soulball",
            EntityType.Builder.<SoulballProjectile>of(SoulballProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(2));
    public static final Item EMPTY = REGISTRY.item("soulball", SoulballItem::new, new Item.Properties().stacksTo(64));
    public static final Item FILLED = REGISTRY.item("filled_soulball", SoulballItem::new, new Item.Properties().stacksTo(1));
    private static final Item COLD_CORE = REGISTRY.item("cold_soulball_core");
    private static final Item FUSED_CORE = REGISTRY.item("fused_soulball_core");

    @Override
    public void onInitialize() {
        REGISTRY.creativeTab("tools_and_utilities", EMPTY);
        REGISTRY.creativeTab("ingredients", COLD_CORE, FUSED_CORE);
    }
}
