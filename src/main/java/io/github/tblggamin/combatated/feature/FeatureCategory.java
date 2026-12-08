package io.github.tblggamin.combatated.feature;

/**
 * The group a feature is listed under in the config screen. Readable before Minecraft is loaded, so it must not
 * reference Minecraft classes. The declaration order is the order of the config screen.
 */
public enum FeatureCategory {
    /** Information drawn on the screen. */
    HUD("hud"),
    /** Help with fighting other players. */
    COMBAT("combat"),
    /** Help with placing blocks. */
    BUILDING("building"),
    /** Changes to how the game looks. */
    VISUALS("visuals");

    private final String id;

    FeatureCategory(String id) {
        this.id = id;
    }

    /** Lowercase id; the lang keys are {@code combatated.category.<id>} and the same plus {@code .tooltip}. */
    public String id() {
        return id;
    }
}
