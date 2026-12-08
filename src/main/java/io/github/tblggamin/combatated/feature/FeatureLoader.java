package io.github.tblggamin.combatated.feature;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the options of enabled features and enables them. */
public final class FeatureLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("combatated");

    private final FeatureToggles toggles;

    public FeatureLoader(FeatureToggles toggles) {
        this.toggles = toggles;
    }

    /** Writes every feature's config file, so all options are discoverable, and enables the enabled ones. */
    public void enableAll(List<? extends Feature<?>> features) {
        for (Feature<?> feature : features) {
            if (FeatureCatalog.byId(feature.info().id()).isEmpty()) {
                throw new IllegalStateException(
                        "Feature " + feature.info().id() + " is not registered in FeatureCatalog");
            }
            enable(feature);
        }
    }

    private <C> void enable(Feature<C> feature) {
        Optional<C> options = load(feature);
        if (!toggles.isEnabled(feature.info())) {
            return;
        }
        if (options.isPresent()) {
            feature.enable(options.get());
        } else {
            LOGGER.error(
                    "Feature {} not enabled: its options could not be read",
                    feature.info().id());
        }
    }

    /** Reads the feature's options from its config file, which starts with the {@code enabled} flag. */
    <C> Optional<C> load(Feature<C> feature) {
        JsonObject header = new JsonObject();
        header.addProperty("enabled", toggles.isEnabled(feature.info()));
        return OptionsFile.load(toggles.file(feature.info()), feature.options(), header);
    }
}
