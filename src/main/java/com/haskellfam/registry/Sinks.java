package com.haskellfam.registry;

import com.haskellfam.block.SinkBlock;
import com.haskellfam.block.SinkBlockEntity;
import com.haskellfam.menu.SinkMenu;
import java.util.Set;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class Sinks {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("haskellfam", "sink");
    private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ID);
    public static final Block BLOCK = Registry.register(BuiltInRegistries.BLOCK, BLOCK_KEY,
            new SinkBlock(BlockBehaviour.Properties.of().setId(BLOCK_KEY).mapColor(MapColor.TERRACOTTA_RED)
                    .strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()));
    public static final BlockEntityType<SinkBlockEntity> BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, ID, new BlockEntityType<>(SinkBlockEntity::new, Set.of(BLOCK)));
    public static final MenuType<SinkMenu> MENU = Registry.register(BuiltInRegistries.MENU, ID,
            new MenuType<>(SinkMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private Sinks() {
    }

    public static void register() {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, ID);
        BlockItem item = new BlockItem(BLOCK, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        item.registerBlocks(Item.BY_BLOCK, item);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("functional_blocks"))).register(output -> output.accept(item));
    }
}
