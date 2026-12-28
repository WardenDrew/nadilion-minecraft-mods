package com.nadilion.xpstorage.item;

import com.nadilion.lib.experience.Experience;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public final class XpGemItem extends Item {
    private static final String LEGACY_XP_POINTS_KEY = "haskellfam_xp_points";
    private static final String XP_POINTS_KEY = "ndln_xpstorage_xp_points";
    private static final int POINTS_PER_TRANSFER = 5;
    public static final int CAPACITY = 50_000;
    private static final int TRANSFER_INTERVAL = 5;
    private static final int FAST_TRANSFER_INTERVAL = 1;
    private static final int ACCELERATION_TICKS = 100;
    private static final int HOLD_DURATION = 72000;
    private static final String EMPTY = "item.ndln_xpstorage.xp_gem.empty";
    private static final String FULL = "item.ndln_xpstorage.xp_gem.full";
    private static final String NOT_ENOUGH_XP = "item.ndln_xpstorage.xp_gem.not_enough_xp";
    private static final String PLAYER_XP_LIMIT = "item.ndln_xpstorage.xp_gem.player_xp_limit";
    public static final String NO_TARGET = "item.ndln_xpstorage.xp_gem.no_target";

    public XpGemItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isUsingItem()) {
            XpGemHold hold = ((XpGemHold.Access) player).ndln_xpstorage$getXpGemHold();
            if (level.isClientSide() && !hold.checkMode(player.isShiftKeyDown())) {
                return InteractionResult.CONSUME;
            }
            hold.start(player.isShiftKeyDown());
            player.startUsingItem(hand);
            if (!level.isClientSide()) {
                transferPoints(player, player.getItemInHand(hand), hold);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return HOLD_DURATION;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingTicks) {
        if (level.isClientSide() || !(user instanceof Player player)) {
            return;
        }
        XpGemHold hold = ((XpGemHold.Access) player).ndln_xpstorage$getXpGemHold();
        if (!hold.checkMode(player.isShiftKeyDown())) {
            player.stopUsingItem();
            return;
        }
        int elapsed = HOLD_DURATION - remainingTicks;
        int interval = elapsed < ACCELERATION_TICKS ? TRANSFER_INTERVAL : FAST_TRANSFER_INTERVAL;
        if (elapsed > 0 && elapsed % interval == 0) {
            transferPoints(player, stack, hold);
        }
    }

    private static void transferPoints(Player player, ItemStack stack, XpGemHold hold) {
        int stored = storedPoints(stack);
        int change;
        if (player.isShiftKeyDown()) {
            if (stored > CAPACITY - POINTS_PER_TRANSFER) {
                failedTransfer(player, stack, hold, FULL);
                return;
            }
            if (Experience.playerPoints(player) < POINTS_PER_TRANSFER) {
                failedTransfer(player, stack, hold, NOT_ENOUGH_XP);
                return;
            }
            change = POINTS_PER_TRANSFER;
        } else {
            if (stored == 0) {
                failedTransfer(player, stack, hold, EMPTY);
                return;
            }
            change = -Math.min(stored, POINTS_PER_TRANSFER);
            if (player.totalExperience > Integer.MAX_VALUE + change) {
                failedTransfer(player, stack, hold, PLAYER_XP_LIMIT);
                return;
            }
        }

        player.giveExperiencePoints(-change);
        setStoredPoints(stack, stored + change);
        hold.shouldShowFeedback(null);
        String action = change > 0 ? "item.ndln_xpstorage.xp_gem.deposited" : "item.ndln_xpstorage.xp_gem.withdrew";
        player.sendOverlayMessage(withBalance(stack, Component.translatable(action, Math.abs(change))));
    }

    private static void failedTransfer(Player player, ItemStack stack, XpGemHold hold, String feedback) {
        if (hold.shouldShowFeedback(feedback)) {
            player.sendOverlayMessage(withBalance(stack, Component.translatable(feedback)));
        }
    }

    public static Component withBalance(ItemStack stack, Component message) {
        return Component.translatable("item.ndln_xpstorage.xp_gem.feedback_balance", message,
                String.format(Locale.ROOT, "%,d", storedPoints(stack)), String.format(Locale.ROOT, "%,d", CAPACITY));
    }

    public static boolean canGiftTo(Player giver, Entity target) {
        return target instanceof Player recipient && recipient != giver && recipient.isAlive() && !recipient.isSpectator();
    }

    public static boolean gift(Player giver, Entity target, ItemStack stack) {
        if (!canGiftTo(giver, target)) {
            giver.sendOverlayMessage(withBalance(stack, Component.translatable(NO_TARGET)));
            return false;
        }
        Player recipient = (Player) target;
        int stored = storedPoints(stack);
        if (stored < POINTS_PER_TRANSFER) {
            giver.sendOverlayMessage(withBalance(stack, Component.translatable(EMPTY)));
        } else if (recipient.totalExperience > Integer.MAX_VALUE - POINTS_PER_TRANSFER) {
            giver.sendOverlayMessage(withBalance(stack, Component.translatable(PLAYER_XP_LIMIT)));
        } else {
            recipient.giveExperiencePoints(POINTS_PER_TRANSFER);
            setStoredPoints(stack, stored - POINTS_PER_TRANSFER);
            giver.sendOverlayMessage(withBalance(stack,
                    Component.translatable("item.ndln_xpstorage.xp_gem.gifted", POINTS_PER_TRANSFER, recipient.getDisplayName())));
            return true;
        }
        return false;
    }

    public static void migrateLegacyData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null && data.copyTag().contains(LEGACY_XP_POINTS_KEY)) {
            setStoredPoints(stack, storedPoints(stack));
        }
    }

    public static void setStoredPoints(ItemStack stack, int points) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
            data.remove(LEGACY_XP_POINTS_KEY);
            data.putInt(XP_POINTS_KEY, points);
        });
    }

    public static int storedPoints(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        return Math.max(0, tag.getIntOr(XP_POINTS_KEY, tag.getIntOr(LEGACY_XP_POINTS_KEY, 0)));
    }

    public static boolean matchesIgnoringStoredXp(ItemStack first, ItemStack second) {
        return first.getItem() instanceof XpGemItem
                && first.is(second.getItem()) && first.getCount() == second.getCount()
                && first.getComponentsPatch().forget(type -> type == DataComponents.CUSTOM_DATA)
                        .equals(second.getComponentsPatch().forget(type -> type == DataComponents.CUSTOM_DATA))
                && otherCustomData(first).equals(otherCustomData(second));
    }

    private static CompoundTag otherCustomData(ItemStack stack) {
        CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        data.remove(XP_POINTS_KEY);
        data.remove(LEGACY_XP_POINTS_KEY);
        return data;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int stored = Math.min(storedPoints(stack), CAPACITY);
        return stored == 0 ? 0 : 1 + 12 * stored / CAPACITY;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x80FF20;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.ndln_xpstorage.xp_gem.stored_xp", storedPoints(stack), CAPACITY));
        tooltip.accept(Component.translatable("item.ndln_xpstorage.xp_gem.controls"));
    }
}
