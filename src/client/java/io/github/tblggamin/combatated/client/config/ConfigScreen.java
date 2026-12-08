package io.github.tblggamin.combatated.client.config;

import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCategory;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/**
 * The config screen, in the style of vanilla's options screens: a button per feature category, then the theme. Every
 * change applies after a restart.
 */
public final class ConfigScreen extends OptionsSubScreen {
    private final Map<FeatureCategory, List<ConfigFile>> categories = new EnumMap<>(FeatureCategory.class);
    private final ConfigFile theme;

    /**
     * Creates the screen.
     *
     * @param parent the screen to return to
     * @param toggles where the config files are
     * @param features the features to list, in order within their category
     */
    public ConfigScreen(Screen parent, FeatureToggles toggles, List<? extends Feature<?>> features) {
        super(parent, Minecraft.getInstance().options, Component.translatable("combatated.config.title"));
        for (Feature<?> feature : features) {
            categories
                    .computeIfAbsent(feature.info().category(), _ -> new ArrayList<>())
                    .add(ConfigFile.feature(feature, toggles));
        }
        theme = ConfigFile.theme(toggles);
    }

    @Override
    protected void addOptions() {
        // OptionsSubScreen.init creates the list right before it calls addOptions.
        OptionsList list = Objects.requireNonNull(this.list);
        list.addHeader(Component.translatable("combatated.config.restart"));
        List<AbstractWidget> buttons = new ArrayList<>();
        categories.forEach((category, files) -> {
            String key = "combatated.category." + category.id();
            buttons.add(open(
                    Component.translatable(key),
                    Component.translatable(key + ".tooltip"),
                    new ConfigCategoryScreen(this, Component.translatable(key), files)));
        });
        list.addSmall(buttons);
        list.addBig(open(
                Component.translatable("combatated.config.theme"),
                Component.translatable(theme.key() + ".tooltip"),
                new ConfigFileScreen(this, theme)));
    }

    // Not the super method, which only saves options.txt: the screens that edit a file save it themselves.
    @Override
    public void removed() {}

    private Button open(Component label, Component tooltip, Screen screen) {
        return Button.builder(label, _ -> minecraft.gui.setScreen(screen))
                .tooltip(Tooltip.create(tooltip))
                .build();
    }
}
