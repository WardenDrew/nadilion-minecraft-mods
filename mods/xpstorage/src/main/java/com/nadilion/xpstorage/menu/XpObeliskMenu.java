package com.nadilion.xpstorage.menu;

import com.nadilion.xpstorage.item.XpGemItem;
import com.nadilion.xpstorage.registry.XpObelisks;
import com.nadilion.lib.experience.Experience;
import com.nadilion.lib.inventory.ContainerMenu;
import com.nadilion.lib.inventory.FilteredSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class XpObeliskMenu extends ContainerMenu {
    // The low bit selects the direction. Zero levels means transfer all available points.
    public static final int DEPOSIT_ALL = 0;
    public static final int WITHDRAW_ALL = 1;
    public static final int MAX_LEVELS = Experience.levelsFor(XpGemItem.CAPACITY);
    public static final int REPAIR = 2 * (MAX_LEVELS + 1);

    public XpObeliskMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(1));
    }

    public XpObeliskMenu(int id, Inventory inventory, Container obelisk) {
        super(XpObelisks.MENU, id, obelisk);
        addSlot(new FilteredSlot(obelisk, 0, 10, 23, stack -> stack.getItem() instanceof XpGemItem));
        addStandardInventorySlots(inventory, 8, 130);
    }

    public ItemStack gem() {
        return container.getItem(0);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer server) || player.isSpectator() || !stillValid(player)
                || !(gem().getItem() instanceof XpGemItem) || button < 0 || button > REPAIR) {
            return false;
        }
        int stored = XpGemItem.storedPoints(gem());
        if (stored > XpGemItem.CAPACITY) {
            return false;
        }
        int change;
        if (button == REPAIR) {
            change = -repair(server, stored);
        } else {
            change = transferAmount(player, stored, button);
            if (change != 0) {
                long balance = Experience.playerPoints(player) - change;
                int level = Experience.levelsFor(balance);
                server.setExperienceLevels(level);
                server.setExperiencePoints((int) (balance - Experience.pointsFor(level)));
                server.totalExperience = Math.max(0, server.totalExperience - change);
            }
        }
        if (change == 0) {
            return false;
        }
        XpGemItem.setStoredPoints(gem(), stored + change);
        container.setChanged();
        player.getInventory().setChanged();
        broadcastChanges();
        player.level().playSound(null, player.blockPosition(), button == REPAIR
                ? SoundEvents.ANVIL_USE : SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.45F, 1.2F);
        return true;
    }

    private static int repair(ServerPlayer player, int stored) {
        var mending = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
        Inventory inventory = player.getInventory();
        int remaining = stored;
        // Inventory includes the hotbar, armor and offhand. Only charge for actual damage.
        for (int i = 0; i < inventory.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isDamaged() && EnchantmentHelper.getItemEnchantmentLevel(mending, stack) > 0) {
                int repaired = Math.min(stack.getDamageValue(), remaining * 2);
                stack.setDamageValue(stack.getDamageValue() - repaired);
                remaining -= (repaired + 1) / 2;
            }
        }
        return stored - remaining;
    }

    // Positive amounts go into the gem. Never use totalExperience as spendable XP:
    // enchanting and commands can change the player's level independently of that counter.
    public static int transferAmount(Player player, int stored, int button) {
        boolean deposit = (button & 1) == 0;
        int levels = button >> 1;
        int room = XpGemItem.CAPACITY - stored;
        int available = Math.min(stored, Integer.MAX_VALUE - player.totalExperience);
        if (levels == 0) {
            return deposit ? (int) Math.min(Experience.playerPoints(player), room) : -available;
        }
        long change = Experience.levelCost(player, deposit ? -levels : levels);
        return change > room || change < -available ? 0 : (int) change;
    }
}
