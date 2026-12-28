package com.nadilion.lib.experience;

import net.minecraft.world.entity.player.Player;

/** Spendable XP comes from level and progress, not the player's lifetime counter. */
public final class Experience {
    // Largest level whose cumulative XP fits in a signed long.
    private static final int MAX_LEVEL = 1_431_655_783;

    private Experience() {}

    // Preserve progress through the level to the nearest whole point.
    public static long levelCost(Player player, int levelDelta) {
        long target = (long) player.experienceLevel + levelDelta;
        if (target < 0 || target >= MAX_LEVEL) {
            return 0;
        }
        long base = pointsFor(target);
        long cost = pointsFor(target + 1) - base;
        long progress = Math.min(cost - 1, Math.round(player.experienceProgress * (double) cost));
        return playerPoints(player) - base - progress;
    }

    public static long playerPoints(Player player) {
        int cost = player.getXpNeededForNextLevel();
        return pointsFor(player.experienceLevel) + Math.min(cost - 1, Math.round(player.experienceProgress * cost));
    }

    // Cumulative sums of vanilla's three level-cost bands.
    public static long pointsFor(long level) {
        if (level < 0 || level > MAX_LEVEL) {
            throw new IllegalArgumentException("XP level out of range: " + level);
        }
        if (level <= 16) {
            return level * (level + 6);
        }
        if (level <= 31) {
            return (5 * level * level - 81 * level + 720) / 2;
        }
        // The doubled sum can use the unsigned high bit before division by two.
        return (level * (9 * level - 325) + 4440) >>> 1;
    }

    public static int levelsFor(long points) {
        int low = 0;
        int high = 1;
        while (high <= MAX_LEVEL && pointsFor(high) <= points) {
            low = high;
            high = (int) Math.min(MAX_LEVEL + 1L, high * 2L);
        }
        while (high - low > 1) {
            int mid = low + (high - low) / 2;
            if (pointsFor(mid) <= points) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
