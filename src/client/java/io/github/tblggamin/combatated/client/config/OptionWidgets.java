package io.github.tblggamin.combatated.client.config;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import io.github.tblggamin.combatated.feature.Option;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.StringRepresentable;

/** The vanilla widgets that edit options. Each one writes to its {@link ConfigFile} as the user changes it. */
final class OptionWidgets {
    // The length of "#RRGGBB".
    private static final int COLOR_LENGTH = 7;

    private OptionWidgets() {}

    /** The on/off button of a feature, labelled {@code label}. */
    static CycleButton<Boolean> enabled(ConfigFile file, Component label) {
        return CycleButton.onOffBuilder(file.enabled())
                .withTooltip(OptionInstance.cachedConstantTooltip(Component.translatable(file.key() + ".tooltip")))
                .create(label, (_, value) -> file.setEnabled(value));
    }

    static CycleButton<Boolean> toggle(ConfigFile file, Option.Toggle option) {
        return CycleButton.onOffBuilder(file.get(option))
                .withTooltip(OptionInstance.cachedConstantTooltip(description(file, option)))
                .create(name(file, option), (_, value) -> file.set(option, value));
    }

    static <E extends Enum<E> & StringRepresentable> CycleButton<E> choice(ConfigFile file, Option.Choice<E> option) {
        String key = file.key(option);
        return CycleButton.builder(
                        (E value) -> Component.translatable(key + "." + value.getSerializedName()), file.get(option))
                .withValues(List.of(option.type().getEnumConstants()))
                .withTooltip(OptionInstance.cachedConstantTooltip(description(file, option)))
                .create(name(file, option), (_, value) -> file.set(option, value));
    }

    static AbstractWidget slider(ConfigFile file, Option.IntRange option) {
        return slider(
                file,
                option,
                option.min(),
                option.max(),
                file.get(option),
                value -> Integer.toString(value),
                value -> file.set(option, value));
    }

    static AbstractWidget slider(ConfigFile file, Option.FloatRange option) {
        FloatSteps steps = FloatSteps.of(option);
        return slider(
                file,
                option,
                0,
                steps.count(),
                steps.index(file.get(option)),
                steps::text,
                index -> file.set(option, steps.value(index)));
    }

    /** The name of a color option, to the left of its {@linkplain #colorBox box}. */
    static StringWidget colorLabel(ConfigFile file, Option.Color option) {
        StringWidget label = new StringWidget(
                Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT, name(file, option), Minecraft.getInstance().font);
        label.setTooltip(Tooltip.create(description(file, option)));
        return label;
    }

    /** A text box for {@code #RRGGBB}. Text that is not a color is shown in red and not saved. */
    static EditBox colorBox(ConfigFile file, Option.Color option) {
        EditBox box = new EditBox(
                Minecraft.getInstance().font, 0, 0, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT, name(file, option));
        box.setMaxLength(COLOR_LENGTH);
        box.setValue(option.codec()
                .encodeStart(JsonOps.INSTANCE, file.get(option))
                .getOrThrow()
                .getAsString());
        // After the initial value: showing the saved color is not a change.
        box.setResponder(text -> {
            Optional<Integer> color = option.codec()
                    .parse(JsonOps.INSTANCE, new JsonPrimitive(text))
                    .result();
            box.setTextColor(color.isPresent() ? EditBox.DEFAULT_TEXT_COLOR : CommonColors.RED);
            color.ifPresent(value -> file.set(option, value));
        });
        box.setTooltip(Tooltip.create(description(file, option)));
        return box;
    }

    // Vanilla's own slider: arrow keys step one value and the handle snaps to it on release. OptionInstance cycle
    // buttons are not used because they also write options.txt, which this screen never changes.
    private static AbstractWidget slider(
            ConfigFile file,
            Option<?> option,
            int min,
            int max,
            int initial,
            IntFunction<String> text,
            IntConsumer onChange) {
        OptionInstance<Integer> instance = new OptionInstance<>(
                file.key(option),
                OptionInstance.cachedConstantTooltip(description(file, option)),
                (caption, value) -> CommonComponents.optionNameValue(caption, Component.literal(text.apply(value))),
                new OptionInstance.IntRange(min, max),
                initial,
                onChange::accept);
        return instance.createButton(Minecraft.getInstance().options);
    }

    private static Component name(ConfigFile file, Option<?> option) {
        return Component.translatable(file.key(option));
    }

    private static Component description(ConfigFile file, Option<?> option) {
        return Component.translatable(file.key(option) + ".tooltip");
    }
}
