package io.github.tblggamin.combatated.client;

import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.FeatureLoader;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import net.fabricmc.api.ClientModInitializer;

public final class CombatatedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FeatureToggles toggles = FeatureToggles.global();
        Theme theme = Theme.load(toggles.directory());
        new FeatureLoader(toggles).enableAll(ClientFeatures.all(theme));
    }
}
