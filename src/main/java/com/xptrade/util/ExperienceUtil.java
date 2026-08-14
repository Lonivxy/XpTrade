package com.xptrade.util;

import org.bukkit.entity.Player;

/** Helpers for precise experience level manipulation. */
public final class ExperienceUtil {

    private ExperienceUtil() {
    }

    /** Adds experience levels while keeping the player's progress toward the next level. */
    public static void addLevels(Player player, int levels) {
        if (levels <= 0) {
            return;
        }
        setLevelAndProgress(player, player.getLevel() + levels, player.getExp());
    }

    /** Removes experience levels while keeping the player's progress toward the next level. */
    public static void removeLevels(Player player, int levels) {
        if (levels <= 0) {
            return;
        }
        setLevelAndProgress(player, Math.max(0, player.getLevel() - levels), player.getExp());
    }

    /** Adds raw experience points. */
    public static void addExperience(Player player, int points) {
        if (points <= 0) {
            return;
        }
        player.giveExp(points);
    }

    /** Removes raw experience points. */
    public static void removeExperience(Player player, int points) {
        if (points <= 0) {
            return;
        }
        player.giveExp(-points);
    }

    /** Total XP points the player currently has (levels plus current progress). */
    public static int getTotalExperience(Player player) {
        int level = player.getLevel();
        int progress = (int) Math.round(player.getExp() * experienceToNextLevel(level));
        return getExperienceFromLevel(level) + progress;
    }

    /** XP points required to advance the given number of levels, starting from the given level. */
    public static int experienceForLevels(int startLevel, int levels) {
        return getExperienceFromLevel(startLevel + levels) - getExperienceFromLevel(startLevel);
    }

    /** Sets the player's level and progress (0.0 - 1.0) and syncs their total XP. */
    public static void setLevelAndProgress(Player player, int level, float progress) {
        int clampedLevel = Math.max(0, level);
        float clampedProgress = Math.max(0.0f, Math.min(progress, 0.9999f));
        int totalExperience = getExperienceFromLevel(clampedLevel)
                + (int) Math.round(clampedProgress * experienceToNextLevel(clampedLevel));

        player.setTotalExperience(0);
        player.setLevel(clampedLevel);
        player.setExp(clampedProgress);
        player.setTotalExperience(totalExperience);
    }

    /** Total XP points needed to reach the given level from zero. */
    public static int getExperienceFromLevel(int level) {
        int total = 0;
        for (int i = 0; i < level; i++) {
            total += experienceToNextLevel(i);
        }
        return total;
    }

    /** XP points required to advance from the given level to the next one. */
    public static int experienceToNextLevel(int level) {
        if (level >= 31) {
            return 9 * level - 158;
        }
        if (level >= 16) {
            return 5 * level - 38;
        }
        return 2 * level + 7;
    }
}
