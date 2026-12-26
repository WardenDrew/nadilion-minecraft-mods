package com.haskellfam.client;

import com.haskellfam.menu.SinkMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SinkScreen extends AbstractContainerScreen<SinkMenu> {
    private static final Identifier FILL_ARROW = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Component INPUT = Component.translatable("container.haskellfam.sink.input");
    private static final Component OUTPUT = Component.translatable("container.haskellfam.sink.output");

    public SinkScreen(SinkMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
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

        int arrowX = leftPos + 76;
        int arrowY = topPos + SinkMenu.SLOT_Y;
        graphics.fill(arrowX, arrowY + 5, arrowX + 17, arrowY + 11, 0xFF969696);
        for (int column = 0; column < 7; column++) {
            graphics.fill(arrowX + 17 + column, arrowY + column,
                    arrowX + 18 + column, arrowY + 15 - column, 0xFF969696);
        }
        int filled = Math.round(menu.getFillProgress() * 24);
        if (filled > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FILL_ARROW, 24, 16, 0, 0, arrowX, arrowY, filled, 16);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(font, INPUT, SinkMenu.INPUT_X + (16 - font.width(INPUT)) / 2, 25, 0xFF404040, false);
        graphics.text(font, OUTPUT, SinkMenu.OUTPUT_X + (16 - font.width(OUTPUT)) / 2, 25, 0xFF404040, false);
    }
}
