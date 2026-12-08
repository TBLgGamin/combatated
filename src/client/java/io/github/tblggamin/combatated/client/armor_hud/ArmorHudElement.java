package io.github.tblggamin.combatated.client.armor_hud;

import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.HotbarLayout;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import java.util.function.IntFunction;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Draws the worn armor pieces beside the hotbar, in the same fixed order as the inventory. */
final class ArmorHudElement implements HudElement {
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final ArmorHud.Options options;
    private final HudPainter painter;
    private final int pitch;
    private final int stripWidth;
    private final IntFunction<String> format;
    private final CachedText[] labels = new CachedText[SLOTS.length];

    ArmorHudElement(ArmorHud.Options options, HudPainter painter) {
        this.options = options;
        this.painter = painter;
        boolean percent = options.text() == ArmorHud.Text.PERCENT;
        pitch = percent ? 26 : 20;
        stripWidth = 3 * pitch + 16;
        format = percent ? ArmorHudElement::percentLabel : Integer::toString;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = new CachedText();
        }
    }

    /** Durability left as a whole percentage, rounded up so that a piece that is not broken never shows 0. */
    static int percent(int remaining, int max) {
        return (remaining * 100 + max - 1) / max;
    }

    private static String percentLabel(int percent) {
        return percent + "%";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.getCameraEntity() instanceof Player player) || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
            return;
        }
        boolean mainSide = options.side() == ArmorHud.Side.MAIN_HAND;
        boolean right = mainSide == (player.getMainArm() == HumanoidArm.RIGHT);
        // Room for vanilla's hotbar attack indicator or the offhand slot.
        int reserved = mainSide ? (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? 24 : 0) : 29;
        int x0 = HotbarLayout.sideStripX(g.guiWidth() / 2, right, reserved, stripWidth) + options.offsetX();
        int y = HotbarLayout.itemY(g.guiHeight()) + options.offsetY();
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty()) {
                continue;
            }
            int x = x0 + i * pitch;
            g.item(stack, x, y);
            g.itemDecorations(mc.font, stack, x, y);
            if (options.text() != ArmorHud.Text.NONE && stack.isDamageableItem()) {
                drawLabel(g, stack, labels[i], x, y);
            }
        }
    }

    private void drawLabel(GuiGraphicsExtractor g, ItemStack stack, CachedText label, int x, int y) {
        int max = stack.getMaxDamage();
        int remaining = max - stack.getDamageValue();
        int percent = percent(remaining, max);
        int key = options.text() == ArmorHud.Text.PERCENT ? percent : remaining;
        painter.centered(
                g,
                label.get(key, format),
                x + 8,
                y - 10,
                painter.theme().lowIsBad(percent, options.warnPercent(), options.criticalPercent()));
    }
}
