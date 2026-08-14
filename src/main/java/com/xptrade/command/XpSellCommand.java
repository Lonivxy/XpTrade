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

public final class XpSellCommand implements CommandExecutor, TabCompleter {

    private static final List<String> AMOUNT_SUGGESTIONS = List.of("all", "1", "5", "10", "25", "50", "100");
    private static final List<String> UNIT_SUGGESTIONS = List.of("levels", "exp");

    private final XpTradePlugin plugin;
    private final EconomyManager economy;

    public XpSellCommand(XpTradePlugin plugin, EconomyManager economy) {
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
            sender.sendMessage(red("Usage: /xpsell [amount|all] [levels|exp]"));
            return true;
        }

        int amount;
        boolean sellAll = args.length > 0 && args[0].equalsIgnoreCase("all");
        if (args.length == 0) {
            amount = 1;
        } else if (sellAll) {
            if (unit == TradeUnit.EXP) {
                sender.sendMessage(red("You can't sell \"all\" XP. Please specify a number of XP points."));
                return true;
            }
            if (!plugin.getConfig().getBoolean("sell.allow-all", true)) {
                sender.sendMessage(red("Selling all levels at once is disabled on this server."));
                return true;
            }
            amount = player.getLevel();
            if (amount < 1) {
                sender.sendMessage(red("You don't have any levels to sell."));
                return true;
            }
        } else {
            amount = parseInt(args[0]);
            if (amount < 1) {
                sender.sendMessage(red("Usage: /xpsell [amount|all] [levels|exp]"));
                return true;
            }
        }

        int xpAmount = 0;
        double price;
        if (unit == TradeUnit.LEVELS) {
            int maxLevels = plugin.getConfig().getInt("sell.max-levels", 100);
            if (maxLevels > 0 && amount > maxLevels) {
                if (sellAll) {
                    amount = maxLevels;
                } else {
                    sender.sendMessage(red("You can only sell up to " + maxLevels + " levels at once."));
                    return true;
                }
            }
            if (player.getLevel() < amount) {
                sender.sendMessage(red("You don't have " + amount + " " + unit.label(amount) + " to sell."));
                return true;
            }
            xpAmount = ExperienceUtil.experienceForLevels(player.getLevel() - amount, amount);
            price = Math.max(0.0, plugin.getConfig().getDouble("sell.price-per-xp", 0.04)) * xpAmount;
        } else {
            int maxXp = plugin.getConfig().getInt("sell.max-xp", 100000);
            if (maxXp > 0 && amount > maxXp) {
                sender.sendMessage(red("You can only sell up to " + maxXp + " XP at once."));
                return true;
            }
            if (ExperienceUtil.getTotalExperience(player) < amount) {
                sender.sendMessage(red("You don't have " + amount + " XP to sell."));
                return true;
            }
            xpAmount = amount;
            price = Math.max(0.0, plugin.getConfig().getDouble("sell.price-per-xp", 0.04)) * amount;
        }

        String priceText = economy.format(price);
        String tradeDetail = unit == TradeUnit.LEVELS ? " (" + xpAmount + " XP)" : "";

        if (!economy.deposit(player, price)) {
            sender.sendMessage(red("The sale failed. Your XP was not removed."));
            return true;
        }

        if (unit == TradeUnit.LEVELS) {
            ExperienceUtil.removeLevels(player, amount);
        } else {
            ExperienceUtil.removeExperience(player, amount);
        }
        sender.sendMessage(green("You sold " + amount + " " + unit.label(amount) + tradeDetail + " for " + priceText + "."));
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
