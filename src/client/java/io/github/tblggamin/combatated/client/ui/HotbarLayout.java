package io.github.tblggamin.combatated.client.ui;

/** Positions of vanilla's hotbar, in GUI pixels. */
public final class HotbarLayout {
    private HotbarLayout() {}

    /** Top edge of the hotbar item icons. */
    public static int itemY(int guiHeight) {
        return guiHeight - 19;
    }

    /** Left edge of the item icon in hotbar slot {@code slot} (0-8). */
    public static int slotX(int centerX, int slot) {
        return centerX - 88 + slot * 20;
    }

    /** Left edge of the offhand item icon. */
    public static int offhandX(int centerX, boolean offhandOnLeft) {
        return offhandOnLeft ? centerX - 117 : centerX + 101;
    }

    /**
     * Left edge of a strip of {@code stripWidth} pixels beside the hotbar, {@code reserved} pixels away from it, on the
     * right or left side.
     */
    public static int sideStripX(int centerX, boolean right, int reserved, int stripWidth) {
        return right ? centerX + 97 + reserved : centerX - 97 - reserved - stripWidth;
    }
}
