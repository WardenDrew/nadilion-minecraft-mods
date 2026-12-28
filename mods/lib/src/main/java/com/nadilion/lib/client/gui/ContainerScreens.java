package com.nadilion.lib.client.gui;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ContainerScreens {
    private ContainerScreens() {}

    @FunctionalInterface
    public interface Factory<M extends AbstractContainerMenu> {
        AbstractContainerScreen<M> create(M menu, Inventory inventory, Component title);
    }

    public static <M extends AbstractContainerMenu> void register(MenuType<M> type, Factory<M> factory) {
        MenuScreens.register(type, factory::create);
    }
}
