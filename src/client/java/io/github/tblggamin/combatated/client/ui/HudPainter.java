package io.github.tblggamin.combatated.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws HUD text in the theme's style. */
public final class HudPainter {
    private final Theme theme;

    public HudPainter(Theme theme) {
        this.theme = theme;
    }

    public Theme theme() {
        return theme;
    }

    public void text(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font(), s, x, y, color, theme.textShadow());
    }

    /** Width of {@code s} in GUI pixels. */
    public int width(String s) {
        return font().width(s);
    }

    public void centered(GuiGraphicsExtractor g, String s, int centerX, int y, int color) {
        text(g, s, centerX - width(s) / 2, y, color);
    }

    public void rightAligned(GuiGraphicsExtractor g, String s, int rightX, int y, int color) {
        text(g, s, rightX - width(s), y, color);
    }

    // The font does not exist yet when features are enabled.
    private static Font font() {
        return Minecraft.getInstance().font;
    }
}
