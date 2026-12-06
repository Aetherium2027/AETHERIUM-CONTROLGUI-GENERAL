package com.aetherium.controlgui.api;

import org.bukkit.entity.Player;

/**
 * Service Provider Interface for AETHERIUM gameplay progression plugins.
 *
 * A provider must perform all eligibility checks on the server and persist the
 * selection before returning an accepted result. Never trust client-side state.
 */
public interface AetheriumProgressionProvider {
    enum Category {
        RACE("races"), CLASS("classes"), SKILL("skills");

        private final String wireName;
        Category(String wireName) { this.wireName = wireName; }
        public String wireName() { return wireName; }

        public static Category fromWireName(String value) {
            for (Category category : values()) {
                if (category.wireName.equalsIgnoreCase(value)) return category;
            }
            return null;
        }
    }

    record SelectionResult(boolean accepted, String message) {
        public static SelectionResult accepted(String message) {
            return new SelectionResult(true, message);
        }
        public static SelectionResult rejected(String message) {
            return new SelectionResult(false, message);
        }
    }

    /** Return true only for categories this provider owns. */
    boolean supports(Category category);

    /**
     * Validate requirements and persist the player's choice atomically.
     * Returning accepted=true means the gameplay system has saved the choice.
     */
    SelectionResult select(Player player, Category category, String entryId);
}
