package com.aetherium.controlgui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.Plugin;
import com.aetherium.controlgui.api.AetheriumProgressionProvider;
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
    private CoreCharacterProgressionProvider characterProgressionProvider;

    @Override
    public void onEnable() {
        getServer().getMessenger().registerOutgoingPluginChannel(this, UI_CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, DATA_CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, DATA_CHANNEL);
        loadCatalog();
        characterProgressionProvider = new CoreCharacterProgressionProvider(this);
        getServer().getServicesManager().register(AetheriumProgressionProvider.class,
                characterProgressionProvider, this, org.bukkit.plugin.ServicePriority.Normal);
        getLogger().info("AETHERIUM Control GUI 0.3.8 enabled; UI and catalogue channels registered.");
    }

    @Override
    public void onDisable() {
        if (characterProgressionProvider != null) {
            getServer().getServicesManager().unregister(AetheriumProgressionProvider.class, characterProgressionProvider);
            characterProgressionProvider = null;
        }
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
                for (String category : List.of("races", "classes", "skills")) sendCatalogPage(player, category, 0);
            } else if (request.startsWith("catalog.request:")) {
                String[] parts = request.split(":", 3);
                if (parts.length == 3 && List.of("races", "classes", "skills").contains(parts[1])) {
                    sendCatalogPage(player, parts[1], Integer.parseInt(parts[2]));
                }
            } else if (request.startsWith("catalog.select:")) {
                String[] parts = request.split(":", 3);
                if (parts.length == 3) sendSelectionResult(player, parts[1], parts[2]);
            } else if (request.startsWith("skillbar.cast:")) {
                String slot = request.substring("skillbar.cast:".length());
                if (!slot.matches("[1-8]")) {
                    sendSkillbarError(player, "Espacio de habilidad inválido. Usa un número del 1 al 8.");
                    return;
                }
                Plugin skillForge = getServer().getPluginManager().getPlugin("AetheriumSkillForge");
                if (skillForge == null || !skillForge.isEnabled()) {
                    sendSkillbarError(player, "Skill-Forge no está activo; no se lanzó la habilidad.");
                    return;
                }
                boolean dispatched = getServer().dispatchCommand(player, "skillbar cast " + slot);
                if (!dispatched) sendSkillbarError(player, "No se pudo enrutar la habilidad a Skill-Forge.");
            }
        } catch (RuntimeException exception) {
            getLogger().warning("Rejected malformed catalogue payload from " + player.getName());
        }
    }

    private void sendSkillbarError(Player player, String message) {
        String json = "{\"type\":\"skillbar.result\",\"accepted\":false,\"message\":" + quote(message) + "}";
        sendMinecraftString(player, json);
    }

    private void sendSelectionResult(Player player, String categoryName, String id) {
        AetheriumProgressionProvider.Category category =
                AetheriumProgressionProvider.Category.fromWireName(categoryName);
        if (category == null || id == null || !id.matches("[a-zA-Z0-9._-]{1,64}")) return;

        ConfigurationSection entries = catalog == null
                ? null : catalog.getConfigurationSection("catalog." + categoryName);
        boolean exists = entries != null && entries.isConfigurationSection(id);
        AetheriumProgressionProvider.SelectionResult result =
                AetheriumProgressionProvider.SelectionResult.rejected(
                        "La opción no existe en el catálogo del servidor.");

        if (exists) {
            AetheriumProgressionProvider provider = getServer().getServicesManager()
                    .getRegistrations(AetheriumProgressionProvider.class).stream()
                    .map(registration -> registration.getProvider())
                    .filter(candidate -> candidate.supports(category))
                    .findFirst().orElse(null);
            if (provider == null) {
                result = AetheriumProgressionProvider.SelectionResult.rejected(
                        "El sistema de progresión de esta categoría todavía no está conectado.");
            } else {
                try {
                    result = provider.select(player, category, id);
                    if (result == null) {
                        result = AetheriumProgressionProvider.SelectionResult.rejected(
                                "El módulo de progresión no devolvió un resultado válido.");
                    }
                } catch (Exception exception) {
                    getLogger().severe("Progression provider failed for " + categoryName + "/" + id
                            + " and player " + player.getName() + ": " + exception.getMessage());
                    result = AetheriumProgressionProvider.SelectionResult.rejected(
                            "No se pudo guardar la elección. No se aplicaron cambios.");
                }
            }
        }

        String json = "{\"type\":\"catalog.result\",\"category\":" + quote(categoryName)
                + ",\"id\":" + quote(id) + ",\"accepted\":" + result.accepted()
                + ",\"message\":" + quote(result.message()) + "}";
        sendMinecraftString(player, json);
    }

    private void sendCatalogPage(Player player, String category, int offset) {
        if (offset < 0 || offset > 10000) return;
        ConfigurationSection section = catalog == null ? null : catalog.getConfigurationSection("catalog." + category);
        List<String> ids = section == null ? new ArrayList<>() : new ArrayList<>(section.getKeys(false));
        ids.sort(String::compareToIgnoreCase);
        int pageSize = 4;
        int start = Math.min(offset, ids.size());
        int end = Math.min(ids.size(), start + pageSize);
        StringBuilder json = new StringBuilder(4096);
        json.append("{\"type\":\"catalog.page\",\"category\":").append(quote(category))
                .append(",\"offset\":").append(start).append(",\"total\":").append(ids.size())
                .append(",\"done\":").append(end >= ids.size()).append(",\"items\":[");
        for (int i = start; i < end; i++) {
            ConfigurationSection entry = section.getConfigurationSection(ids.get(i));
            if (entry == null) continue;
            if (i > start) json.append(',');
            appendCatalogEntry(json, ids.get(i), entry);
        }
        json.append("]}");
        sendMinecraftString(player, json.toString());
    }

    private void appendCatalogEntry(StringBuilder json, String id, ConfigurationSection entry) {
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
