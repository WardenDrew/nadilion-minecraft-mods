package com.nadilion.sculkplus;

import com.nadilion.lib.registry.ModRegistry;
import com.nadilion.sculkplus.entity.SculkMite;
import com.nadilion.sculkplus.entity.SculkWalker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class NadilionSculkPlus implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_sculkplus");

    public static final EntityType<SculkMite> MITE = REGISTRY.entity("sculk_mite",
            EntityType.Builder.of(SculkMite::new, MobCategory.MONSTER)
                    .sized(0.45F, 0.32F).eyeHeight(0.18F).noLootTable());
    public static final EntityType<SculkWalker> WALKER = REGISTRY.entity("sculk_walker",
            EntityType.Builder.of(SculkWalker::new, MobCategory.MONSTER)
                    .sized(1.4F, 1.15F).eyeHeight(0.8F));

    public static final SoundEvent WALKER_AMBIENT = REGISTRY.sound("entity.sculk_walker.ambient");
    public static final SoundEvent WALKER_STEP = REGISTRY.sound("entity.sculk_walker.step");
    public static final SoundEvent WALKER_ATTACK = REGISTRY.sound("entity.sculk_walker.attack");
    public static final SoundEvent WALKER_HURT = REGISTRY.sound("entity.sculk_walker.hurt");
    public static final SoundEvent WALKER_DEATH = REGISTRY.sound("entity.sculk_walker.death");
    public static final SoundEvent WALKER_SPAWN = REGISTRY.sound("entity.sculk_walker.spawn");

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(MITE, SculkMite.createAttributes());
        FabricDefaultAttributeRegistry.register(WALKER, SculkWalker.createAttributes());
        REGISTRY.creativeTab("spawn_eggs", REGISTRY.spawnEgg(MITE), REGISTRY.spawnEgg(WALKER));
        REGISTRY.creativeTab("ingredients", REGISTRY.item("sculk_chitin"));
    }
}
