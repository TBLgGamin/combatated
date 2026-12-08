package io.github.tblggamin.combatated.feature;

import java.util.regex.Pattern;

/**
 * Identity of a feature, readable before Minecraft is loaded: the mixin plugin uses it to skip the mixins of disabled
 * features. Must not reference Minecraft classes.
 *
 * @param id lowercase snake_case; also the config file name and the mixin subpackage
 * @param enabledByDefault whether the feature is on when its config file does not say otherwise
 * @param category the group the config screen lists the feature under
 */
public record FeatureInfo(String id, boolean enabledByDefault, FeatureCategory category) {
    private static final Pattern ID = Pattern.compile("[a-z][a-z0-9_]*");

    public FeatureInfo {
        if (!ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Feature id must be lowercase snake_case: " + id);
        }
    }
}
