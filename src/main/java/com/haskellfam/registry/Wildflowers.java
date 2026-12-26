package com.haskellfam.registry;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class Wildflowers {
    private Wildflowers() {
    }

    public static void register() {
        ResourceKey<Block> cropKey = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath("haskellfam", "wildflowers"));
        Block crop = Registry.register(BuiltInRegistries.BLOCK, cropKey,
                new WildflowerCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(cropKey)));

        ResourceKey<Item> seedKey = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("haskellfam", "wildflower_seed"));
        BlockItem seed = Registry.register(BuiltInRegistries.ITEM, seedKey,
                new BlockItem(crop, new Item.Properties().setId(seedKey)));
        seed.registerBlocks(Item.BY_BLOCK, seed);

        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("natural_blocks"))).register(output -> output.accept(seed));
    }

    private static final class WildflowerCrop extends CropBlock {
        private WildflowerCrop(Properties properties) {
            super(properties);
        }

        @Override
        protected ItemLike getBaseSeedId() {
            return asItem();
        }
    }
}
