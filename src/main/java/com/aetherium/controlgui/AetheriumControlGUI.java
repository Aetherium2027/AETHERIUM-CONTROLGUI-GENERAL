package com.aetherium.controlgui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/** Server-side command and permission foundation. UI rendering belongs to the Fabric client. */
public final class AetheriumControlGUI extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("AETHERIUM Control GUI foundation enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("arquitecto")) {
            if (!sender.hasPermission("aetherium.architect")) {
                sender.sendMessage(ChatColor.RED + "No tienes permiso para acceder al panel del Arquitecto.");
                return true;
            }
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "AETHERIUM: solicitud del panel del Arquitecto recibida.");
            sender.sendMessage(ChatColor.GRAY + "La pantalla completa requiere el mod cliente AETHERIUM-IMAGENES.");
            return true;
        }
        if (command.getName().equalsIgnoreCase("aetherium")) {
            sender.sendMessage(ChatColor.GOLD + "AETHERIUM: solicitud del menú de jugador recibida.");
            sender.sendMessage(ChatColor.GRAY + "La pantalla completa requiere el mod cliente AETHERIUM-IMAGENES.");
            return true;
        }
        return false;
    }
}
