package com.nadilion.xpstorage.registry;

import static com.nadilion.xpstorage.NadilionXpStorage.REGISTRY;

import com.nadilion.xpstorage.block.XpObeliskBlock;
import com.nadilion.xpstorage.block.XpObeliskBlockEntity;
import com.nadilion.xpstorage.menu.XpObeliskMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class XpObelisks {
    private static final String PATH = "xp_obelisk";
    public static final Block BLOCK = REGISTRY.block(PATH, XpObeliskBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 6.0F).lightLevel(state -> 7).sound(SoundType.SCULK_CATALYST).requiresCorrectToolForDrops().noOcclusion());
    public static final BlockEntityType<XpObeliskBlockEntity> BLOCK_ENTITY =
            REGISTRY.blockEntity(PATH, XpObeliskBlockEntity::new, BLOCK);
    public static final MenuType<XpObeliskMenu> MENU = REGISTRY.menu(PATH, XpObeliskMenu::new);

    private XpObelisks() {
    }

    public static void register() {
        REGISTRY.creativeTab("functional_blocks", REGISTRY.blockItem(PATH, BLOCK));
    }
}
