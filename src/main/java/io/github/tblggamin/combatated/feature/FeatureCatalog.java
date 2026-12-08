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
    public static final List<FeatureInfo> ALL = List.of();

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
