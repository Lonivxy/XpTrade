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

    private static final List<String> SUGGESTIONS = List.of("all", "1", "5", "10", "25", "50", "100");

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

        int levels;
        boolean sellAll = args.length > 0 && args[0].equalsIgnoreCase("all");
        if (args.length == 0) {
            levels = 1;
        } else if (sellAll) {
            if (!plugin.getConfig().getBoolean("sell.allow-all", true)) {
                sender.sendMessage(red("Selling all levels at once is disabled on this server."));
                return true;
            }
            levels = player.getLevel();
            if (levels < 1) {
                sender.sendMessage(red("You don't have any levels to sell."));
                return true;
            }
        } else {
            levels = parseInt(args[0]);
            if (levels < 1) {
                sender.sendMessage(red("Usage: /xpsell [amount|all]"));
                return true;
            }
        }

        int maxLevels = plugin.getConfig().getInt("sell.max-levels", 100);
        if (maxLevels > 0 && levels > maxLevels) {
            if (sellAll) {
                levels = maxLevels;
            } else {
                sender.sendMessage(red("You can only sell up to " + maxLevels + " levels at once."));
                return true;
            }
        }

        if (player.getLevel() < levels) {
            sender.sendMessage(red("You don't have " + levels + " " + plural(levels) + " to sell."));
            return true;
        }

        double pricePerLevel = Math.max(0.0, plugin.getConfig().getDouble("sell.price-per-level", 400.0));
        double totalPrice = pricePerLevel * levels;
        String priceText = economy.format(totalPrice);

        if (!economy.deposit(player, totalPrice)) {
            sender.sendMessage(red("The sale failed. Your levels were not removed."));
            return true;
        }

        ExperienceUtil.removeLevels(player, levels);
        sender.sendMessage(green("You sold " + levels + " " + plural(levels) + " for " + priceText + "."));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> matches = new ArrayList<>();
            for (String suggestion : SUGGESTIONS) {
                if (suggestion.startsWith(args[0])) {
                    matches.add(suggestion);
                }
            }
            return matches;
        }
        return List.of();
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String plural(int count) {
        return count == 1 ? "level" : "levels";
    }

    private static Component red(String message) {
        return Component.text(message).color(NamedTextColor.RED);
    }

    private static Component green(String message) {
        return Component.text(message).color(NamedTextColor.GREEN);
    }
}
