package com.xptrade.command;

import java.util.Locale;

/** The unit a player wants to trade: whole levels or raw experience points. */
public enum TradeUnit {
    LEVELS,
    EXP;

    /**
     * Parses a unit keyword. Returns {@code null} for unknown keywords so the
     * caller can show a usage message.
     */
    public static TradeUnit fromName(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "level", "levels", "lvl", "l" -> LEVELS;
            case "exp", "xp", "point", "points" -> EXP;
            default -> null;
        };
    }

    public String label(int count) {
        return this == LEVELS ? (count == 1 ? "level" : "levels") : "XP";
    }
}
