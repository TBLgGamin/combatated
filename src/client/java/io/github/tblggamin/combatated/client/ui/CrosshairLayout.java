package io.github.tblggamin.combatated.client.ui;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Positions of the text lines under the vanilla crosshair, in GUI pixels. */
public final class CrosshairLayout {
    private static final int LINE_PITCH = 12;

    private CrosshairLayout() {}

    /** Top edge of text line {@code line} (0 is the first) under the crosshair, clear of its attack indicator. */
    public static int lineY(GuiGraphicsExtractor g, Minecraft mc, int line) {
        // Vanilla's crosshair attack indicator occupies height/2 + 9 .. + 25.
        boolean indicator = mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR;
        int base = g.guiHeight() / 2 + (indicator ? 28 : 12);
        return base + line * LINE_PITCH;
    }
}
