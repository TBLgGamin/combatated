package io.github.tblggamin.combatated.client;

import io.github.tblggamin.combatated.feature.FeatureLoader;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import net.fabricmc.api.ClientModInitializer;

public final class CombatatedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new FeatureLoader(FeatureToggles.global()).enableAll(ClientFeatures.ALL);
    }
}
