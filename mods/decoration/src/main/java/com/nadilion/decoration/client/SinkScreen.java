package com.nadilion.decoration.client;

import com.nadilion.decoration.menu.SinkMenu;
import com.nadilion.lib.client.gui.ContainerPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SinkScreen extends AbstractContainerScreen<SinkMenu> {
    private static final Identifier FILL_ARROW = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Component INPUT = Component.translatable("container.ndln_decoration.sink.input");
    private static final Component OUTPUT = Component.translatable("container.ndln_decoration.sink.output");

    public SinkScreen(SinkMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        ContainerPanel.draw(graphics, menu, leftPos, topPos, imageWidth, imageHeight);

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
