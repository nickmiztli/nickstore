package com.example.nickstore.ui;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopCommand  implements CommandExecutor {

    private final ShopMenu shopMenu;

    public ShopCommand(ShopMenu shopMenu) {
        this.shopMenu = shopMenu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Solo los jugadores pueden abrir la tienda");
            return true;
        }
        shopMenu.open(player);
        return true;
    }
}
