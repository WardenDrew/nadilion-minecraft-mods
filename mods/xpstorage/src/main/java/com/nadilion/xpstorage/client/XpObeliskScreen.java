package com.nadilion.xpstorage.client;

import com.nadilion.xpstorage.item.XpGemItem;
import com.nadilion.xpstorage.menu.XpObeliskMenu;
import com.nadilion.lib.client.gui.ContainerPanel;
import com.nadilion.lib.experience.Experience;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class XpObeliskScreen extends AbstractContainerScreen<XpObeliskMenu> {
    private static final String KEY = "container.ndln_xpstorage.xp_obelisk.";
    private EditBox amount;
    private Button deposit;
    private Button withdraw;
    private Button depositAll;
    private Button withdrawAll;
    private Button repair;

    XpObeliskScreen(XpObeliskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 212);
        inventoryLabelY = 119;
    }

    @Override
    protected void init() {
        super.init();
        amount = addRenderableWidget(new EditBox(font, leftPos + 51, topPos + 44, 34, 15,
                amount, Component.translatable(KEY + "levels")));
        amount.setMaxLength(3);
        amount.setCentered(true);
        amount.setHint(Component.literal("1"));
        deposit = button("deposit", 8, 62, 79, b -> send(2 * levels()));
        withdraw = button("withdraw", 89, 62, 79, b -> send(2 * levels() + 1));
        depositAll = button("deposit_all", 8, 80, 79, b -> send(XpObeliskMenu.DEPOSIT_ALL));
        withdrawAll = button("withdraw_all", 89, 80, 79, b -> send(XpObeliskMenu.WITHDRAW_ALL));
        repair = button("repair", 8, 98, 160, b -> send(XpObeliskMenu.REPAIR));
        repair.setTooltip(Tooltip.create(Component.translatable(KEY + "repair_hint")));
        amount.setResponder(value -> updateButtons());
        updateButtons();
    }

    private Button button(String name, int x, int y, int width, Button.OnPress action) {
        return addRenderableWidget(Button.builder(Component.translatable(KEY + name), action)
                .bounds(leftPos + x, topPos + y, width, 17).build());
    }

    private int levels() {
        String value = amount.getValue();
        if (value.isEmpty()) {
            return 1;
        }
        return value.chars().allMatch(Character::isDigit) ? Integer.parseInt(value) : 0;
    }

    private void send(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    @Override
    protected void containerTick() {
        updateButtons();
    }

    private void updateButtons() {
        int stored = XpGemItem.storedPoints(menu.gem());
        int count = levels();
        boolean valid = !menu.gem().isEmpty() && count > 0 && count <= XpObeliskMenu.MAX_LEVELS;
        deposit.active = valid && XpObeliskMenu.transferAmount(minecraft.player, stored, count * 2) > 0;
        withdraw.active = valid && XpObeliskMenu.transferAmount(minecraft.player, stored, count * 2 + 1) < 0;
        depositAll.active = !menu.gem().isEmpty()
                && XpObeliskMenu.transferAmount(minecraft.player, stored, XpObeliskMenu.DEPOSIT_ALL) > 0;
        withdrawAll.active = XpObeliskMenu.transferAmount(minecraft.player, stored, XpObeliskMenu.WITHDRAW_ALL) < 0;
        deposit.setTooltip(valid && count <= minecraft.player.experienceLevel
                ? Tooltip.create(Component.translatable(KEY + "deposit_hint", Experience.levelCost(minecraft.player, -count)))
                : null);
        withdraw.setTooltip(valid
                ? Tooltip.create(Component.translatable(KEY + "withdraw_hint", -Experience.levelCost(minecraft.player, count)))
                : null);
        repair.active = stored > 0;
        amount.setTextColor(valid || menu.gem().isEmpty() ? 0xFFFFFFFF : 0xFFFF7777);
    }

    @Override
    protected boolean checkHotbarKeyPressed(KeyEvent event) {
        return !amount.isFocused() && super.checkHotbarKeyPressed(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        ContainerPanel.draw(graphics, menu, leftPos, topPos, imageWidth, imageHeight);
        graphics.fill(leftPos + 30, topPos + 19, leftPos + 168, topPos + 42, 0xFF0C2530);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        if (menu.gem().isEmpty()) {
            graphics.text(font, Component.translatable(KEY + "empty"), 35, 27, 0xFF93DDDE, false);
        } else {
            int stored = XpGemItem.storedPoints(menu.gem());
            graphics.text(font, Component.translatable(KEY + "stored", Experience.levelsFor(stored)),
                    35, 21, 0xFF7FFFF3, false);
            graphics.text(font, Component.translatable(KEY + "points", stored, XpGemItem.CAPACITY),
                    35, 31, 0xFFCCFF91, false);
        }
        graphics.text(font, Component.translatable(KEY + "levels"), 8, 48, 0xFF404040, false);
        graphics.text(font, Component.translatable(KEY + "player", minecraft.player.experienceLevel),
                94, 48, 0xFF164147, false);
    }
}
