package io.github.tblggamin.combatated.client.combo_counter;

import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.CrosshairLayout;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;

/** The combo: a number one and a half times the text size, with a rainbow shimmer running through its digits. */
final class ComboCounterElement implements HudElement {
    private static final int TICKS_PER_SECOND = 20;
    private static final float SCALE = 1.5F;
    private static final String[] DIGITS = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
    // One trip around the color wheel per second, each digit a step further along it.
    private static final float SHIMMER_PERIOD_MS = 1000.0F;
    private static final float HUE_STEP_PER_DIGIT = 0.12F;
    private static final float SATURATION = 0.6F;

    private final ComboCounter.Options options;
    private final HudPainter painter;
    private final ComboTracker tracker;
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
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() / 2.0F, y);
        g.pose().scale(SCALE, SCALE);
        float hue = (Util.getMillis() % (long) SHIMMER_PERIOD_MS) / SHIMMER_PERIOD_MS;
        int digitX = -painter.width(label) / 2;
        for (int i = 0; i < label.length(); i++) {
            String digit = DIGITS[label.charAt(i) - '0'];
            painter.text(
                    g, digit, digitX, 0, Mth.hsvToArgb(Mth.frac(hue - i * HUE_STEP_PER_DIGIT), SATURATION, 1.0F, 255));
            digitX += painter.width(digit);
        }
        g.pose().popMatrix();
    }
}
