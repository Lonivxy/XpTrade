package com.xptrade;

import com.xptrade.command.XpBuyCommand;
import com.xptrade.command.XpSellCommand;
import com.xptrade.economy.EconomyManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class XpTradePlugin extends JavaPlugin {

    private EconomyManager economyManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        economyManager = new EconomyManager(this);
        economyManager.tryHook();

        PluginCommand buyCommand = getCommand("xpbuy");
        if (buyCommand != null) {
            XpBuyCommand executor = new XpBuyCommand(this, economyManager);
            buyCommand.setExecutor(executor);
            buyCommand.setTabCompleter(executor);
        }

        PluginCommand sellCommand = getCommand("xpsell");
        if (sellCommand != null) {
            XpSellCommand executor = new XpSellCommand(this, economyManager);
            sellCommand.setExecutor(executor);
            sellCommand.setTabCompleter(executor);
        }

        if (economyManager.isHooked()) {
            getLogger().info("Connected to economy: " + economyManager.getEconomyName());
        } else {
            getLogger().warning("No Vault economy found. /xpbuy and /xpsell are disabled until you install "
                    + "Vault and an economy plugin (for example EssentialsX).");
        }
    }

    @Override
    public void onDisable() {
        // Nothing to persist.
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}
