package com.nadilion.lib.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class ContainerPanel {
    private ContainerPanel() {
    }

    public static void draw(GuiGraphicsExtractor graphics, AbstractContainerMenu menu,
            int leftPos, int topPos, int imageWidth, int imageHeight) {
        int right = leftPos + imageWidth;
        int bottom = topPos + imageHeight;
        graphics.fill(leftPos, topPos, right, bottom, 0xFF252525);
        graphics.fill(leftPos + 1, topPos + 1, right - 1, bottom - 1, 0xFF555555);
        graphics.fill(leftPos + 1, topPos + 1, right - 2, bottom - 2, 0xFFFFFFFF);
        graphics.fill(leftPos + 3, topPos + 3, right - 3, bottom - 3, 0xFFC6C6C6);

        for (var slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            graphics.fill(x, y, x + 18, y + 18, 0xFFFFFFFF);
            graphics.fill(x, y, x + 17, y + 17, 0xFF373737);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
        }
    }
}
