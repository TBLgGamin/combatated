package io.github.tblggamin.combatated.feature;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Every feature of the mod, client and common. Register a feature's {@link FeatureInfo} here so its mixins can be
 * gated; register its implementation in {@code CommonFeatures} or {@code ClientFeatures}.
 */
public final class FeatureCatalog {
    public static final FeatureInfo ARMOR_HUD = new FeatureInfo("armor_hud", true, FeatureCategory.HUD);
    public static final FeatureInfo SHIELD_INDICATOR =
            new FeatureInfo("shield_indicator", true, FeatureCategory.COMBAT);
    public static final FeatureInfo PLACEMENT_OUTLINE =
            new FeatureInfo("placement_outline", true, FeatureCategory.BUILDING);
    public static final FeatureInfo COOLDOWN_TIMERS = new FeatureInfo("cooldown_timers", true, FeatureCategory.HUD);
    public static final FeatureInfo BLOCK_COUNTER = new FeatureInfo("block_counter", true, FeatureCategory.HUD);
    public static final FeatureInfo STATS_HUD = new FeatureInfo("stats_hud", true, FeatureCategory.HUD);
    public static final FeatureInfo LOW_SHIELD_FIRE = new FeatureInfo("low_shield_fire", true, FeatureCategory.VISUALS);
    public static final FeatureInfo REACH_OUTLINE = new FeatureInfo("reach_outline", true, FeatureCategory.COMBAT);
    public static final FeatureInfo COMBO_COUNTER = new FeatureInfo("combo_counter", true, FeatureCategory.HUD);

    public static final List<FeatureInfo> ALL = List.of(
            ARMOR_HUD,
            SHIELD_INDICATOR,
            PLACEMENT_OUTLINE,
            COOLDOWN_TIMERS,
            BLOCK_COUNTER,
            STATS_HUD,
            LOW_SHIELD_FIRE,
            REACH_OUTLINE,
            COMBO_COUNTER);

    private static final Map<String, FeatureInfo> BY_ID = index(ALL);

    private FeatureCatalog() {}

    public static Optional<FeatureInfo> byId(String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    static Map<String, FeatureInfo> index(List<FeatureInfo> features) {
        Map<String, FeatureInfo> byId = new HashMap<>();
        for (FeatureInfo feature : features) {
            if (byId.put(feature.id(), feature) != null) {
                throw new IllegalStateException("Duplicate feature id: " + feature.id());
            }
        }
        return Map.copyOf(byId);
    }
}
