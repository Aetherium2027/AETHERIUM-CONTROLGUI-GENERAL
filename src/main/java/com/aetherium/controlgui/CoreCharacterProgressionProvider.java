package com.aetherium.controlgui;

import com.aetherium.controlgui.api.AetheriumProgressionProvider;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Connects race and class choices to the persistent character store exposed by
 * Aetherium Core API. Reflection keeps CONTROLGUI buildable when Core API is absent.
 */
public final class CoreCharacterProgressionProvider implements AetheriumProgressionProvider {
    private final AetheriumControlGUI plugin;

    public CoreCharacterProgressionProvider(AetheriumControlGUI plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean supports(Category category) {
        return category == Category.RACE || category == Category.CLASS || category == Category.SKILL;
    }

    private SelectionResult equipSkill(Player player, String entryId) {
        Plugin skillForge = plugin.getServer().getPluginManager().getPlugin("AetheriumSkillForge");
        if (skillForge == null || !skillForge.isEnabled()) {
            return SelectionResult.rejected("Skill-Forge no está activo; no se equipó ninguna habilidad.");
        }
        try {
            Class<?> apiType = skillForge.getClass().getClassLoader()
                    .loadClass("com.aetherium.skills.api.AetheriumSkillLoadoutApi");
            RegisteredServiceProvider<?> registration =
                    plugin.getServer().getServicesManager().getRegistration(apiType);
            if (registration == null) {
                return SelectionResult.rejected("Skill-Forge no publicó su servicio de barra de habilidades.");
            }
            Object api = registration.getProvider();
            Object result = apiType.getMethod("equipFirstAvailable", Player.class, String.class)
                    .invoke(api, player, entryId);
            if (result == null) {
                return SelectionResult.rejected("Skill-Forge no devolvió una confirmación válida.");
            }
            boolean accepted = Boolean.TRUE.equals(result.getClass().getMethod("accepted").invoke(result));
            String message = String.valueOf(result.getClass().getMethod("message").invoke(result));
            return accepted ? SelectionResult.accepted(message) : SelectionResult.rejected(message);
        } catch (ReflectiveOperationException | LinkageError exception) {
            plugin.getLogger().severe("Skill-Forge loadout bridge failed: " + exception.getMessage());
            return SelectionResult.rejected("No se pudo comunicar con Skill-Forge. No se equipó la habilidad.");
        }
    }

    private boolean isAtLeast121(String version) {
        try {
            String[] parts = version.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = Integer.parseInt(parts[2]);
            return major > 1 || (major == 1 && (minor > 2 || (minor == 2 && patch >= 1)));
        } catch (RuntimeException exception) {
            return false;
        }
    }

    @Override
    public SelectionResult select(Player player, Category category, String entryId) {
        if (!supports(category)) {
            return SelectionResult.rejected("Esta categoría no pertenece a un sistema de progresión conectado.");
        }
        if (category == Category.SKILL) {
            return equipSkill(player, entryId);
        }
        if (!plugin.getServer().isPrimaryThread()) {
            return SelectionResult.rejected("La elección debe procesarse en el hilo principal del servidor.");
        }

        Plugin core = plugin.getServer().getPluginManager().getPlugin("AetheriumCoreAPI");
        if (core == null || !core.isEnabled()) {
            return SelectionResult.rejected("Aetherium Core API no está activo; no se guardó ningún cambio.");
        }

        try {
            Class<?> apiType = core.getClass().getClassLoader().loadClass("com.aetherium.core.AetheriumApi");
            String apiVersion = String.valueOf(apiType.getField("VERSION").get(null));
            if (!isAtLeast121(apiVersion)) {
                return SelectionResult.rejected("Actualiza Aetherium Core API a la versión 1.2.1 o superior para guardar elecciones de forma segura.");
            }
            RegisteredServiceProvider<?> registration =
                    plugin.getServer().getServicesManager().getRegistration(apiType);
            if (registration == null) {
                return SelectionResult.rejected("Core API no publicó su servicio de personajes.");
            }

            Object api = registration.getProvider();
            Method getField = apiType.getMethod("characterField", UUID.class, String.class);
            Method setField = apiType.getMethod("setCharacterField", UUID.class, String.class, String.class);
            String field = category == Category.RACE ? "race" : "class";
            String current = String.valueOf(getField.invoke(api, player.getUniqueId(), field));

            if (!current.isBlank() && !player.hasPermission("aetherium.character.reselect")) {
                return SelectionResult.rejected("Ya elegiste " + field + ". Necesitas permiso para cambiarlo.");
            }

            boolean saved = Boolean.TRUE.equals(
                    setField.invoke(api, player.getUniqueId(), field, entryId));
            if (!saved) {
                return SelectionResult.rejected("Core API rechazó la elección. No se confirmó ningún cambio.");
            }

            return SelectionResult.accepted(
                    (category == Category.RACE ? "Raza" : "Clase") + " guardada: " + entryId + ".");
        } catch (ReflectiveOperationException | LinkageError exception) {
            plugin.getLogger().severe("Core API progression bridge failed: " + exception.getMessage());
            return SelectionResult.rejected("No se pudo guardar la elección en Core API.");
        }
    }
}
