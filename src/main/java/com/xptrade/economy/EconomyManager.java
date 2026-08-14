package com.xptrade.economy;

import com.xptrade.XpTradePlugin;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;

public final class EconomyManager {

    private final XpTradePlugin plugin;
    private Economy economy;

    public EconomyManager(XpTradePlugin plugin) {
        this.plugin = plugin;
    }

    public void tryHook() {
        ServicesManager servicesManager = Bukkit.getServicesManager();
        RegisteredServiceProvider<Economy> provider = servicesManager.getRegistration(Economy.class);
        if (provider != null) {
            economy = provider.getProvider();
            plugin.getLogger().info("Hooked into Vault economy: " + economy.getName());
        }
    }

    public boolean isHooked() {
        return economy != null;
    }

    public String getEconomyName() {
        return economy != null ? economy.getName() : "none";
    }

    public boolean has(OfflinePlayer player, double amount) {
        return economy != null && economy.has(player, amount);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        return economy != null && economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        return economy != null && economy.depositPlayer(player, amount).transactionSuccess();
    }

    public String format(double amount) {
        return economy != null ? economy.format(amount) : String.format("%.2f", amount);
    }
}
