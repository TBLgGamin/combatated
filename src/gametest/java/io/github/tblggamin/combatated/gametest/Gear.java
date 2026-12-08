package io.github.tblggamin.combatated.gametest;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Items by slot, in the slot names of the {@code /item} command: {@code armor.head}, {@code weapon.mainhand},
 * {@code weapon.offhand}, {@code hotbar.0} to {@code hotbar.8}, {@code inventory.0} and up.
 */
record Gear(Map<String, String> items) {
    /** Gear from alternating slot names and item stacks, such as {@code "hotbar.0", "diamond_sword"}. */
    static Gear of(String... slotsAndStacks) {
        if (slotsAndStacks.length % 2 != 0) {
            throw new IllegalArgumentException("Gear takes pairs of a slot and an item stack");
        }
        Map<String, String> items = new LinkedHashMap<>();
        for (int i = 0; i < slotsAndStacks.length; i += 2) {
            items.put(slotsAndStacks[i], slotsAndStacks[i + 1]);
        }
        return new Gear(Collections.unmodifiableMap(items));
    }
}
