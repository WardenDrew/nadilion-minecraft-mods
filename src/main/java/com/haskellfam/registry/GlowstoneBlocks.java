package com.haskellfam.registry;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class GlowstoneBlocks {
    private GlowstoneBlocks() {
    }

    public static void register() {
        Identifier id = Identifier.fromNamespaceAndPath("haskellfam", "glowstone_glass");
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new GlowstoneGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                        .lightLevel(state -> 15)
                        .setId(blockKey)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        BlockItem item = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        item.registerBlocks(Item.BY_BLOCK, item);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("colored_blocks"))).register(output -> output.accept(item));
    }

    private static final class GlowstoneGlassBlock extends TransparentBlock {
        private GlowstoneGlassBlock(Properties properties) {
            super(properties);
        }
    }
}
