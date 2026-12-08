package io.github.tblggamin.combatated.gametest;

import java.util.List;

/**
 * One screenshot: the steps that set the scene up, run in order, and the file name the picture is saved under. The
 * player and the opponent are reset before every scene, so a scene only lists what it needs.
 *
 * @param name {@code <group>} or {@code <group>-<variant>}: also the file name and what {@code -Pscenes} selects. The
 *     group is the id of the one feature the picture shows, which is the only feature enabled while it is shot, or
 *     {@code menu} for the config screen with every feature at its default
 * @param steps what happens before the picture is taken
 */
record Scene(String name, List<Step> steps) {
    static Scene of(String name, Step... steps) {
        return new Scene(name, List.of(steps));
    }

    String group() {
        int dash = name.indexOf('-');
        return dash < 0 ? name : name.substring(0, dash);
    }
}
