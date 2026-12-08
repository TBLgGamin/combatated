package io.github.tblggamin.combatated.client.config;

import io.github.tblggamin.combatated.feature.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** The screen of one config file: {@code Enabled} for a feature, then every option in file order. */
final class ConfigFileScreen extends OptionsSubScreen {
    private final ConfigFile file;

    ConfigFileScreen(Screen parent, ConfigFile file) {
        super(parent, Minecraft.getInstance().options, Component.translatable(file.key()));
        this.file = file;
    }

    @Override
    protected void addOptions() {
        // OptionsSubScreen.init creates the list right before it calls addOptions.
        OptionsList list = Objects.requireNonNull(this.list);
        if (!file.readable()) {
            list.addHeader(
                    Component.translatable("combatated.config.unreadable").withStyle(ChatFormatting.RED));
            return;
        }
        list.addHeader(Component.translatable("combatated.config.restart"));
        List<AbstractWidget> cells = new ArrayList<>();
        if (file.hasEnabled()) {
            cells.add(OptionWidgets.enabled(file, Component.translatable("combatated.config.enabled")));
        }
        for (Option<?> option : file.options()) {
            switch (option) {
                case Option.Toggle toggle -> cells.add(OptionWidgets.toggle(file, toggle));
                case Option.Choice<?> choice -> cells.add(OptionWidgets.choice(file, choice));
                case Option.IntRange range -> cells.add(OptionWidgets.slider(file, range));
                case Option.FloatRange range -> cells.add(OptionWidgets.slider(file, range));
                case Option.Color color -> {
                    // A color takes a whole row: its name on the left, its text box on the right.
                    list.addSmall(cells);
                    cells.clear();
                    list.addSmall(OptionWidgets.colorLabel(file, color), OptionWidgets.colorBox(file, color));
                }
            }
        }
        list.addSmall(cells);
    }

    // Not the super method, which only saves options.txt: nothing in it changes here.
    @Override
    public void removed() {
        file.save();
    }
}
