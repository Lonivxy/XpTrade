package com.xptrade.command;

import com.xptrade.XpTradePlugin;
import com.xptrade.economy.EconomyManager;
import com.xptrade.util.ExperienceUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class XpBuyCommand implements CommandExecutor, TabCompleter {

    private static final List<String> AMOUNT_SUGGESTIONS = List.of("1", "5", "10", "25", "50", "100");
    private static final List<String> UNIT_SUGGESTIONS = List.of("levels", "exp");

    private final XpTradePlugin plugin;
    private final EconomyManager economy;

    public XpBuyCommand(XpTradePlugin plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(red("Only players can use this command."));
            return true;
        }

        if (!economy.isHooked()) {
            sender.sendMessage(red("The economy is not available. Ask an admin to install Vault and an economy plugin."));
            return true;
        }

        TradeUnit unit = parseUnit(args);
        if (unit == null) {
            sender.sendMessage(red("Usage: /xpbuy [amount] [levels|exp]"));
            return true;
        }

        int amount = args.length == 0 ? 1 : parseInt(args[0]);
        if (amount < 1) {
            sender.sendMessage(red("Usage: /xpbuy [amount] [levels|exp]"));
            return true;
        }

        int xpAmount = 0;
        double price;
        if (unit == TradeUnit.LEVELS) {
            int maxLevels = plugin.getConfig().getInt("buy.max-levels", 100);
            if (maxLevels > 0 && amount > maxLevels) {
                sender.sendMessage(red("You can only buy up to " + maxLevels + " levels at once."));
                return true;
            }
            xpAmount = ExperienceUtil.experienceForLevels(player.getLevel(), amount);
            price = Math.max(0.0, plugin.getConfig().getDouble("buy.price-per-xp", 0.05)) * xpAmount;
        } else {
            int maxXp = plugin.getConfig().getInt("buy.max-xp", 100000);
            if (maxXp > 0 && amount > maxXp) {
                sender.sendMessage(red("You can only buy up to " + maxXp + " XP at once."));
                return true;
            }
            xpAmount = amount;
            price = Math.max(0.0, plugin.getConfig().getDouble("buy.price-per-xp", 0.05)) * amount;
        }

        String priceText = economy.format(price);
        String tradeDetail = unit == TradeUnit.LEVELS ? " (" + xpAmount + " XP)" : "";

        if (!economy.has(player, price)) {
            sender.sendMessage(red("You need " + priceText + " to buy " + amount + " " + unit.label(amount) + tradeDetail + "."));
            return true;
        }

        if (!economy.withdraw(player, price)) {
            sender.sendMessage(red("The purchase failed. No money was taken."));
            return true;
        }

        if (unit == TradeUnit.LEVELS) {
            ExperienceUtil.addLevels(player, amount);
        } else {
            ExperienceUtil.addExperience(player, amount);
        }
        sender.sendMessage(green("You bought " + amount + " " + unit.label(amount) + tradeDetail + " for " + priceText + "."));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(AMOUNT_SUGGESTIONS, args[0]);
        }
        if (args.length == 2) {
            return filter(UNIT_SUGGESTIONS, args[1]);
        }
        return List.of();
    }

    private static TradeUnit parseUnit(String[] args) {
        if (args.length < 2) {
            return TradeUnit.LEVELS;
        }
        return TradeUnit.fromName(args[1]);
    }

    private static List<String> filter(List<String> suggestions, String prefix) {
        List<String> matches = new ArrayList<>();
        for (String suggestion : suggestions) {
            if (suggestion.startsWith(prefix)) {
                matches.add(suggestion);
            }
        }
        return matches;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static Component red(String message) {
        return Component.text(message).color(NamedTextColor.RED);
    }

    private static Component green(String message) {
        return Component.text(message).color(NamedTextColor.GREEN);
    }
}
