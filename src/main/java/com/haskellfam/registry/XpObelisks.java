package com.haskellfam.registry;

import com.haskellfam.block.XpObeliskBlock;
import com.haskellfam.block.XpObeliskBlockEntity;
import com.haskellfam.menu.XpObeliskMenu;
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

public final class XpObelisks {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("haskellfam", "xp_obelisk");
    private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ID);
    public static final Block BLOCK = Registry.register(BuiltInRegistries.BLOCK, BLOCK_KEY,
            new XpObeliskBlock(BlockBehaviour.Properties.of().setId(BLOCK_KEY).mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 6.0F).lightLevel(state -> 7).sound(SoundType.SCULK_CATALYST).requiresCorrectToolForDrops().noOcclusion()));
    public static final BlockEntityType<XpObeliskBlockEntity> BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, ID, new BlockEntityType<>(XpObeliskBlockEntity::new, Set.of(BLOCK)));
    public static final MenuType<XpObeliskMenu> MENU = Registry.register(BuiltInRegistries.MENU, ID,
            new MenuType<>(XpObeliskMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private XpObelisks() {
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
