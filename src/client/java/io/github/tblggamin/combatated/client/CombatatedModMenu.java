package io.github.tblggamin.combatated.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.tblggamin.combatated.client.config.ConfigScreen;
import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.FeatureToggles;

/** Opens the config screen from Mod Menu's config button. Mod Menu is optional: nothing loads this class without it. */
public final class CombatatedModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            FeatureToggles toggles = FeatureToggles.global();
            // The screen only reads the options of these features, so they are built as at launch and never enabled.
            return new ConfigScreen(parent, toggles, ClientFeatures.all(Theme.load(toggles.directory())));
        };
    }
}
