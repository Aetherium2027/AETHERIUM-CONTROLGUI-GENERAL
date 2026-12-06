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
        return category == Category.RACE || category == Category.CLASS;
    }

    @Override
    public SelectionResult select(Player player, Category category, String entryId) {
        if (!supports(category)) {
            return SelectionResult.rejected("Esta categoría no pertenece al sistema de personajes.");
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
