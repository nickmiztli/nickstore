package com.example.nickstore;

import com.example.nickstore.economy.AlanWalletBridge;
import com.example.nickstore.economy.WalletBridge;
import com.example.nickstore.store.StoreService;
import com.example.nickstore.ui.ShopCommand;
import com.example.nickstore.ui.ShopMenu;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class NickStore extends JavaPlugin {
    private WalletBridge walletBridge;
    private StoreService storeService;
    private boolean economyReady;

    @Override
    public void onEnable() {
        if (!Bukkit.getPluginManager().isPluginEnabled("AlansTouch")) {
            getLogger().severe("Alans Touch no esta habilitado Desabilitando Nicks Store.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.walletBridge = new AlanWalletBridge();
        if (!this.walletBridge.isAvailable()) {
            getLogger().severe("PepitaWallet de alansTouch no esta disponible");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.storeService = new StoreService(this.walletBridge);
        this.economyReady = true;
        ShopMenu shopMenu = new ShopMenu(this.storeService, this.walletBridge);
        getServer().getPluginManager().registerEvents(shopMenu, this);
        PluginCommand shopCommand = getCommand("tienda");
        if (shopCommand != null) {
            shopCommand.setExecutor(new ShopCommand(shopMenu));
        } else {
            getLogger().severe("No hay comando tiendaNick en el plugin.yml");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info("Nick Store Inicializado y conectado a PepitaWallet");
    }

    @Override
    public void onDisable() {
        this.economyReady = false;
        this.storeService = null;
        this.walletBridge = null;

        getLogger().info("NickStore Desabilitado");
    }

    public boolean isEconomyReady() {
        return economyReady && walletBridge != null && walletBridge.isAvailable();
    }
    public StoreService getStoreService() {
        return storeService;
    }
}
