package io.github.tblggamin.combatated;

import io.github.tblggamin.combatated.feature.FeatureLoader;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import net.fabricmc.api.ModInitializer;

public final class Combatated implements ModInitializer {
    @Override
    public void onInitialize() {
        new FeatureLoader(FeatureToggles.global()).enableAll(CommonFeatures.ALL);
    }
}
