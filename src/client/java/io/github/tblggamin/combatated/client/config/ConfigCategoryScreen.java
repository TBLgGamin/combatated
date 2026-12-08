package io.github.tblggamin.combatated.client.config;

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

/** The screen of one feature category: a row per feature, with its on/off button and a button for its options. */
final class ConfigCategoryScreen extends OptionsSubScreen {
    private final List<ConfigFile> files;
    private final Map<ConfigFile, CycleButton<Boolean>> enabledButtons = new HashMap<>();

    ConfigCategoryScreen(Screen parent, Component title, List<ConfigFile> files) {
        super(parent, Minecraft.getInstance().options, title);
        this.files = files;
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
            list.addSmall(enabled, open(file));
        }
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

    private Button open(ConfigFile file) {
        return Button.builder(
                        Component.translatable("menu.options"),
                        _ -> minecraft.gui.setScreen(new ConfigFileScreen(this, file)))
                .tooltip(Tooltip.create(Component.translatable(file.key() + ".tooltip")))
                .build();
    }
}
