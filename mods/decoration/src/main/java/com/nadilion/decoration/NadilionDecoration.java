package com.nadilion.decoration;

import com.nadilion.decoration.block.SinkBlock;
import com.nadilion.decoration.block.SinkBlockEntity;
import com.nadilion.decoration.menu.SinkMenu;
import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class NadilionDecoration implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_decoration");
    private static final String SINK_PATH = "sink";
    private static final Block SINK = REGISTRY.block(SINK_PATH, SinkBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED)
                    .strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion());
    public static final BlockEntityType<SinkBlockEntity> SINK_BLOCK_ENTITY =
            REGISTRY.blockEntity(SINK_PATH, SinkBlockEntity::new, SINK);
    public static final MenuType<SinkMenu> SINK_MENU = REGISTRY.menu(SINK_PATH, SinkMenu::new);

    @Override
    public void onInitialize() {
        REGISTRY.creativeTab("functional_blocks", REGISTRY.blockItem(SINK_PATH, SINK));

        Block block = REGISTRY.block("glowstone_glass", GlowstoneGlassBlock::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).lightLevel(state -> 15));
        BlockItem item = REGISTRY.blockItem("glowstone_glass", block);
        REGISTRY.creativeTab("colored_blocks", item);
    }

    private static final class GlowstoneGlassBlock extends TransparentBlock {
        private GlowstoneGlassBlock(Properties properties) {
            super(properties);
        }
    }
}
