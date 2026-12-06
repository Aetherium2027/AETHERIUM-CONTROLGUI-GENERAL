package com.aetherium.controlgui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/** Server-side command, permission and catalogue-data authority. */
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
        getLogger().info("AETHERIUM Control GUI 0.3.0 enabled; UI and catalogue channels registered.");
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, UI_CHANNEL);
        getServer().getMessenger().unregisterIncomingPluginChannel(this, DATA_CHANNEL);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, DATA_CHANNEL);
    }

    private void loadCatalog() {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Could not create plugin data folder; catalogue will be empty.");
        }
        File file = new File(getDataFolder(), "catalog.yml");
        if (!file.exists()) saveResource("catalog.yml", false);
        catalog = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!DATA_CHANNEL.equals(channel) || message.length == 0 || message.length > 8192) return;
        try {
            String request = decodeMinecraftString(message);
            if ("catalog.request".equals(request)) {
                byte[] response = buildCatalogJson().getBytes(StandardCharsets.UTF_8);
                if (response.length <= 30000) sendMinecraftString(player, new String(response, StandardCharsets.UTF_8));
                else getLogger().warning("Catalogue response exceeded the 30 KiB transport limit.");
            } else if (request.startsWith("catalog.select:")) {
                String[] parts = request.split(":", 3);
                if (parts.length == 3) sendSelectionResult(player, parts[1], parts[2]);
            }
        } catch (RuntimeException exception) {
            getLogger().warning("Rejected malformed catalogue payload from " + player.getName());
        }
    }

    private void sendSelectionResult(Player player, String category, String id) {
        if (!List.of("races", "classes", "skills").contains(category)) return;
        ConfigurationSection entries = catalog == null ? null : catalog.getConfigurationSection("catalog." + category);
        boolean exists = entries != null && entries.isConfigurationSection(id);
        String message = exists
                ? "Ficha recibida. La elección de juego todavía requiere conectar el módulo de progresión."
                : "La opción no existe en el catálogo del servidor.";
        String json = "{\"type\":\"catalog.result\",\"category\":" + quote(category)
                + ",\"id\":" + quote(id) + ",\"accepted\":false,\"message\":" + quote(message) + "}";
        sendMinecraftString(player, json);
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

    private static String quote(String value) {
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

    private static String decodeMinecraftString(byte[] data) {
        int[] cursor = {0};
        int length = readVarInt(data, cursor);
        if (length < 0 || length > 32760 || cursor[0] + length != data.length) {
            throw new IllegalArgumentException("Invalid string payload length");
        }
        return new String(data, cursor[0], length, StandardCharsets.UTF_8);
    }

    private void sendMinecraftString(Player player, String value) {
        byte[] body = value.getBytes(StandardCharsets.UTF_8);
        if (body.length > 30000) return;
        ByteArrayOutputStream packet = new ByteArrayOutputStream(body.length + 5);
        writeVarInt(packet, body.length);
        packet.writeBytes(body);
        player.sendPluginMessage(this, DATA_CHANNEL, packet.toByteArray());
    }

    private static int readVarInt(byte[] data, int[] cursor) {
        int result = 0, shift = 0, value;
        do {
            if (cursor[0] >= data.length || shift > 28) throw new IllegalArgumentException("Invalid VarInt");
            value = data[cursor[0]++] & 0xff;
            result |= (value & 0x7f) << shift;
            shift += 7;
        } while ((value & 0x80) != 0);
        return result;
    }

    private static void writeVarInt(ByteArrayOutputStream out, int value) {
        while ((value & 0xffffff80) != 0) {
            out.write((value & 0x7f) | 0x80);
            value >>>= 7;
        }
        out.write(value & 0x7f);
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
