package com.nadilion.farming;

import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class NadilionFarming implements ModInitializer {
    @Override
    public void onInitialize() {
        var registry = ModRegistry.fromHaskellFam("ndln_farming");
        Block crop = registry.block("wildflowers", WildflowerCrop::new, BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT));
        BlockItem wildflowerSeed = registry.blockItem("wildflower_seed", crop, new Item.Properties());
        registry.creativeTab("natural_blocks", wildflowerSeed);

        Item grassSeed = registry.item("grass_seed", GrassSeedItem::new, new Item.Properties());
        registry.creativeTab("natural_blocks", grassSeed);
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
