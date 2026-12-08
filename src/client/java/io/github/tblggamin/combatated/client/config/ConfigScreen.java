package io.github.tblggamin.combatated.client.config;

import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/**
 * The config screen, in the style of vanilla's options screens: a row per feature, with its on/off button and a button
 * for its options, then the theme. Every change applies after a restart.
 */
public final class ConfigScreen extends OptionsSubScreen {
    private final List<ConfigFile> files;
    private final ConfigFile theme;
    private final Map<ConfigFile, CycleButton<Boolean>> enabledButtons = new HashMap<>();

    /**
     * Creates the screen.
     *
     * @param parent the screen to return to
     * @param toggles where the config files are
     * @param features the features to list, in order
     */
    public ConfigScreen(Screen parent, FeatureToggles toggles, List<? extends Feature<?>> features) {
        super(parent, Minecraft.getInstance().options, Component.translatable("combatated.config.title"));
        this.files = features.stream()
                .map(feature -> ConfigFile.feature(feature, toggles))
                .toList();
        theme = ConfigFile.theme(toggles);
    }

    @Override
    protected void addOptions() {
        // OptionsSubScreen.init creates the list right before it calls addOptions.
        OptionsList list = Objects.requireNonNull(this.list);
        list.addHeader(Component.translatable("combatated.config.restart"));
        for (ConfigFile file : files) {
            CycleButton<Boolean> enabled = OptionWidgets.enabled(file, Component.translatable(file.key()));
            enabled.active = file.readable();
            enabledButtons.put(file, enabled);
            list.addSmall(enabled, open(Component.translatable("menu.options"), file));
        }
        list.addBig(open(Component.translatable("combatated.config.theme"), theme));
    }

    // Back from a file's screen this screen is not rebuilt, so show what that screen changed.
    @Override
    public void added() {
        enabledButtons.forEach((file, button) -> button.setValue(file.enabled()));
    }

    // Not the super method, which only saves options.txt: nothing in it changes here.
    @Override
    public void removed() {
        files.forEach(ConfigFile::save);
    }

    private Button open(Component label, ConfigFile file) {
        return Button.builder(label, _ -> minecraft.gui.setScreen(new ConfigFileScreen(this, file)))
                .tooltip(Tooltip.create(Component.translatable(file.key() + ".tooltip")))
                .build();
    }
}
