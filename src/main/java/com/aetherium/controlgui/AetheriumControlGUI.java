package com.aetherium.controlgui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Server-side command, permission and catalog-data authority. */
public final class AetheriumControlGUI extends JavaPlugin implements PluginMessageListener {
    public static final String UI_CHANNEL = "aetherium:ui";
    public static final String DATA_CHANNEL = "aetherium:data";
    private static final byte OPEN_PLAYER = 1;
    private static final byte OPEN_ARCHITECT = 2;
    private YamlConfiguration catalog;

    @Override
    public void onEnable() {
        getServer().getMessenger().registerOutgoingPluginChannel(this, UI_CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, DATA_CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, DATA_CHANNEL);
        loadCatalog();
        getLogger().info("AETHERIUM Control GUI 0.2.0 enabled; UI and catalog channels registered.");
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, UI_CHANNEL);
        getServer().getMessenger().unregisterIncomingPluginChannel(this, DATA_CHANNEL);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, DATA_CHANNEL);
    }

    private void loadCatalog() {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Could not create plugin data folder; catalog will be empty.");
        }
        File file = new File(getDataFolder(), "catalog.yml");
        if (!file.exists()) saveResource("catalog.yml", false);
        catalog = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!DATA_CHANNEL.equals(channel) || message.length > 8192) return;
        String request = new String(message, StandardCharsets.UTF_8);
        if ("catalog.request".equals(request)) {
            byte[] response = buildCatalogJson().getBytes(StandardCharsets.UTF_8);
            if (response.length <= 30000) player.sendPluginMessage(this, DATA_CHANNEL, response);
            else getLogger().warning("Catalog response exceeded the 30 KiB transport limit; response was not sent.");
        }
    }

    private String buildCatalogJson() {
        StringBuilder json = new StringBuilder(1024);
        json.append("{\"type\":\"catalog.data\",\"version\":1,\"categories\":{");
        appendCategory(json, "races");
        json.append(',');
        appendCategory(json, "classes");
        json.append(',');
        appendCategory(json, "skills");
        json.append("}}");
        return json.toString();
    }

    private void appendCategory(StringBuilder json, String category) {
        json.append('"').append(category).append("\":[");
        ConfigurationSection section = catalog == null ? null : catalog.getConfigurationSection("catalog." + category);
        if (section != null) {
            List<String> ids = new ArrayList<>(section.getKeys(false));
            ids.sort(String::compareToIgnoreCase);
            boolean first = true;
            for (String id : ids) {
                ConfigurationSection entry = section.getConfigurationSection(id);
                if (entry == null) continue;
                if (!first) json.append(',');
                first = false;
                json.append('{')
                    .append("\"id\":").append(quote(id)).append(',')
                    .append("\"name\":").append(quote(entry.getString("name", id))).append(',')
                    .append("\"description\":").append(quote(entry.getString("description", ""))).append(',')
                    .append("\"lore\":").append(quote(entry.getString("lore", ""))).append(',')
                    .append("\"image\":").append(quote(entry.getString("image", ""))).append(',')
                    .append("\"attributes\":");
                appendStringMap(json, entry.getConfigurationSection("attributes"));
                json.append(",\"advantages\":");
                appendStringList(json, entry.getStringList("advantages"));
                json.append(",\"disadvantages\":");
                appendStringList(json, entry.getStringList("disadvantages"));
                json.append(",\"abilities\":");
                appendStringList(json, entry.getStringList("abilities"));
                json.append(",\"requirements\":");
                appendStringList(json, entry.getStringList("requirements"));
                json.append(",\"evolutions\":");
                appendStringList(json, entry.getStringList("evolutions"));
                json.append('}');
            }
        }
        json.append(']');
    }

    private void appendStringMap(StringBuilder json, ConfigurationSection section) {
        json.append('{');
        if (section != null) {
            boolean first = true;
            for (String key : new TreeMap<>(section.getValues(false)).keySet()) {
                if (!first) json.append(',');
                first = false;
                json.append(quote(key)).append(':').append(quote(String.valueOf(section.get(key))));
            }
        }
        json.append('}');
    }

    private void appendStringList(StringBuilder json, List<String> values) {
        json.append('[');
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) json.append(',');
            json.append(quote(values.get(i)));
        }
        json.append(']');
    }

    private String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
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
