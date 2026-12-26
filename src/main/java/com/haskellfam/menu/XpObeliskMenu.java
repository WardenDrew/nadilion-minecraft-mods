package com.haskellfam.menu;

import com.haskellfam.item.XpGemItem;
import com.haskellfam.registry.XpObelisks;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class XpObeliskMenu extends AbstractContainerMenu {
    // The low bit selects the direction. Zero levels means transfer all available points.
    public static final int DEPOSIT_ALL = 0;
    public static final int WITHDRAW_ALL = 1;
    public static final int MAX_LEVELS = levelsFor(XpGemItem.CAPACITY);
    public static final int REPAIR = 2 * (MAX_LEVELS + 1);
    private final Container obelisk;

    public XpObeliskMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(1));
    }

    public XpObeliskMenu(int id, Inventory inventory, Container obelisk) {
        super(XpObelisks.MENU, id);
        this.obelisk = obelisk;
        addSlot(new Slot(obelisk, 0, 10, 23) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof XpGemItem;
            }
        });
        addStandardInventorySlots(inventory, 8, 130);
    }

    @Override
    public boolean stillValid(Player player) {
        return obelisk.stillValid(player);
    }

    public ItemStack gem() {
        return obelisk.getItem(0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (stack.isEmpty() || !(index == 0 ? moveItemStackTo(stack, 1, slots.size(), true)
                : moveItemStackTo(stack, 0, 1, false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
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
                long balance = playerPoints(player) - change;
                int level = levelsFor(balance);
                server.setExperienceLevels(level);
                server.setExperiencePoints((int) (balance - pointsFor(level)));
                server.totalExperience = Math.max(0, server.totalExperience - change);
            }
        }
        if (change == 0) {
            return false;
        }
        XpGemItem.setStoredPoints(gem(), stored + change);
        obelisk.setChanged();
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
            return deposit ? (int) Math.min(playerPoints(player), room) : -available;
        }
        long change = levelCost(player, deposit ? -levels : levels);
        return change > room || change < -available ? 0 : (int) change;
    }

    // Preserve progress through the level to the nearest whole point.
    public static long levelCost(Player player, int levelDelta) {
        int target = player.experienceLevel + levelDelta;
        if (target < 0) {
            return 0;
        }
        long base = pointsFor(target);
        long cost = pointsFor(target + 1) - base;
        long progress = Math.min(cost - 1, Math.round(player.experienceProgress * (double) cost));
        return playerPoints(player) - base - progress;
    }

    private static long playerPoints(Player player) {
        int cost = player.getXpNeededForNextLevel();
        return pointsFor(player.experienceLevel) + Math.min(cost - 1, Math.round(player.experienceProgress * cost));
    }

    // Cumulative sums of vanilla's three level-cost bands.
    private static long pointsFor(long level) {
        if (level <= 16) {
            return level * (level + 6);
        }
        if (level <= 31) {
            return (5 * level * level - 81 * level + 720) / 2;
        }
        return (9 * level * level - 325 * level + 4440) / 2;
    }

    public static int levelsFor(long points) {
        int low = 0;
        int high = 1;
        while (pointsFor(high) <= points) {
            high *= 2;
        }
        while (high - low > 1) {
            int mid = (high + low) / 2;
            if (pointsFor(mid) <= points) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
