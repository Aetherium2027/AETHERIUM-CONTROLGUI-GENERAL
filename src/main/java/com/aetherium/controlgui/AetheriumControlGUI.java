package com.aetherium.controlgui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Server-side command, permission and client-open request authority. */
public final class AetheriumControlGUI extends JavaPlugin {
    public static final String UI_CHANNEL = "aetherium:ui";
    private static final byte OPEN_PLAYER = 1;
    private static final byte OPEN_ARCHITECT = 2;

    @Override
    public void onEnable() {
        getServer().getMessenger().registerOutgoingPluginChannel(this, UI_CHANNEL);
        getLogger().info("AETHERIUM Control GUI 0.1.0 enabled; outgoing UI channel registered.");
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, UI_CHANNEL);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("arquitecto")) {
            if (!sender.hasPermission("aetherium.architect")) {
                sender.sendMessage(ChatColor.RED + "No tienes permiso para acceder al panel del Arquitecto.");
                return true;
            }
            return requestOpen(sender, OPEN_ARCHITECT, "panel del Arquitecto");
        }
        if (command.getName().equalsIgnoreCase("aetherium")) {
            return requestOpen(sender, OPEN_PLAYER, "menú de jugador");
        }
        return false;
    }

    private boolean requestOpen(CommandSender sender, byte action, String label) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Este menú solo puede abrirse dentro del juego.");
            return true;
        }
        player.sendPluginMessage(this, UI_CHANNEL, new byte[]{action});
        player.sendMessage(ChatColor.GOLD + "AETHERIUM: abriendo " + label + "...");
        return true;
    }
}
