package io.github.tblggamin.combatated.client.combo_counter;

import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.CrosshairLayout;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.client.ui.ItemIcon;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

/** The combo: a half-size sword icon followed by the number, with a rainbow shimmer running through its digits. */
final class ComboCounterElement implements HudElement {
    private static final int TICKS_PER_SECOND = 20;
    private static final int ICON_SIZE = 8;
    private static final float ICON_SCALE = 0.5F;
    private static final int ICON_GAP = 2;
    private static final String[] DIGITS = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
    // One trip around the color wheel per second, each digit a step further along it.
    private static final float SHIMMER_PERIOD_MS = 1000.0F;
    private static final float HUE_STEP_PER_DIGIT = 0.12F;
    private static final float SATURATION = 0.6F;

    private final ComboCounter.Options options;
    private final HudPainter painter;
    private final ComboTracker tracker;
    private final ItemIcon icon = new ItemIcon(Items.IRON_SWORD);
    private final CachedText text = new CachedText();

    ComboCounterElement(ComboCounter.Options options, HudPainter painter) {
        this.options = options;
        this.painter = painter;
        this.tracker = new ComboTracker(Math.round(options.resetSeconds() * TICKS_PER_SECOND));
    }

    void onDamage(int entityId, int causeId) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return;
        }
        if (entityId == player.getId()) {
            tracker.hurt();
        } else if (causeId == player.getId() && level.getEntity(entityId) instanceof LivingEntity) {
            tracker.hit(level.getGameTime());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (mc.player == null || level == null || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        int combo = tracker.count(level.getGameTime());
        if (combo < options.showFrom()) {
            return;
        }
        String label = text.get(combo, Integer::toString);
        int y = CrosshairLayout.lineY(g, mc, 1) + options.offsetY();
        int x = g.guiWidth() / 2 - (ICON_SIZE + ICON_GAP + painter.width(label)) / 2;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(ICON_SCALE, ICON_SCALE);
        g.item(icon.stack(), 0, 0);
        g.pose().popMatrix();
        float hue = (Util.getMillis() % (long) SHIMMER_PERIOD_MS) / SHIMMER_PERIOD_MS;
        int digitX = x + ICON_SIZE + ICON_GAP;
        for (int i = 0; i < label.length(); i++) {
            String digit = DIGITS[label.charAt(i) - '0'];
            painter.text(
                    g, digit, digitX, y, Mth.hsvToArgb(Mth.frac(hue - i * HUE_STEP_PER_DIGIT), SATURATION, 1.0F, 255));
            digitX += painter.width(digit);
        }
    }
}
